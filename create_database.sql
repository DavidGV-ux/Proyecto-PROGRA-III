-- Script simple para crear la base de datos SCRSDS
-- Ejecutar este script en MySQL antes de iniciar la aplicación

CREATE DATABASE IF NOT EXISTS Database_scrsds
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

-- Verificar que la base de datos fue creada
SHOW DATABASES LIKE 'Database_scrsds';

-- Usar la base de datos
USE Database_scrsds;

-- Crear tabla de usuarios básica
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'OPERADOR', 'VISUALIZADOR') NOT NULL DEFAULT 'VISUALIZADOR',
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Insertar usuario administrador por defecto (password: "password")
INSERT INTO users (username, password, role) VALUES
('admin', '$2a$10$N.rw8YoYN5xW1Q6pE6W9Nu8w3nLKEHgGjHVOPzhOJm9PQGqJXoKca', 'ADMIN')
ON DUPLICATE KEY UPDATE username = username;

SELECT 'Base de datos Database_scrsds creada exitosamente' as Mensaje;
