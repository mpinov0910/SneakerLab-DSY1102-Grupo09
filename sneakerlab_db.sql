CREATE DATABASE IF NOT EXISTS sneakerlab_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sneakerlab_db;

CREATE TABLE cliente (
    rut VARCHAR(12) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL
);

CREATE TABLE calzado (
    codigo_orden VARCHAR(8) PRIMARY KEY,
    rut_cliente VARCHAR(12) NOT NULL,
    tipo_servicio VARCHAR(20) NOT NULL,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    talla INT NOT NULL,
    color VARCHAR(30) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    material VARCHAR(20) NULL,
    nivel_suciedad VARCHAR(20) NULL,
    tipo_trabajo VARCHAR(30) NULL,
    cantidad_insumos INT NULL,
    descuento_aplicado BOOLEAN NOT NULL DEFAULT FALSE,
    costo_final DOUBLE NOT NULL,
    CONSTRAINT fk_calzado_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

INSERT INTO cliente (rut, nombre_completo, telefono) VALUES 
('12345678-9', 'Camila Rojas', '987654321'),
('98765432-1', 'Matías Soto', '912345678');

INSERT INTO calzado (codigo_orden, rut_cliente, tipo_servicio, marca, modelo, talla, color, estado, material, nivel_suciedad, tipo_trabajo, cantidad_insumos, descuento_aplicado, costo_final) VALUES
('SNK-0142', '12345678-9', 'Limpieza Profunda', 'Nike', 'Air Force 1', 41, 'Blanco', 'Recibido', 'Cuero', 'Medio', NULL, NULL, FALSE, 12000),
('SNK-8930', '98765432-1', 'Restauración', 'Adidas', 'Jordan 1', 43, 'Rojo', 'En proceso', NULL, NULL, 'Diseño custom', 2, FALSE, 30000);