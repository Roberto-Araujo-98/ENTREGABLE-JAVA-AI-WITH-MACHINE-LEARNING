# Prepara los datos del caso StreamFlix a partir del IMDb Top 1000.
# - peliculas.csv: 200 peliculas reales (muestra por genero).
# - usuarios.csv y calificaciones.csv: datos ficticios con patrones de gusto.
# Uso: python generar_datos.py imdb_top_1000.csv
import csv, random, sys

random.seed(42)  # misma semilla = mismos datos en cada ejecucion

GENEROS = {"Drama": "Drama", "Action": "Accion", "Comedy": "Comedia", "Crime": "Crimen",
           "Animation": "Animacion", "Adventure": "Aventura", "Biography": "Biografia",
           "Mystery": "Misterio", "Horror": "Terror"}
CUOTA = {"Drama": 30, "Accion": 30, "Comedia": 30, "Crimen": 25, "Animacion": 25,
         "Aventura": 25, "Biografia": 15, "Misterio": 10, "Terror": 10}  # total 200

# 1. Peliculas reales de IMDb, agrupadas por su genero principal
imdb = list(csv.DictReader(open(sys.argv[1], encoding="utf-8")))
por_genero = {g: [] for g in CUOTA}
for f in imdb:
    g = GENEROS.get(f["Genre"].split(",")[0].strip())
    if g:
        por_genero[g].append(f)

peliculas = []
for g, n in CUOTA.items():
    for f in random.sample(por_genero[g], n):
        peliculas.append({"titulo": f["Series_Title"], "anio": f["Released_Year"],
                          "duracion": f["Runtime"].split()[0], "genero": g,
                          "rating_imdb": f["IMDB_Rating"], "metascore": f["Meta_score"],
                          "votos": f["No_of_Votes"], "director": f["Director"]})
for i, p in enumerate(peliculas, 1):
    p["id"] = i
    if not p["anio"].isdigit():  # un registro de IMDb trae "PG" como anio
        p["anio"] = "1995"

# 2. Usuarios ficticios: cada uno tiene un genero favorito y uno secundario
nombres = ["Ana", "Luis", "Carla", "Jorge", "Rosa", "Diego", "Lucia", "Miguel", "Sofia", "Pedro",
           "Valeria", "Andres", "Camila", "Jose", "Daniela", "Carlos", "Paula", "Raul", "Elena", "Mario"]
lista = list(CUOTA)
usuarios = []
for i in range(1, 61):
    fav, sec = random.sample(lista, 2)
    usuarios.append({"id": i, "nombre": f"{random.choice(nombres)} {i:02d}",
                     "edad": random.randint(16, 65), "genero_favorito": fav, "genero_secundario": sec})

# 3. Calificaciones ficticias (1 a 5): suben si el genero coincide y si la pelicula es buena en IMDb
calificaciones = []
for u in usuarios:
    favoritas = [p for p in peliculas if p["genero"] in (u["genero_favorito"], u["genero_secundario"])]
    vistas = random.sample(favoritas, min(15, len(favoritas)))
    vistas += random.sample([p for p in peliculas if p not in vistas], 20)
    for p in vistas:
        nota = 2.4 + (float(p["rating_imdb"]) - 8.0) * 1.5 + random.gauss(0, 0.8)
        if p["genero"] == u["genero_favorito"]:
            nota += 1.6
        elif p["genero"] == u["genero_secundario"]:
            nota += 0.8
        if u["edad"] < 25 and p["genero"] in ("Animacion", "Accion"):
            nota += 0.5
        nota = max(1, min(5, round(nota)))
        visto = max(0.1, min(1.0, 0.2 + 0.17 * nota + random.gauss(0, 0.08)))
        calificaciones.append({"usuario_id": u["id"], "pelicula_id": p["id"], "puntuacion": nota,
                               "minutos_vistos": round(int(p["duracion"]) * visto)})

def guardar(nombre, filas):
    with open(nombre, "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=list(filas[0]))
        w.writeheader()
        w.writerows(filas)

campos = ["id", "titulo", "anio", "duracion", "genero", "rating_imdb", "metascore", "votos", "director"]
guardar("peliculas.csv", [{k: p[k] for k in campos} for p in peliculas])
guardar("usuarios.csv", usuarios)
guardar("calificaciones.csv", calificaciones)

# 4. Script SQL con la estructura y los datos para MySQL
def txt(v):
    return "NULL" if v == "" else "'" + str(v).replace("'", "''") + "'"

with open("../bd/streamflix.sql", "w", encoding="utf-8") as s:
    s.write(open("../bd/esquema.sql", encoding="utf-8").read() + "\n")
    s.write("INSERT INTO peliculas VALUES\n" + ",\n".join(
        "(" + ",".join(txt(p[k]) for k in campos) + ")" for p in peliculas) + ";\n\n")
    s.write("INSERT INTO usuarios VALUES\n" + ",\n".join(
        f"({u['id']},{txt(u['nombre'])},{u['edad']},{txt(u['genero_favorito'])},{txt(u['genero_secundario'])})"
        for u in usuarios) + ";\n\n")
    s.write("INSERT INTO calificaciones VALUES\n" + ",\n".join(
        f"({c['usuario_id']},{c['pelicula_id']},{c['puntuacion']},{c['minutos_vistos']})"
        for c in calificaciones) + ";\n")

print(len(peliculas), "peliculas,", len(usuarios), "usuarios,", len(calificaciones), "calificaciones")
