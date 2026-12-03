PRAGMA foreign_keys = ON;

-- USUARIOS
INSERT INTO usuarios
(id, nombre, correo, contrasena, direccion)
VALUES
(1, 'Carlos Mendoza', 'carlos@gmail.com', '123456', 'Huanuco'),
(2, 'Ana Torres', 'ana@gmail.com', '123456', 'Amarilis');

-- PUBLICACIONES
INSERT INTO publicaciones
(id, titulo, descripcion, categoria, estado,
 ubicacion, propietario, propietarioId, imagenUri)
VALUES
(1, 'Taladro eléctrico',
 'Taladro en buen estado para préstamo.',
 'Herramientas', 'Disponible',
 'Huanuco', 'Carlos Mendoza', 1, NULL),

(2, 'Mesa de madera',
 'Mesa disponible para intercambio.',
 'Hogar', 'Disponible',
 'Amarilis', 'Ana Torres', 2, NULL);

-- SOLICITUDES
INSERT INTO solicitudes
(id, publicacionId, solicitanteId, propietarioId,
 tipoSolicitud, mensaje, estado, fechaSolicitud)
VALUES
(1, 1, 2, 1, 'Prestamo',
 'Me gustaría solicitar el taladro.',
 'PENDIENTE', '2026-12-01');

-- MENSAJES
INSERT INTO mensajes
(id, emisorId, receptorId, contenido, fecha, leido)
VALUES
(1, 2, 1, 'Hola, quisiera consultar por el taladro.',
 '2026-12-01 10:30', 0);

-- VALORACIONES
INSERT INTO valoraciones
(id, solicitudId, usuarioValoradorId, usuarioValoradoId,
 calificacion, comentario, fechaValoracion)
VALUES
(1, 1, 2, 1, 5, 'Buena experiencia.',
 '2026-12-02');
