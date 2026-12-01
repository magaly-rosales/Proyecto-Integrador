CREATE TABLE sena (
    id_sena SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    descripcion TEXT,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE video_referencia (
    id_video SERIAL PRIMARY KEY,
    id_sena INT NOT NULL REFERENCES sena(id_sena),
    url_video VARCHAR(255) NOT NULL,
    formato VARCHAR(10) DEFAULT 'mp4',
    tamano_mb DECIMAL(5,2),
    fecha_subida TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE usuario (
    id_usuario SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    rol VARCHAR(30) NOT NULL,
    foto TEXT,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT usuario_email_unico UNIQUE (email)
);

CREATE TABLE registro_uso (
    id_registro SERIAL PRIMARY KEY,
    fecha_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    duracion_segundos INT,
    cantidad_senas_traducidas INT,
    plataforma VARCHAR(20)
);

CREATE TABLE muestra_sena (
    id_muestra SERIAL PRIMARY KEY,
    id_sena INT NOT NULL REFERENCES sena(id_sena),
    puntos TEXT NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE muestra_secuencia (
    id_secuencia SERIAL PRIMARY KEY,
    id_sena INT NOT NULL REFERENCES sena(id_sena),
    cuadros TEXT NOT NULL,
    num_cuadros INT NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS registro_traduccion (
    id_registro SERIAL PRIMARY KEY,
    id_sena INT REFERENCES sena(id_sena) ON DELETE SET NULL,
    nombre_sena VARCHAR(100) NOT NULL,
    fecha_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);