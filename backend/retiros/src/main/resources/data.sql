INSERT INTO puntos (id, nombre, direccion, horario, latitud, longitud)
SELECT 1, 'Tienda Santiago Centro', 'Santiago Centro', 'Lunes a viernes, 10:00–18:00', -33.4489, -70.6693 WHERE NOT EXISTS (SELECT 1 FROM puntos WHERE id = 1);
INSERT INTO puntos (id, nombre, direccion, horario, latitud, longitud)
SELECT 2, 'Punto de retiro Providencia', 'Providencia', 'Sábado, 10:00–14:00', -33.428, -70.611 WHERE NOT EXISTS (SELECT 1 FROM puntos WHERE id = 2);
