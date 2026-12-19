-- tabla de usuarios y roles (ADMIN / EMPLEADO)
CREATE TABLE usuario (
    id_usuario BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR(60) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    rol VARCHAR(20) NOT NULL CHECK (rol IN ('ADMIN', 'EMPLEADO')),
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

-- productos
CREATE TABLE producto (
    id_producto BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    categoria VARCHAR(60) NOT NULL,
    caracteristicas VARCHAR(255),
    observaciones TEXT,
    precio NUMERIC(12, 2) NOT NULL CHECK (precio >= 0),
    stock INT NOT NULL DEFAULT 0 CHECK (stock >= 0)
);

-- clientes
CREATE TABLE cliente (
    id_cliente BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    cedula VARCHAR(9) UNIQUE NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    correo VARCHAR(120) NOT NULL
);

-- pedidos personalizados (version para concurrencia optimista)
CREATE TABLE pedido_personalizado (
    id_pedido BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_cliente BIGINT NOT NULL REFERENCES cliente(id_cliente),
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_entrega DATE NOT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE'
        CHECK (estado IN ('PENDIENTE', 'EN_DISEÑO', 'EN_PRODUCCIÓN', 'LISTO_PARA_ENTREGAR', 'ENTREGADO', 'CANCELADO')),
    observaciones TEXT,
    precio_total NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (precio_total >= 0),
    version BIGINT NOT NULL DEFAULT 0 --concurrencia optimista
);

-- detalles del pedido
CREATE TABLE detalle_pedido (
    id_detalle BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_pedido BIGINT NOT NULL REFERENCES pedido_personalizado(id_pedido) ON DELETE CASCADE,
    id_producto BIGINT REFERENCES producto(id_producto),
    descripcion_diseno TEXT NOT NULL,
    caracteristicas VARCHAR(255),
    cantidad INT NOT NULL CHECK (cantidad > 0),
    precio NUMERIC(12, 2) NOT NULL CHECK (precio >= 0)
);

-- índices
CREATE INDEX idx_pedido_cliente ON pedido_personalizado(id_cliente); --sobre el id de pedidos
CREATE INDEX idx_pedido_estado ON pedido_personalizado(estado); -- sobre el estado de pedidos
CREATE INDEX idx_pedido_fecha_entrega ON pedido_personalizado(fecha_entrega); --sobre la fecha de entrega de pedidos
CREATE INDEX idx_detalle_pedido ON detalle_pedido(id_pedido); -- sobre el id de pedidos en detalles de pedidos