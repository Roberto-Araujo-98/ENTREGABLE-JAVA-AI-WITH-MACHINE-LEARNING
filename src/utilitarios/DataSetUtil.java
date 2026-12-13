package utilitarios;

import java.io.File;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

import datos.AccesoDB;
import datos.Pelicula;
import datos.Usuario;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.Utils;
import weka.core.converters.ArffSaver;

public class DataSetUtil {
	public Map<Integer, Pelicula> peliculas = new LinkedHashMap<Integer, Pelicula>();
	public Map<Integer, Usuario> usuarios = new LinkedHashMap<Integer, Usuario>();
	public int[][] notas;       // notas[usuario][pelicula] de 1 a 5, 0 = no la vio
	public int[][] minutos;     // minutos que vio de cada pelicula
	public boolean[][] prueba;  // calificaciones ocultas al modelo para evaluarlo
	public ArrayList<String> generos = new ArrayList<String>(); // en orden de aparicion
	Instances estructura;       // atributos del dataset de Weka

	/**
	 * Lee las tablas de MySQL (JDBC) y prepara la estructura de atributos para Weka
	 */
	public void cargarDatos() throws Exception {
		AccesoDB db = new AccesoDB();
		ResultSet rs = db.cargarRs("select * from peliculas");
		while (rs.next()) {
			peliculas.put(rs.getInt("id"), new Pelicula(rs.getInt("id"), rs.getString("titulo"), rs.getInt("anio"),
					rs.getInt("duracion"), rs.getString("genero"), rs.getDouble("rating_imdb"),
					rs.getInt("metascore"), rs.getInt("votos"))); // metascore NULL llega como 0
			if (!generos.contains(rs.getString("genero"))) {
				generos.add(rs.getString("genero"));
			}
		}
		rs = db.cargarRs("select * from usuarios");
		while (rs.next()) {
			usuarios.put(rs.getInt("id"), new Usuario(rs.getInt("id"), rs.getString("nombre"), rs.getInt("edad"),
					rs.getString("genero_favorito"), rs.getString("genero_secundario")));
		}
		notas = new int[usuarios.size() + 1][peliculas.size() + 1];
		minutos = new int[usuarios.size() + 1][peliculas.size() + 1];
		prueba = new boolean[usuarios.size() + 1][peliculas.size() + 1];
		rs = db.cargarRs("select * from calificaciones");
		while (rs.next()) {
			notas[rs.getInt("usuario_id")][rs.getInt("pelicula_id")] = rs.getInt("puntuacion");
			minutos[rs.getInt("usuario_id")][rs.getInt("pelicula_id")] = rs.getInt("minutos_vistos");
		}

		ArrayList<Attribute> atributos = new ArrayList<Attribute>();
		atributos.add(new Attribute("edad"));
		atributos.add(new Attribute("genero", generos));
		atributos.add(new Attribute("afinidad", Arrays.asList("favorito", "secundario", "ninguno")));
		atributos.add(new Attribute("anio"));
		atributos.add(new Attribute("duracion"));
		atributos.add(new Attribute("rating_imdb"));
		atributos.add(new Attribute("metascore"));
		atributos.add(new Attribute("votos"));
		atributos.add(new Attribute("le_gusta", Arrays.asList("si", "no"))); // clase a predecir
		estructura = new Instances("streamflix", atributos, 0);
		estructura.setClassIndex(estructura.numAttributes() - 1);
	}

	// Nota que el modelo puede ver (las de prueba quedan ocultas)
	public int nota(int u, int p) {
		return prueba[u][p] ? 0 : notas[u][p];
	}

	// Oculta al azar un porcentaje de calificaciones para usarlas como prueba (0 = ninguna)
	public void separarPrueba(double porcentaje) {
		Random azar = new Random(1);
		for (int u = 1; u < notas.length; u++) {
			for (int p = 1; p < notas[u].length; p++) {
				prueba[u][p] = notas[u][p] > 0 && azar.nextDouble() < porcentaje;
			}
		}
	}

	// Convierte un par (usuario, pelicula) en una fila de Weka, con la clase vacia
	public Instance instancia(Usuario u, Pelicula p) {
		int afinidad = p.genero.equals(u.favorito) ? 0 : p.genero.equals(u.secundario) ? 1 : 2;
		double[] valores = { u.edad, generos.indexOf(p.genero), afinidad, p.anio, p.duracion, p.rating,
				p.metascore == 0 ? Utils.missingValue() : p.metascore, p.votos, Utils.missingValue() };
		Instance fila = new DenseInstance(1.0, valores);
		fila.setDataset(estructura);
		return fila;
	}

	/**
	 * Crea el dataset con las calificaciones visibles y lo guarda en data.arff.
	 * Clase: le_gusta = si cuando la nota es 4 o 5
	 */
	public Instances generarDataSet() throws Exception {
		Instances data = new Instances(estructura, 0);
		for (Usuario u : usuarios.values()) {
			for (Pelicula p : peliculas.values()) {
				if (nota(u.id, p.id) > 0) {
					Instance fila = instancia(u, p);
					fila.setClassValue(nota(u.id, p.id) >= 4 ? "si" : "no");
					data.add(fila);
				}
			}
		}
		ArffSaver saver = new ArffSaver();
		saver.setInstances(data);
		saver.setFile(new File("data.arff"));
		saver.writeBatch();
		return data;
	}
}
