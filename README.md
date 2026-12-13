<div align="center">

# StreamFlix · Sistema de Recomendación de Películas

**Trabajo final del curso _Artificial Intelligence with Machine Learning in Java_ · SENATI**

![Java](https://img.shields.io/badge/Java-8%2B-ED8B00?logo=openjdk&logoColor=white)
![Weka](https://img.shields.io/badge/Weka-3.8-3C6EB4)
![MySQL](https://img.shields.io/badge/MySQL-8.4-4479A1?logo=mysql&logoColor=white)
![JDBC](https://img.shields.io/badge/JDBC-Connector%2FJ-5C6BC0)
![Swing](https://img.shields.io/badge/UI-Swing-6DB33F)

</div>

Recomendador **híbrido** en Java que combina un **árbol de decisión J48 (Weka)** con **filtrado colaborativo**.
Lee los datos de **MySQL por JDBC** y ordena las recomendaciones en un **árbol binario recursivo**.

---

## Panel de recomendación

Ingresa tu nombre, edad y géneros favoritos, y el modelo te recomienda las películas que más te pueden gustar.
El panel **solo lee** la base de datos: no la modifica.

<div align="center">
  <img src="docs/img/panel.png" alt="Panel Swing del recomendador" width="620">
</div>

---

## Cómo funciona

<div align="center">
  <img src="docs/img/flujo.png" alt="Flujo del sistema" width="760">
</div>

1. **Datos:** 200 películas reales de IMDb, más 60 usuarios y 2100 calificaciones ficticias.
2. **MySQL + JDBC:** `AccesoDB` consulta las tablas y `DataSetUtil` arma el dataset de Weka (`data.arff`).
3. **Árbol J48:** predice si una película le gustará a un usuario según su perfil y las características de la película.
4. **Filtrado colaborativo:** la similitud coseno encuentra usuarios con gustos parecidos.
5. **Puntaje híbrido:** `0.5 · colaborativo + 0.5 · probabilidad J48`.
6. **Recursividad:** las películas se insertan en un árbol binario de búsqueda y se recorren para obtener el top N.

---

## Resultados

| Métrica | Sistema actual (ranking IMDb) | Propuesto (híbrido + J48) |
|---|:---:|:---:|
| Aciertos en el top 3 | 49.4 % | **55.6 %** |
| Nota media de lo recomendado | 3.38 | **3.60** |
| % de la película vista | 76.1 % | **79.9 %** |

| Validación cruzada (10 folds) | Exactitud | F1 (clase "sí") | Kappa |
|---|:---:|:---:|:---:|
| **J48** | **76.0 %** | **0.60** | **0.43** |
| NaiveBayes | 75.5 % | 0.59 | 0.42 |
| ZeroR (línea base) | 67.1 % | — | 0.00 |

La característica más relevante según la ganancia de información es la **afinidad con el género favorito** (0.190), seguida del **rating de IMDb** (0.057). La salida completa del programa está en [`salida.txt`](salida.txt).

---

## Arquitectura

<div align="center">
  <img src="docs/img/arquitectura.jpg" alt="Arquitectura de la solución" width="760">
</div>

```
src/
├── datos/           AccesoDB (JDBC), Pelicula, Usuario
├── utilitarios/     DataSetUtil, Recomendador, ArbolRecomendaciones, Nodo
└── presentacion/    Ejecutable (consola) y PanelRecomendador (ventana Swing)
bd/                  esquema.sql y streamflix.sql (estructura + datos)
datos/               CSV de películas (IMDb), usuarios y calificaciones + generar_datos.py
lib/                 driver JDBC de MySQL
weka.jar             librería Weka 3.8
```

---

## Cómo ejecutarlo

**Requisitos:** Java 8 o superior y MySQL (por ejemplo, con Laragon o XAMPP).

1. **Enciende MySQL** (en Laragon: *Start All*). El proyecto usa el usuario `root` sin contraseña; si el tuyo tiene una, cámbiala en `src/datos/AccesoDB.java`.
2. **Crea la base de datos** importando `bd/streamflix.sql` desde HeidiSQL o phpMyAdmin, o con:
   ```bash
   mysql -u root < bd/streamflix.sql
   ```
3. **Importa el proyecto en Eclipse:** *File → Import → Existing Projects into Workspace*. `weka.jar` y el driver ya vienen enlazados.
4. **Ejecuta** con *Run As → Java Application*:
   - `presentacion.PanelRecomendador` abre la ventana para recibir recomendaciones.
   - `presentacion.Ejecutable` muestra en consola el análisis completo: patrones, árbol, validación y comparación.

> En Java 17 o superior, agrega `--add-opens java.base/java.lang=ALL-UNNAMED` en los *VM arguments* para evitar un aviso de Weka.
> También puedes compilar y ejecutar la versión de consola con `ejecutar.bat`.

---

## Datos

| Tabla | Registros | Origen |
|---|:---:|---|
| `peliculas` | 200 | [IMDb Top 1000](https://huggingface.co/datasets/johnidouglas/imdb_top_1000) (9 géneros) |
| `usuarios` | 60 | Ficticios: edad, género favorito y secundario |
| `calificaciones` | 2100 | Ficticias: nota de 1 a 5 y minutos vistos |

---

<div align="center">

Hecho por **Roberto Ricardo Araujo Ari** · **Rok**
<br>
Ingeniería de Software con Inteligencia Artificial · SENATI Zonal Arequipa – Puno · 2026

</div>
