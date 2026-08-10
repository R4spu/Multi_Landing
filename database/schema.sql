-- Multi eCommerce — Schema (do not rename existing tables/columns)
-- Importar con XAMPP/phpMyAdmin o:
--   mysql -u root -p < database/schema.sql
-- Luego arrancar el back-end (crea el admin si no existe).
CREATE DATABASE IF NOT EXISTS multi_ecommerce;
USE multi_ecommerce;

CREATE TABLE clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    telefono VARCHAR(20) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    barrio VARCHAR(100) NOT NULL,
    ciudad VARCHAR(50) DEFAULT 'Medellín',
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE productos (
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    talla VARCHAR(10) NOT NULL,
    color VARCHAR(30) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    imagen_url VARCHAR(255),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE carrito_compras (
    id_carrito INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente) ON DELETE CASCADE
);

CREATE TABLE carrito_items (
    id_item INT AUTO_INCREMENT PRIMARY KEY,
    id_carrito INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    FOREIGN KEY (id_carrito) REFERENCES carrito_compras(id_carrito) ON DELETE CASCADE,
    FOREIGN KEY (id_producto) REFERENCES productos(id_producto) ON DELETE CASCADE
);

CREATE TABLE pedidos (
    id_pedido INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    fecha_pedido TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10,2) NOT NULL,
    metodo_pago ENUM('Pago Directo', 'Contraentrega') NOT NULL,
    estado_pedido ENUM('Pendiente', 'Enviado', 'Entregado', 'Cancelado') DEFAULT 'Pendiente',
    direccion_entrega VARCHAR(255) NOT NULL,
    indicaciones_envio TEXT,
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
);

CREATE TABLE pedido_detalles (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (id_pedido) REFERENCES pedidos(id_pedido) ON DELETE CASCADE,
    FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
);

-- Auth extension (does not alter core tables)
CREATE TABLE roles (
    id_rol INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE usuarios (
    id_usuario BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    id_rol INT NOT NULL,
    id_cliente INT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_rol) REFERENCES roles(id_rol),
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
);

CREATE TABLE password_reset_tokens (
    id_token BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_usuario BIGINT NOT NULL,
    token VARCHAR(255) NOT NULL UNIQUE,
    expira_en TIMESTAMP NOT NULL,
    usado BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
);

INSERT INTO roles (nombre) VALUES ('ROLE_USER'), ('ROLE_ADMIN');

INSERT INTO clientes (nombre, apellido, email, telefono, direccion, barrio) VALUES
('Carlos', 'Restrepo', 'carlos.restrepo@email.com', '3104567890', 'Calle 50 # 45-12, Apt 301', 'El Poblado'),
('Camila', 'Gómez', 'camila.gomez@email.com', '3157891234', 'Carrera 70 # 32B-45', 'Laurales'),
('Mateo', 'Zapata', 'mateo.zapata@email.com', '3216549870', 'Calle 10Sur # 22-11', 'Envigado'),
('Valentina', 'Uribe', 'vale.uribe@email.com', '3009876543', 'Diagonal 55 # 34-09', 'Bello'),
('Andrés', 'Felipe', 'andres.pipe@email.com', '3123456789', 'Carrera 43A # 16A-23', 'Belén');

INSERT INTO productos (nombre, descripcion, talla, color, precio, stock, imagen_url) VALUES
('Camiseta Naruto Shippuden', 'Camiseta negra 100% algodón con estampado frontal de Naruto Modo Sabio.', 'M', 'Negro', 45000.00, 20, 'https://placehold.co/400x400/fca311/1a1a1a?text=Naruto'),
('Camiseta One Piece - Luffy', 'Camiseta blanca con el logo de los Sombreros de Paja y Luffy Gear 5.', 'L', 'Blanco', 48000.00, 15, 'https://placehold.co/400x400/9340da/ffffff?text=One+Piece'),
('Camiseta Dragon Ball - Goku', 'Camiseta azul con el kanji Go de Goku bordado en el pecho.', 'S', 'Azul', 45000.00, 30, 'https://placehold.co/400x400/fca311/ffffff?text=Goku'),
('Camiseta Attack on Titan', 'Camiseta verde militar con las Alas de la Libertad del Cuerpo de Exploración.', 'XL', 'Verde Militar', 50000.00, 12, 'https://placehold.co/400x400/1a1a1a/fca311?text=AoT'),
('Camiseta Demon Slayer', 'Camiseta con patrón de cuadros verdes y negros inspirado en Tanjiro.', 'M', 'Verde/Negro', 48000.00, 18, 'https://placehold.co/400x400/2e7d32/ffffff?text=Demon+Slayer'),
('Camiseta Jujutsu Kaisen', 'Camiseta oversize negra con estampado minimalista de Satoru Gojo.', 'L', 'Negro', 52000.00, 25, 'https://placehold.co/400x400/9340da/ffffff?text=JJK'),
('Camiseta Evangelion Unit-01', 'Camiseta morada con diseño de la unidad EVA-01 en la espalda.', 'M', 'Morado', 55000.00, 10, 'https://placehold.co/400x400/9340da/1a1a1a?text=EVA-01'),
('Camiseta My Hero Academia', 'Camiseta blanca con estampado de Deku y la frase Plus Ultra.', 'S', 'Blanco', 42000.00, 14, 'https://placehold.co/400x400/fca311/1a1a1a?text=MHA'),
('Camiseta Bleach Ichigo', 'Camiseta negra con máscara de Hollow estampada en alta definición.', 'XL', 'Negro', 46000.00, 8, 'https://placehold.co/400x400/1a1a1a/fca311?text=Bleach'),
('Camiseta Hunter x Hunter', 'Camiseta gris con silueta de Gon y Killua.', 'L', 'Gris', 45000.00, 16, 'https://placehold.co/400x400/d9e2ec/1a1a1a?text=HxH');

-- Admin: admin@multi.store / Admin123! (BCrypt generated at app startup if missing)
