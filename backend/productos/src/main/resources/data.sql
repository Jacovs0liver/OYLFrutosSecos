INSERT INTO productos (id, nombre, categoria, descripcion, presentacion)
SELECT 1, 'Almendras naturales', 'Frutos secos', 'Almendras naturales sin sal.', 'Bolsa de 250 g' WHERE NOT EXISTS (SELECT 1 FROM productos WHERE id = 1);
INSERT INTO productos (id, nombre, categoria, descripcion, presentacion)
SELECT 2, 'Nueces mariposa', 'Frutos secos', 'Nueces peladas para colaciones y preparaciones.', 'Bolsa de 250 g' WHERE NOT EXISTS (SELECT 1 FROM productos WHERE id = 2);
INSERT INTO productos (id, nombre, categoria, descripcion, presentacion)
SELECT 3, 'Maní tostado', 'Frutos secos', 'Maní tostado sin sal para compartir.', 'Bolsa de 500 g' WHERE NOT EXISTS (SELECT 1 FROM productos WHERE id = 3);
INSERT INTO productos (id, nombre, categoria, descripcion, presentacion)
SELECT 4, 'Pistachos', 'Frutos secos', 'Pistachos con cáscara.', 'Bolsa de 200 g' WHERE NOT EXISTS (SELECT 1 FROM productos WHERE id = 4);
INSERT INTO productos (id, nombre, categoria, descripcion, presentacion)
SELECT 5, 'Semillas de chía', 'Semillas', 'Semillas de chía para incorporar a tus preparaciones.', 'Bolsa de 250 g' WHERE NOT EXISTS (SELECT 1 FROM productos WHERE id = 5);
INSERT INTO productos (id, nombre, categoria, descripcion, presentacion)
SELECT 6, 'Semillas de zapallo', 'Semillas', 'Semillas de zapallo peladas y sin sal.', 'Bolsa de 250 g' WHERE NOT EXISTS (SELECT 1 FROM productos WHERE id = 6);
INSERT INTO productos (id, nombre, categoria, descripcion, presentacion)
SELECT 7, 'Linaza', 'Semillas', 'Semillas de linaza para recetas y preparaciones.', 'Bolsa de 250 g' WHERE NOT EXISTS (SELECT 1 FROM productos WHERE id = 7);
INSERT INTO productos (id, nombre, categoria, descripcion, presentacion)
SELECT 8, 'Pasas rubias', 'Deshidratados', 'Pasas rubias para colaciones y repostería.', 'Bolsa de 250 g' WHERE NOT EXISTS (SELECT 1 FROM productos WHERE id = 8);
INSERT INTO productos (id, nombre, categoria, descripcion, presentacion)
SELECT 9, 'Cranberries', 'Deshidratados', 'Arándanos deshidratados para mezclar y compartir.', 'Bolsa de 200 g' WHERE NOT EXISTS (SELECT 1 FROM productos WHERE id = 9);

UPDATE productos SET precio=3490, stock=25 WHERE id=1 AND precio=0;
UPDATE productos SET precio=3990, stock=18 WHERE id=2 AND precio=0;
UPDATE productos SET precio=2490, stock=32 WHERE id=3 AND precio=0;
UPDATE productos SET precio=4590, stock=4 WHERE id=4 AND precio=0;
UPDATE productos SET precio=2290, stock=20 WHERE id=5 AND precio=0;
UPDATE productos SET precio=2990, stock=12 WHERE id=6 AND precio=0;
UPDATE productos SET precio=1490, stock=16 WHERE id=7 AND precio=0;
UPDATE productos SET precio=1990, stock=24 WHERE id=8 AND precio=0;
UPDATE productos SET precio=2690, stock=14 WHERE id=9 AND precio=0;
MERGE INTO control_venta KEY(id) VALUES (1);
