-- Script de creación de base de datos para SCRSDS
-- Sistema de Control, Registro y Seguimiento de Drogadicción en Sogamoso

-- Crear la base de datos si no existe
CREATE DATABASE IF NOT EXISTS Database_scrsds
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE Database_scrsds;

-- Tabla de usuarios del sistema
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'OPERADOR', 'VISUALIZADOR') NOT NULL DEFAULT 'VISUALIZADOR',
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_username (username),
    INDEX idx_role (role),
    INDEX idx_active (active)
);

-- Tabla principal de casos SCRSDS
CREATE TABLE IF NOT EXISTS casos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre_persona VARCHAR(100) NOT NULL,
    edad INT NOT NULL CHECK (edad >= 0 AND edad <= 150),
    direccion VARCHAR(200) NOT NULL,
    condicion_vulnerabilidad VARCHAR(100) NOT NULL,
    estado_actual VARCHAR(50) NOT NULL DEFAULT 'ACTIVO',
    detalles_adicionales TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_nombre_persona (nombre_persona),
    INDEX idx_estado_actual (estado_actual),
    INDEX idx_condicion_vulnerabilidad (condicion_vulnerabilidad),
    INDEX idx_fecha_creacion (fecha_creacion),
    INDEX idx_direccion (direccion),

    -- Validar estados permitidos
    CONSTRAINT chk_estado_actual CHECK (estado_actual IN ('ACTIVO', 'EN_PROCESO', 'EN_SEGUIMIENTO', 'COMPLETADO', 'SUSPENDIDO', 'CERRADO')),
    -- Validar condiciones de vulnerabilidad
    CONSTRAINT chk_condicion_vulnerabilidad CHECK (condicion_vulnerabilidad IN (
        'ADICCIÓN_DROGAS_ALTA', 'ADICCIÓN_DROGAS_MEDIA', 'ADICCIÓN_DROGAS_LEVE',
        'CONSUMO_PROBLEMÁTICO', 'RIESGO_SOCIAL_ALTO', 'RIESGO_SOCIAL_MEDIO',
        'ABANDONO_FAMILIAR', 'SITUACIÓN_CALLE', 'OTROS'
    ))
);

-- Tabla de seguimiento de cambios de estado (auditoría)
CREATE TABLE IF NOT EXISTS historial_estados (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    caso_id BIGINT NOT NULL,
    estado_anterior VARCHAR(50),
    estado_nuevo VARCHAR(50) NOT NULL,
    usuario_id BIGINT,
    comentarios TEXT,
    fecha_cambio TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (caso_id) REFERENCES casos(id) ON DELETE CASCADE,
    FOREIGN KEY (usuario_id) REFERENCES users(id) ON DELETE SET NULL,

    INDEX idx_caso_id (caso_id),
    INDEX idx_fecha_cambio (fecha_cambio),
    INDEX idx_usuario_id (usuario_id)
);

-- Tabla de personas (mantenida por compatibilidad con código existente)
CREATE TABLE IF NOT EXISTS personas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cedula VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20),
    email VARCHAR(100),
    direccion VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_cedula (cedula),
    INDEX idx_nombre (nombre),
    INDEX idx_email (email)
);

-- Insertar usuario administrador por defecto
INSERT INTO users (username, password, role) VALUES
('admin', '$2a$10$N.rw8YoYN5xW1Q6pE6W9Nu8w3nLKEHgGjHVOPzhOJm9PQGqJXoKca', 'ADMIN')
ON DUPLICATE KEY UPDATE username = username;

-- Insertar usuario operador de ejemplo
INSERT INTO users (username, password, role) VALUES
('operador', '$2a$10$N.rw8YoYN5xW1Q6pE6W9Nu8w3nLKEHgGjHVOPzhOJm9PQGqJXoKca', 'OPERADOR')
ON DUPLICATE KEY UPDATE username = username;

-- Insertar usuario visualizador de ejemplo
INSERT INTO users (username, password, role) VALUES
('visualizador', '$2a$10$N.rw8YoYN5xW1Q6pE6W9Nu8w3nLKEHgGjHVOPzhOJm9PQGqJXoKca', 'VISUALIZADOR')
ON DUPLICATE KEY UPDATE username = username;

-- Datos de ejemplo para casos SCRSDS
INSERT INTO casos (nombre_persona, edad, direccion, condicion_vulnerabilidad, estado_actual, detalles_adicionales) VALUES
('Juan Carlos Pérez García', 28, 'Calle 15 #12-45, Barrio Centro, Sogamoso', 'ADICCIÓN_DROGAS_ALTA', 'ACTIVO', 'Paciente con historia de consumo de sustancias psicoactivas. Requiere intervención inmediata y seguimiento especializado.'),
('María Fernanda López', 34, 'Carrera 8 #23-67, Barrio La Pradera, Sogamoso', 'CONSUMO_PROBLEMÁTICO', 'EN_PROCESO', 'Consumo ocasional pero problemático de alcohol y marihuana. En proceso de evaluación psicológica.'),
('Carlos Andrés Rodríguez', 22, 'Transversal 4 #8-12, Barrio Olaya, Sogamoso', 'RIESGO_SOCIAL_ALTO', 'EN_SEGUIMIENTO', 'Joven en situación de vulnerabilidad social. Familia disfuncional y entorno de riesgo.'),
('Ana Patricia Gutiérrez', 41, 'Calle 7 #18-34, Barrio San Rafael, Sogamoso', 'ABANDONO_FAMILIAR', 'ACTIVO', 'Mujer abandonada por su familia debido a problemas de adicción. Requiere apoyo integral.'),
('Miguel Ángel Torres', 19, 'Sin dirección fija, Sector El Batán, Sogamoso', 'SITUACIÓN_CALLE', 'ACTIVO', 'Joven en situación de calle con consumo de sustancias. Requiere alojamiento temporal y tratamiento.'),
('Luz Helena Vargas', 52, 'Carrera 12 #15-89, Barrio Villa del Sol, Sogamoso', 'ADICCIÓN_DROGAS_MEDIA', 'COMPLETADO', 'Paciente que completó exitosamente programa de rehabilitación. En seguimiento post-tratamiento.');

-- Insertar historial de estados para casos de ejemplo
INSERT INTO historial_estados (caso_id, estado_anterior, estado_nuevo, usuario_id, comentarios) VALUES
(1, NULL, 'ACTIVO', 1, 'Caso registrado inicialmente por el administrador del sistema'),
(2, 'ACTIVO', 'EN_PROCESO', 1, 'Caso pasado a proceso de evaluación psicológica'),
(3, 'ACTIVO', 'EN_SEGUIMIENTO', 2, 'Iniciado seguimiento regular por trabajador social'),
(6, 'EN_PROCESO', 'COMPLETADO', 1, 'Paciente completó exitosamente programa de 6 meses');

-- Crear vista para reportes estadísticos
CREATE OR REPLACE VIEW vista_estadisticas_casos AS
SELECT
    estado_actual,
    COUNT(*) as total_casos,
    AVG(edad) as edad_promedio,
    MIN(fecha_creacion) as primer_caso,
    MAX(fecha_creacion) as ultimo_caso
FROM casos
GROUP BY estado_actual;

-- Crear vista para casos por condición de vulnerabilidad
CREATE OR REPLACE VIEW vista_casos_por_condicion AS
SELECT
    condicion_vulnerabilidad,
    COUNT(*) as total_casos,
    COUNT(CASE WHEN estado_actual = 'ACTIVO' THEN 1 END) as casos_activos,
    COUNT(CASE WHEN estado_actual = 'COMPLETADO' THEN 1 END) as casos_completados
FROM casos
GROUP BY condicion_vulnerabilidad
ORDER BY total_casos DESC;

-- Procedimiento almacenado para generar reporte mensual
DELIMITER //
CREATE PROCEDURE ObtenerReporteMensual(IN anio INT, IN mes INT)
BEGIN
    SELECT
        DAY(fecha_creacion) as dia,
        COUNT(*) as casos_registrados,
        estado_actual,
        condicion_vulnerabilidad
    FROM casos
    WHERE YEAR(fecha_creacion) = anio
      AND MONTH(fecha_creacion) = mes
    GROUP BY DAY(fecha_creacion), estado_actual, condicion_vulnerabilidad
    ORDER BY dia, estado_actual;
END //
DELIMITER ;

-- Trigger para registrar cambios de estado automáticamente
DELIMITER //
CREATE TRIGGER trigger_historial_estado
    BEFORE UPDATE ON casos
    FOR EACH ROW
BEGIN
    IF OLD.estado_actual != NEW.estado_actual THEN
        INSERT INTO historial_estados (
            caso_id,
            estado_anterior,
            estado_nuevo,
            comentarios,
            fecha_cambio
        ) VALUES (
            NEW.id,
            OLD.estado_actual,
            NEW.estado_actual,
            CONCAT('Cambio automático de estado: ', OLD.estado_actual, ' -> ', NEW.estado_actual),
            NOW()
        );
    END IF;
END //
DELIMITER ;

-- Índices adicionales para optimizar consultas de reportes
CREATE INDEX idx_casos_fecha_estado ON casos(fecha_creacion, estado_actual);
CREATE INDEX idx_casos_condicion_estado ON casos(condicion_vulnerabilidad, estado_actual);
CREATE INDEX idx_historial_fecha_caso ON historial_estados(fecha_cambio, caso_id);

-- Comentarios en las tablas
ALTER TABLE casos COMMENT = 'Tabla principal de casos del Sistema SCRSDS';
ALTER TABLE users COMMENT = 'Usuarios autorizados del sistema SCRSDS';
ALTER TABLE historial_estados COMMENT = 'Auditoría de cambios de estado de casos';
ALTER TABLE personas COMMENT = 'Tabla de personas (compatibilidad con sistema anterior)';

-- Mostrar resumen de la estructura creada
SELECT 'Base de datos SCRSDS creada exitosamente' as Resultado;
SELECT COUNT(*) as 'Casos de ejemplo insertados' FROM casos;
SELECT COUNT(*) as 'Usuarios creados' FROM users;
SELECT 'admin/operador/visualizador' as 'Usuarios disponibles', 'password' as 'Contraseña por defecto';
