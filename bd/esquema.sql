-- Base de datos del sistema de recomendacion StreamFlix
DROP DATABASE IF EXISTS streamflix;
CREATE DATABASE streamflix CHARACTER SET utf8mb4;
USE streamflix;

CREATE TABLE peliculas (
  id          INT PRIMARY KEY,
  titulo      VARCHAR(150) NOT NULL,
  anio        INT,
  duracion    INT,            -- minutos
  genero      VARCHAR(20),    -- genero principal
  rating_imdb DECIMAL(3,1),
  metascore   INT NULL,       -- algunas peliculas no tienen
  votos       INT,
  director    VARCHAR(100)
);

CREATE TABLE usuarios (
  id                INT PRIMARY KEY,
  nombre            VARCHAR(50),
  edad              INT,
  genero_favorito   VARCHAR(20),
  genero_secundario VARCHAR(20)
);

-- Historial de visualizacion: quien vio que, cuanto le gusto y cuanto tiempo la vio
CREATE TABLE calificaciones (
  usuario_id     INT,
  pelicula_id    INT,
  puntuacion     INT,         -- 1 a 5 estrellas
  minutos_vistos INT,
  PRIMARY KEY (usuario_id, pelicula_id),
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
  FOREIGN KEY (pelicula_id) REFERENCES peliculas(id)
);
