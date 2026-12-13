package utilitarios;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import datos.Pelicula;
import datos.Usuario;
import weka.classifiers.Classifier;

// Sistema hibrido: filtrado colaborativo (usuarios parecidos) + arbol de decision (caracteristicas)
public class Recomendador {
	DataSetUtil util;
	Classifier arbol;

	public Recomendador(DataSetUtil util, Classifier arbol) {
		this.util = util;
		this.arbol = arbol;
	}

	// Similitud coseno entre dos usuarios segun las notas que dieron
	double similitud(int a, int b) {
		double producto = 0, normaA = 0, normaB = 0;
		for (int p = 1; p < util.notas[a].length; p++) {
			int x = util.nota(a, p), y = util.nota(b, p);
			producto += x * y;
			normaA += x * x;
			normaB += y * y;
		}
		return normaA == 0 || normaB == 0 ? 0 : producto / Math.sqrt(normaA * normaB);
	}

	// Nota estimada (1 a 5): promedio de lo que opinaron los demas, pesando mas a los parecidos
	double notaColaborativa(int u, int p) {
		double suma = 0, pesos = 0, sumaTodos = 0, cuenta = 0;
		for (int otro : util.usuarios.keySet()) {
			if (otro == u || util.nota(otro, p) == 0) {
				continue;
			}
			double s = Math.pow(similitud(u, otro), 2); // al cuadrado para dar mas peso a los mas parecidos
			suma += s * util.nota(otro, p);
			pesos += s;
			sumaTodos += util.nota(otro, p);
			cuenta++;
		}
		if (pesos == 0) {
			// usuario sin historial (arranque en frio): nota promedio de la comunidad
			return cuenta == 0 ? 3 : sumaTodos / cuenta;
		}
		return suma / pesos;
	}

	// Probabilidad de "si le gusta" segun el arbol J48 (indice 0 = si)
	double probabilidadArbol(Usuario u, Pelicula p) throws Exception {
		return arbol.distributionForInstance(util.instancia(u, p))[0];
	}

	// Puntaje final de 0 a 1: mitad colaborativo, mitad arbol de decision
	public double puntaje(Usuario u, Pelicula p) throws Exception {
		return 0.5 * (notaColaborativa(u.id, p.id) - 1) / 4 + 0.5 * probabilidadArbol(u, p);
	}

	// Las N mejores peliculas que el usuario aun no ha visto
	public List<Nodo> recomendar(Usuario u, int n) throws Exception {
		ArbolRecomendaciones ranking = new ArbolRecomendaciones();
		for (Pelicula p : util.peliculas.values()) {
			if (util.nota(u.id, p.id) == 0) {
				ranking.insertar(p.titulo + " [" + p.genero + ", IMDb " + p.rating + "]", puntaje(u, p));
			}
		}
		System.out.println("Altura del arbol de recomendaciones: " + ranking.altura(ranking.raiz));
		return ranking.mejores(n);
	}

	// Compara con el sistema actual (ranking general por rating IMDb) usando las calificaciones ocultas:
	// a cada usuario se le ordenan sus peliculas de prueba y se evalua el top 3 de cada sistema
	public void compararConSistemaActual() throws Exception {
		double[] actual = new double[3], propuesto = new double[3]; // aciertos, nota media, % visto
		int total = 0;
		for (Usuario u : util.usuarios.values()) {
			List<Pelicula> pruebas = new ArrayList<Pelicula>();
			Map<Pelicula, Double> puntajes = new HashMap<Pelicula, Double>();
			for (Pelicula p : util.peliculas.values()) {
				if (util.prueba[u.id][p.id]) {
					pruebas.add(p);
					puntajes.put(p, puntaje(u, p));
				}
			}
			if (pruebas.size() < 3) {
				continue;
			}
			List<Pelicula> porRating = new ArrayList<>(pruebas);
			porRating.sort((a, b) -> Double.compare(b.rating, a.rating));
			List<Pelicula> porPuntaje = new ArrayList<>(pruebas);
			porPuntaje.sort((a, b) -> Double.compare(puntajes.get(b), puntajes.get(a)));
			for (int i = 0; i < 3; i++) {
				acumular(actual, u, porRating.get(i));
				acumular(propuesto, u, porPuntaje.get(i));
				total++;
			}
		}
		System.out.printf("%-28s %10s %12s %12s%n", "Sistema", "Aciertos", "Nota media", "% visto");
		System.out.printf("%-28s %9.1f%% %12.2f %11.1f%%%n", "Actual (ranking IMDb)", 100 * actual[0] / total, actual[1] / total, 100 * actual[2] / total);
		System.out.printf("%-28s %9.1f%% %12.2f %11.1f%%%n", "Propuesto (hibrido + J48)", 100 * propuesto[0] / total, propuesto[1] / total, 100 * propuesto[2] / total);
	}

	private void acumular(double[] m, Usuario u, Pelicula p) {
		int nota = util.notas[u.id][p.id];
		m[0] += nota >= 4 ? 1 : 0;
		m[1] += nota;
		m[2] += (double) util.minutos[u.id][p.id] / p.duracion;
	}
}
