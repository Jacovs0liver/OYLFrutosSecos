CREATE TABLE IF NOT EXISTS productos (
    id BIGINT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    categoria VARCHAR(255) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    presentacion VARCHAR(255) NOT NULL
);
