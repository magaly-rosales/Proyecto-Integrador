# Base de datos — SeñasApp

Base de datos relacional **PostgreSQL** (`senasapp_db`) compartida por el backend
Django (módulo Admin) y el backend Spring Boot (módulo Usuario).

## Requisitos
- PostgreSQL instalado (versión 14 o superior).

## Pasos para crear la base de datos

1. Abre tu cliente de PostgreSQL (pgAdmin o psql por consola).
2. Crea una base de datos nueva llamada: `senasapp_db`
3. Ejecuta los scripts de `database/scripts-sql/` **en este orden**:

   | Orden | Script | Qué hace |
   |-------|--------|----------|
   | 1 | `schema.sql` | Crea las tablas base: `sena`, `video_referencia`, `usuario`, `registro_uso`, `muestra_sena`, `muestra_secuencia` |
   | 2 | `02_categoria.sql` | Crea la tabla `categoria` y enlaza cada seña con su categoría (`sena.id_categoria`, `imagen`) |
   | 3 | `03_terminos_usuario.sql` | Registro de aceptación de términos y condiciones en `usuario` |
   | 4 | `04_recuperacion_clave.sql` | Columnas para recuperar la contraseña con código de 6 dígitos |

   - Desde psql: `\i database/scripts-sql/schema.sql` (y así con cada script).
   - Desde pgAdmin: abre el archivo y ejecútalo con el botón "Run".
   - Los scripts 02, 03 y 04 son seguros de repetir (usan `IF NOT EXISTS`).
4. Verifica que se crearon **7 tablas**: `sena`, `categoria`, `video_referencia`,
   `usuario`, `registro_uso`, `muestra_sena` y `muestra_secuencia`.

## Cuenta de administrador

Los usuarios que se registran desde la web o la app siempre quedan con rol
`oyente`. La cuenta de administrador **no se crea desde la aplicación**: se
inserta directamente en la tabla `usuario`, con la contraseña cifrada con BCrypt
(el rol debe ser `admin`).

1. Genera el hash BCrypt de la contraseña:
   ```
   python -c "import bcrypt; print(bcrypt.hashpw(b'TU_CLAVE', bcrypt.gensalt()).decode())"
   ```
2. Inserta la cuenta:
   ```sql
   INSERT INTO usuario (nombre, email, password_hash, rol, activo)
   VALUES ('Administrador', 'admin@correo.com', '<hash_bcrypt>', 'admin', TRUE);
   ```

## Conexión desde cada backend

Las credenciales no se suben al repositorio: cada backend las lee de su archivo
de configuración local (por ejemplo `.env`). Usa el `.env.example` de cada
carpeta como guía.

### Backend Django (admin-django)
Configuración equivalente en `settings.py`:
```python
DATABASES = {
    'default': {
        'ENGINE': 'django.db.backends.postgresql',
        'NAME': 'senasapp_db',
        'USER': 'postgres',
        'PASSWORD': 'tu_contraseña',
        'HOST': 'localhost',
        'PORT': '5432',
    }
}
```

### Backend Spring Boot (usuario-springboot)
En `application.properties`:
```
spring.datasource.url=jdbc:postgresql://localhost:5432/senasapp_db
spring.datasource.username=postgres
spring.datasource.password=tu_contraseña
spring.jpa.hibernate.ddl-auto=validate
```

## Modelo de datos (resumen)
- `sena`: catálogo de señas (nombre, descripción, imagen y categoría).
- `categoria`: categorías de las señas (nombre, color e imagen).
- `video_referencia`: videos de ejemplo de cada seña (1 seña → N videos).
- `usuario`: cuentas de la aplicación (oyentes y administrador), con rol,
  estado activo, aceptación de términos y datos de recuperación de contraseña.
- `registro_uso`: estadísticas de uso de la app (sin guardar el contenido real
  de lo traducido, solo cantidad y duración).
- `muestra_sena`: ejemplos de señas estáticas (puntos de la mano) usados por el
  reconocedor KNN.
- `muestra_secuencia`: ejemplos de señas con movimiento (secuencia de cuadros)
  usados por el reconocedor DTW.

Relaciones principales: una categoría tiene varias señas, y cada seña tiene sus
videos de referencia, muestras y secuencias.

Importante: durante el desarrollo, cada integrante corre esto en su propia base
de datos LOCAL. No se comparte una sola base de datos remota.
