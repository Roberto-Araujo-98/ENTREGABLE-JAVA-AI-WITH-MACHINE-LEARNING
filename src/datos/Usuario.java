package datos;

// Una fila de la tabla usuarios
public class Usuario {
	public int id, edad;
	public String nombre, favorito, secundario; // generos que prefiere

	public Usuario(int id, String nombre, int edad, String favorito, String secundario) {
		this.id = id;
		this.nombre = nombre;
		this.edad = edad;
		this.favorito = favorito;
		this.secundario = secundario;
	}
}
