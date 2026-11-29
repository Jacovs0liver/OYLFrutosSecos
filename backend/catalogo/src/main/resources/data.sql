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
