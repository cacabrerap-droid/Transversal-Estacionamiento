CREATE DATABASE IF NOT EXISTS estacionamiento;
USE estacionamiento;
CREATE TABLE tipo_vehiculo (
  id INT PRIMARY KEY,
  nombre VARCHAR(20) NOT NULL UNIQUE
);
CREATE TABLE vehiculo (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  id_tipo INT NOT NULL,
  codigo VARCHAR(20) NOT NULL UNIQUE,
  patente VARCHAR(10) NOT NULL UNIQUE,
  puertas INT NULL CHECK (puertas > 0),
  cilindrada_cc INT NULL CHECK (cilindrada_cc > 0),
  FOREIGN KEY (id_tipo) REFERENCES tipo_vehiculo(id)
);
INSERT INTO tipo_vehiculo VALUES (1,'Automovil'), (2,'Motocicleta');
