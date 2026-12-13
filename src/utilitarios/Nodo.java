package utilitarios;

public class Nodo {
	public String pelicula;
	public double puntaje;
	public Nodo izquierdo;
	public Nodo derecho;

	public Nodo(String pelicula, double puntaje) {
		this.pelicula = pelicula;
		this.puntaje = puntaje;
	}
}
