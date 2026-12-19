-- usuarios de prueba (ADMIN y EMPLEADO)
-- Nota: password_hash debe ser un hash BCrypt real; cuando configuremos Spring Security
-- puedes actualizar estos valores con el hash generado por BCryptPasswordEncoder.
INSERT INTO usuario (username, password_hash, nombre_completo, rol, activo) VALUES
('admin',    '$2a$10$DOWSD6zV6yX3J4j7e8H0ROy8pK2N8z9mL5vR1tQ6wE3yU7iO0pA2S', 'Administrador General', 'ADMIN', TRUE),
('empleado', '$2a$10$DOWSD6zV6yX3J4j7e8H0ROy8pK2N8z9mL5vR1tQ6wE3yU7iO0pA2S', 'Empleado de Tienda',    'EMPLEADO', TRUE);

-- productos
INSERT INTO producto (nombre, categoria, caracteristicas, observaciones, precio, stock) VALUES
('Camisa algodón', 'Camisa', 'Negra, talla XL, 100% algodón', 'Ideal para estampado o sublimación', 10000.00, 25),
('Camisa algodón', 'Camisa', 'Blanca, talla M, 100% algodón', 'Apta para diseño a color', 9000.00, 30),
('Gorra clásica',  'Gorra',  'Azul marino, ajustable, tela', 'Bordado o parche frontal', 6500.00, 18),
('Botella térmica 10 oz', 'Botella', 'Acero inoxidable, 10 oz, negra', 'Grabado láser disponible', 8000.00, 15),
('Botella térmica 20 oz', 'Botella', 'Acero inoxidable, 20 oz, gris',  'Mantiene frío/calor 12 h', 12000.00, 12);

-- clientes de ejemplo
INSERT INTO cliente (nombre, cedula, telefono, correo) VALUES
('María González', '101230456', '8888-1122', 'maria.gonzalez@correo.com'),
('Carlos Ramírez', '304560789', '8888-3344', 'carlos.ramirez@correo.com');

-- pedidos personalizados de ejemplo
INSERT INTO pedido_personalizado (id_cliente, fecha_entrega, estado, observaciones, precio_total, version) VALUES
(1, '2026-12-22', 'PENDIENTE',   'Entregar en la tarde', 10000.00, 0),
(2, '2026-12-24', 'EN_DISEÑO',   'Revisar arte antes de imprimir', 18500.00, 0);

-- detalles de los pedidos
INSERT INTO detalle_pedido (id_pedido, id_producto, descripcion_diseno, caracteristicas, cantidad, precio) VALUES
(1, 1, 'Estampado de mascota en el frente', 'Camisa negra XL', 1, 10000.00),
(2, 2, 'Logo minimalista en el pecho',      'Camisa blanca M', 1, 9000.00),
(2, 3, 'Iniciales bordadas al costado',     'Gorra azul marino', 1, 6500.00);