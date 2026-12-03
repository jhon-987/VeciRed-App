-- VECIRED - ESTRUCTURA DE BASE DE DATOS
-- SQLite

PRAGMA foreign_keys = ON;

-- TABLA: usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    nombre TEXT,
    correo TEXT,
    contrasena TEXT,
    direccion TEXT
);

-- TABLA: publicaciones
CREATE TABLE IF NOT EXISTS publicaciones (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    titulo TEXT,
    descripcion TEXT,
    categoria TEXT,
    estado TEXT,
    ubicacion TEXT,
    propietario TEXT,
    propietarioId INTEGER NOT NULL,
    imagenUri TEXT
);

-- TABLA: solicitudes
CREATE TABLE IF NOT EXISTS solicitudes (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    publicacionId INTEGER NOT NULL,
    solicitanteId INTEGER NOT NULL,
    propietarioId INTEGER NOT NULL,
    tipoSolicitud TEXT,
    mensaje TEXT,
    estado TEXT,
    fechaSolicitud TEXT
);

-- TABLA: mensajes
CREATE TABLE IF NOT EXISTS mensajes (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    emisorId INTEGER NOT NULL,
    receptorId INTEGER NOT NULL,
    contenido TEXT,
    fecha TEXT,
    leido INTEGER NOT NULL
);

-- TABLA: valoraciones
CREATE TABLE IF NOT EXISTS valoraciones (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    solicitudId INTEGER NOT NULL,
    usuarioValoradorId INTEGER NOT NULL,
    usuarioValoradoId INTEGER NOT NULL,
    calificacion INTEGER NOT NULL,
    comentario TEXT,
    fechaValoracion TEXT
);
