-- =====================================================================
-- CARGA DE PRODUCTOS (MySQL) - base gmailsql
-- Deja las tablas producto / variante / producto_sabor con los mismos
-- datos que CargaInicialProductos.java (precios de ejemplo: cambialos).
--
-- Como usarlo: MySQL Workbench -> abrir este archivo -> ejecutar todo (rayo).
-- Requisito: haber arrancado la app al menos una vez, para que Hibernate
-- haya creado las tablas (incluida producto_sabor).
--
-- OJO: BORRA los productos que haya y los vuelve a cargar.
-- =====================================================================

USE gmailsql;
SET NAMES utf8mb4;   -- para que los acentos (Sándwich, Atún) se guarden bien
SET SQL_SAFE_UPDATES = 0;   -- Workbench bloquea DELETE sin WHERE (error 1175); se reactiva al final

START TRANSACTION;

-- ---------- limpiar (en este orden por las claves foraneas) ----------
DELETE FROM item;             -- items de carrito apuntan a variante (hoy esta vacia)
DELETE FROM producto_sabor;
DELETE FROM variante;
DELETE FROM producto;

-- Patron para cada producto:
--   1) INSERT del producto
--   2) SET @p = LAST_INSERT_ID();   -> guarda el id que MySQL le asigno
--   3) INSERT de sus variantes (y sabores) usando @p como producto_id

-- =========================== SANDWICHES DE MIGA ===========================
INSERT INTO producto (nombre, descripcion, categoria, activo)
VALUES ('Sándwich de miga simple', 'Dos tapas de pan de miga con el relleno que elijas.', 'SANDWICH_MIGA', 1);
SET @p = LAST_INSERT_ID();
INSERT INTO variante (nombre, precio, producto_id) VALUES
  ('x12',  9000.00, @p),
  ('x24', 17500.00, @p),
  ('x36', 26000.00, @p),
  ('x48', 34000.00, @p);
INSERT INTO producto_sabor (producto_id, sabor) VALUES
  (@p, 'Jamón y queso'), (@p, 'Verdura'), (@p, 'Atún'), (@p, 'Jamón crudo');

INSERT INTO producto (nombre, descripcion, categoria, activo)
VALUES ('Sándwich de miga triple', 'Tres tapas y doble relleno. El clásico de los cumpleaños.', 'SANDWICH_MIGA', 1);
SET @p = LAST_INSERT_ID();
INSERT INTO variante (nombre, precio, producto_id) VALUES
  ('x12', 13000.00, @p),
  ('x24', 25500.00, @p),
  ('x36', 38000.00, @p),
  ('x48', 50000.00, @p);
INSERT INTO producto_sabor (producto_id, sabor) VALUES
  (@p, 'Jamón y queso'), (@p, 'Verdura'), (@p, 'Atún'), (@p, 'Jamón crudo');

-- ================================ TORTAS ================================
INSERT INTO producto (nombre, descripcion, categoria, activo)
VALUES ('Torta de chocolate', 'Bizcochuelo de chocolate con dulce de leche y merengue.', 'TORTA', 1);
SET @p = LAST_INSERT_ID();
INSERT INTO variante (nombre, precio, producto_id) VALUES
  ('Chica (8 porciones)',    18000.00, @p),
  ('Mediana (12 porciones)', 26000.00, @p),
  ('Grande (20 porciones)',  40000.00, @p);

INSERT INTO producto (nombre, descripcion, categoria, activo)
VALUES ('Torta de frutilla', 'Bizcochuelo de vainilla, crema y frutillas frescas.', 'TORTA', 1);
SET @p = LAST_INSERT_ID();
INSERT INTO variante (nombre, precio, producto_id) VALUES
  ('Chica (8 porciones)',    20000.00, @p),
  ('Mediana (12 porciones)', 29000.00, @p),
  ('Grande (20 porciones)',  44000.00, @p);

-- =============================== ALFAJORES ===============================
INSERT INTO producto (nombre, descripcion, categoria, activo)
VALUES ('Alfajor de chocolate', 'Relleno de dulce de leche y bañado en chocolate.', 'ALFAJOR', 1);
SET @p = LAST_INSERT_ID();
INSERT INTO variante (nombre, precio, producto_id) VALUES
  ('x6',   6000.00, @p),
  ('x12', 11500.00, @p),
  ('x24', 22000.00, @p),
  ('x48', 42000.00, @p);

INSERT INTO producto (nombre, descripcion, categoria, activo)
VALUES ('Alfajor de maicena', 'Tapitas de maicena, dulce de leche y coco rallado.', 'ALFAJOR', 1);
SET @p = LAST_INSERT_ID();
INSERT INTO variante (nombre, precio, producto_id) VALUES
  ('x6',   4500.00, @p),
  ('x12',  8500.00, @p),
  ('x24', 16000.00, @p),
  ('x48', 30000.00, @p);

-- ================================== PAN ==================================
INSERT INTO producto (nombre, descripcion, categoria, activo)
VALUES ('Pan francés', 'Del día, crocante por fuera y suave por dentro.', 'PAN', 1);
SET @p = LAST_INSERT_ID();
INSERT INTO variante (nombre, precio, producto_id) VALUES
  ('1/4 kg',  800.00, @p),
  ('1/2 kg', 1500.00, @p),
  ('1 kg',   2800.00, @p),
  ('2 kg',   5400.00, @p);

INSERT INTO producto (nombre, descripcion, categoria, activo)
VALUES ('Pan casero', 'Hecho con masa madre. Se vende por unidad.', 'PAN', 1);
SET @p = LAST_INSERT_ID();
INSERT INTO variante (nombre, precio, producto_id) VALUES
  ('Unidad', 2500.00, @p);

INSERT INTO producto (nombre, descripcion, categoria, activo)
VALUES ('Bizcochos de grasa', 'Los infaltables del mate.', 'PAN', 1);
SET @p = LAST_INSERT_ID();
INSERT INTO variante (nombre, precio, producto_id) VALUES
  ('1/4 kg',  2500.00, @p),
  ('1/2 kg',  4800.00, @p),
  ('1 kg',    9200.00, @p),
  ('2 kg',   18000.00, @p);

COMMIT;
SET SQL_SAFE_UPDATES = 1;

-- ---------- verificacion: 9 productos, 31 variantes, 8 sabores ----------
SELECT
  (SELECT COUNT(*) FROM producto)       AS productos,
  (SELECT COUNT(*) FROM variante)       AS variantes,
  (SELECT COUNT(*) FROM producto_sabor) AS sabores;

SELECT p.categoria, p.nombre AS producto, v.nombre AS presentacion, v.precio
FROM producto p
JOIN variante v ON v.producto_id = p.id
ORDER BY p.categoria, p.id, v.id;
