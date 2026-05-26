-- 1. Crear la base de datos si no existe
CREATE DATABASE IF NOT EXISTS db_crud_saul;
-- por si nececito eliminar la base de datos 
-- drop database db_crud_saul;
-- 2. Usar la base de datos creada
USE db_crud_saul;

-- 3. Crear la tabla 'clientes'
CREATE TABLE IF NOT EXISTS clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL
);

-- prueba de que funcione al insertar datos 
-- INSERT INTO clientes (nombre, email) VALUES 
-- ('Saul Hernandez', 'saul@email.com'),
-- ('Maria Lopez', 'maria@email.com'),
-- ('Juan Perez', 'juan@email.com');

-- 5. Verificar que los datos se insertaron
SELECT * FROM clientes;