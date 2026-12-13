# Sistema de Recomendación de Películas - StreamFlix

Trabajo final del curso **Artificial Intelligence with Machine Learning in Java** (SENATI).
Recomendador híbrido en Java: **árbol de decisión J48 (Weka)** + **filtrado colaborativo**, con datos en **MySQL** leídos por **JDBC** y las recomendaciones ordenadas en un **árbol binario recursivo**.

## Estructura (3 capas)

```
src/datos/          AccesoDB (JDBC), Pelicula, Usuario
src/utilitarios/    DataSetUtil (dataset Weka), Recomendador, ArbolRecomendaciones, Nodo
src/presentacion/   Ejecutable (consola) y PanelRecomendador (ventana Swing)
bd/                 esquema.sql y streamflix.sql (estructura + datos)
datos/              CSV de películas (IMDb), usuarios y calificaciones (ficticios) + generar_datos.py
lib/                driver JDBC de MySQL
weka.jar            librería Weka 3.8
```

## Datos

- 200 películas reales del conjunto público IMDb Top 1000 (9 géneros).
- 60 usuarios y 2100 calificaciones ficticias (nota 1-5 y minutos vistos), generadas con `datos/generar_datos.py`.

## Cómo ejecutar

1. Encender MySQL (Laragon/XAMPP, usuario `root` sin contraseña) e importar `bd/streamflix.sql` (HeidiSQL, phpMyAdmin o `mysql -u root < bd/streamflix.sql`).
2. Ejecutar `ejecutar.bat`, o importar la carpeta en Eclipse (File > Import > Existing Projects) y correr `presentacion.Ejecutable`.
3. **Panel con ventana (Swing):** ejecutar `presentacion.PanelRecomendador`, ingresar nombre, edad y géneros, y pulsar *Recomendar*. Solo lee MySQL, no modifica la base de datos.

   En Java 17+ conviene agregar `--add-opens java.base/java.lang=ALL-UNNAMED` como argumento de la VM para evitar un aviso de Weka.

## Resultados (ver `salida.txt`)

| Métrica | Resultado |
|---|---|
| Validación cruzada 10 folds J48 | 76.0% (ZeroR 67.1%) |
| Aciertos top 3: actual (ranking IMDb) vs propuesto | 49.4% vs 55.6% |
| Nota media de lo recomendado | 3.38 vs 3.60 |
| % de película vista | 76.1% vs 79.9% |
