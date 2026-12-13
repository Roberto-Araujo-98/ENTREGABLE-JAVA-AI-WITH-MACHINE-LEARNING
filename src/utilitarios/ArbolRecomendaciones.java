package utilitarios;

import java.util.ArrayList;
import java.util.List;

// Arbol binario de busqueda ordenado por puntaje: guarda y ordena las recomendaciones
public class ArbolRecomendaciones {
	Nodo raiz;

	public void insertar(String pelicula, double puntaje) {
		raiz = insertarRec(raiz, new Nodo(pelicula, puntaje));
	}

	// Puntajes menores a la izquierda y mayores (o iguales) a la derecha
	private Nodo insertarRec(Nodo actual, Nodo nuevo) {
		if (actual == null) {
			return nuevo; // caso base: lugar libre
		}
		if (nuevo.puntaje < actual.puntaje) {
			actual.izquierdo = insertarRec(actual.izquierdo, nuevo);
		} else {
			actual.derecho = insertarRec(actual.derecho, nuevo);
		}
		return actual;
	}

	// Recorrido inverso (derecha, raiz, izquierda): entrega los N de mayor puntaje
	public List<Nodo> mejores(int n) {
		List<Nodo> lista = new ArrayList<Nodo>();
		mejoresRec(raiz, n, lista);
		return lista;
	}

	private void mejoresRec(Nodo nodo, int n, List<Nodo> lista) {
		if (nodo == null || lista.size() >= n) {
			return; // caso base: rama vacia o ya tenemos N
		}
		mejoresRec(nodo.derecho, n, lista);
		if (lista.size() < n) {
			lista.add(nodo);
		}
		mejoresRec(nodo.izquierdo, n, lista);
	}

	// Altura del arbol: mide cuantos pasos toma llegar a la recomendacion mas profunda
	public int altura(Nodo nodo) {
		if (nodo == null) {
			return 0;
		}
		return 1 + Math.max(altura(nodo.izquierdo), altura(nodo.derecho));
	}
}
