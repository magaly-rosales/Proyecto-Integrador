# Documentación de despliegue de SeñasApp  


 - Durante el desarrollo que trabajamos con los servicios levantados desde nuestros laptops para poder utilizar SeñasApp desde otros dispositivos cuando pasamos los servicios a la nube y conectamos tanto la interfaz como la aplicación web al entorno de producción


# 1. Arquitectura de producción

SeñasApp cuenta con tres interfaces que se comunican con dos servicios backend. Ambos utilizan una base de datos compartida en Supabase.

| Componente | Tecnología | Plataforma |
|---|---|---|
| Web de usuario | React | Vercel |
| Panel administrativo | React | Vercel |
| Aplicación móvil | Kotlin y Retrofit | Android |
| API de usuario | Spring Boot, Java 21 y Docker | Render |
| API administrativa | Django, Python y Gunicorn | Render |
| Base de datos y archivos | PostgreSQL y Storage | Supabase |


- La web de usuario y la app móvil consumen la API de Spring Boot, mientras que el panel administrativo se comunica con Django. Los dos backends comparten la base de datos PostgreSQL. Dejamos la gestión de imágenes y videos a cargo de Django, utilizando Supabase Storage. El asistente del panel administrativo contempla una integración externa con Gemini.

  
2. Base de datos y almacenamiento


- La base de datos se encuentra en el proyecto senasapp-produccion de Supabase. Para conectar los backends utilizamos Session Pooler, el puerto 5432 y SSL obligatorio.


- Si se necesita preparar una base de datos desde cero, los archivos de database/scripts-sql/ deben ejecutarse en este orden:

  
1. schema.sql: crea las tablas principales.
2. 02_categoria.sql: incorpora las categorías y sus datos iniciales.
3. 03_registro_traduccion.sql: permite conservar el historial al eliminar una seña.
4. 04_relacion_categoria.sql: establece la clave foránea entre señas y categorías.
5. 05_relacion_usuario_traduccion.sql: agrega la relación entre las traducciones y los usuarios.


- Estos scripts ya se aplicaron en producción, así que no hace falta volver a ejecutarlos en esa base. Para las tablas internas de Django se utiliza python manage.py migrate desde backend/admin-django, previa configuración de la base de destino. Las tablas propias de SeñasApp se gestionan con los scripts SQL.

- En cuanto a los archivos, optamos por Storage porque no queríamos depender del almacenamiento local de Render, donde podrían perderse después de un reinicio o despliegue.
Bucket	Acceso	Contenido
senas-media	Público	Imágenes y videos del catálogo.
perfiles-media	Privado	Fotos de perfil gestionadas por Django.


Las fotos del bucket privado se consultan mediante enlaces firmados con una vigencia limitada.


3. Despliegue de los backends en Render


- Tenemos dos servicios independientes en Render, ambos vinculados a la rama despliegue. Esta separación nos permite actualizar un backend sin tener que publicar nuevamente el otro.


Spring Boot
- Servicio: senasapp-usuario-api.
- Directorio raíz: backend/usuario-springboot.
- Runtime: Docker, utilizando el Dockerfile del proyecto.
- Health check: /api/catalogo.
- Variables de entorno: DB_PASSWORD, JWT_SECRET, ADMIN_DJANGO_URL y WEB_USUARIO_URL. El puerto (PORT) lo asigna Render.
Django
- Servicio: senasapp-admin-api.
- Directorio raíz: backend/admin-django.
- Runtime: Python 3.12.10.
- Variables de entorno:
B_PASSWORD,
DJANGO_SECRET_KEY,
DJANGO_DEBUG=False,
CORS_ALLOWED_ORIGINS
y las correspondientes a Storage: SUPABASE_S3_ENDPOINT,
SUPABASE_S3_REGION,
SUPABASE_S3_ACCESS_KEY,
SUPABASE_S3_SECRET_KEY y
SUPABASE_S3_BUCKET.


- Para instalar las dependencias y preparar los archivos estáticos, dejamos configurado el siguiente
Build Command:
1.1. pip install -r requirements.txt
1.2. python manage.py collectstatic --noinput

  
El servicio se inicia con Gunicorn mediante el 
Start Command:
1.1gunicorn config.wsgi:application --bind 0.0.0.0:$PORT --workers 1 --threads 2


Un detalle importante: las credenciales de producción se manejan desde las variables de entorno de Render. El .env que usamos en local no se sube a GitHub.


4. Publicación de las interfaces en Vercel


- Creamos un proyecto en Vercel para cada interfaz. Utilizamos Vercel CLI para publicarlas desde sus respectivas carpetas, con las siguientes variables de producción:


Directorio	Variable	Valor


frontend/usuario-web-react	

  VITE_API_URL	https://senasapp-usuario-api.onrender.com
	VITE_ADMIN_URL	https://senasapp-admin.vercel.app
	VITE_MEDIA_URL	https://senasapp-admin-api.onrender.com/media/

  
frontend/admin-react	VITE_API_URL	https://senasapp-admin-api.onrender.com/api
	
  VITE_ACCESO_URL	https://senasapp-usuario.vercel.app/


Una vez vinculada cada carpeta con su proyecto de Vercel, estos son los comandos que utilizamos para compilar y publicar el frontend:

npm.cmd ci
npm.cmd run build
vercel.cmd deploy --prod


5. Aplicación móvil

   
- Uno de los cambios necesarios en Android fue dejar de utilizar la IP local del backend. En RetrofitClient.kt configuramos la dirección https://senasapp-usuario-api.onrender.com/, de modo que la app pueda conectarse desde otras redes.
- Para volver a generar el APK de demostración, ejecutar desde la carpeta movil:


.\gradlew.bat :app:assembleDebug


- El APK queda en movil/app/build/outputs/apk/debug/app-debug.apk. Para utilizar el reconocimiento de señas, el dispositivo necesita conexión a Internet y permiso de cámara.


6. Seguridad y pruebas

   
- Durante el despliegue incorporamos JWT en Spring Boot para proteger las rutas privadas. También utilizamos HTTPS, BCrypt para las contraseñas y controles de acceso en el módulo administrativo. Las claves privadas se mantienen fuera del repositorio y de las variables públicas de React.

-  Estos fueron los resultados de las solicitudes que realizamos a la API de producción:


Prueba	Resultado HTTP
Consultar el catálogo público	200
Acceder al reconocimiento sin token	401
Acceder al reconocimiento con un token inválido	401


- El equipo también confirmó resultados satisfactorios en las pruebas automatizadas de Spring Boot y Django, así como la generación del APK actualizado. En Supabase verificamos las seis claves foráneas que aparecen en el MER funcional.

- Nos queda comprobar que las nuevas traducciones en producción se guarden con el ID del usuario autenticado, ya que el último registro revisado aún tenía id_usuario nulo. El problema de configuración del asistente fue reportado como corregido, aunque todavía falta registrar la evidencia de su funcionamiento.

  
7. Accesos y mantenimiento

   
Servicio	URL

Web de usuario	https://senasapp-usuario.vercel.app

Panel administrativo	https://senasapp-admin.vercel.app

API de usuario	https://senasapp-usuario-api.onrender.com

API administrativa	https://senasapp-admin-api.onrender.com


Para las próximas actualizaciones, primero probamos los cambios y luego los subimos al repositorio. Si se modifica un backend, revisamos el estado del servicio en Render; si el cambio es en React, volvemos a publicar el frontend correspondiente en Vercel. Los cambios en Android requieren generar otro APK. Antes de modificar la estructura de PostgreSQL, debemos realizar un respaldo.


