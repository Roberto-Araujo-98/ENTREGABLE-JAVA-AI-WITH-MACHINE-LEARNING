package datos;

// Una fila de la tabla peliculas
public class Pelicula {
	public int id, anio, duracion, metascore, votos; // metascore 0 = sin dato
	public String titulo, genero;
	public double rating;

	public Pelicula(int id, String titulo, int anio, int duracion, String genero, double rating, int metascore, int votos) {
		this.id = id;
		this.titulo = titulo;
		this.anio = anio;
		this.duracion = duracion;
		this.genero = genero;
		this.rating = rating;
		this.metascore = metascore;
		this.votos = votos;
	}
}
