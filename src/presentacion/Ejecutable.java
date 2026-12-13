package presentacion;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Random;

import datos.AccesoDB;
import datos.Usuario;
import utilitarios.DataSetUtil;
import utilitarios.Nodo;
import utilitarios.Recomendador;
import weka.attributeSelection.AttributeSelection;
import weka.attributeSelection.InfoGainAttributeEval;
import weka.attributeSelection.Ranker;
import weka.classifiers.Classifier;
import weka.classifiers.Evaluation;
import weka.classifiers.bayes.NaiveBayes;
import weka.classifiers.rules.ZeroR;
import weka.classifiers.trees.J48;
import weka.core.Instances;

public class Ejecutable {
	public static void main(String[] args) throws Exception {
		// ---1. CARGA DE DATOS DESDE MYSQL (JDBC)---
		DataSetUtil util = new DataSetUtil();
		try {
			util.cargarDatos();
		} catch (SQLException e) {
			System.out.println("No se pudo conectar a MySQL: " + e.getMessage());
			System.out.println("Enciende MySQL (Laragon > Start All) e importa bd/streamflix.sql si aun no existe la BD.");
			return;
		}
		System.out.println("=== 1. DATOS CARGADOS DESDE MYSQL ===");
		System.out.println("Peliculas: " + util.peliculas.size() + " | Usuarios: " + util.usuarios.size());

		// ---2. PATRONES Y CORRELACIONES---
		System.out.println("\n=== 2. PATRONES DE COMPORTAMIENTO ===");
		AccesoDB db = new AccesoDB();
		ResultSet rs = db.cargarRs("select p.genero, count(*) vistas, avg(c.puntuacion) nota, "
				+ "avg(c.minutos_vistos / p.duracion) * 100 visto from calificaciones c "
				+ "join peliculas p on p.id = c.pelicula_id group by p.genero order by nota desc");
		System.out.printf("%-10s %7s %6s %8s%n", "Genero", "Vistas", "Nota", "% visto");
		while (rs.next()) {
			System.out.printf("%-10s %7d %6.2f %7.1f%%%n", rs.getString("genero"), rs.getInt("vistas"), rs.getDouble("nota"), rs.getDouble("visto"));
		}
		rs = db.cargarRs("select case when p.genero = u.genero_favorito then 'favorito' "
				+ "when p.genero = u.genero_secundario then 'secundario' else 'ninguno' end afinidad, "
				+ "avg(c.puntuacion) nota from calificaciones c join peliculas p on p.id = c.pelicula_id "
				+ "join usuarios u on u.id = c.usuario_id group by afinidad order by nota desc");
		System.out.println("Nota media segun afinidad con el genero:");
		while (rs.next()) {
			System.out.printf("  %-10s %.2f%n", rs.getString("afinidad"), rs.getDouble("nota"));
		}
		System.out.printf("Correlacion rating IMDb vs nota del usuario: %.2f%n", correlacion(util, true));
		System.out.printf("Correlacion nota vs %% de la pelicula vista: %.2f%n", correlacion(util, false));

		// ---3. DATASET Y CARACTERISTICAS MAS RELEVANTES---
		Instances data = util.generarDataSet();
		System.out.println("\n=== 3. DATASET (data.arff): " + data.numInstances() + " calificaciones ===");
		AttributeSelection seleccion = new AttributeSelection();
		seleccion.setEvaluator(new InfoGainAttributeEval());
		seleccion.setSearch(new Ranker());
		seleccion.SelectAttributes(data);
		System.out.println("Ganancia de informacion por caracteristica:");
		for (double[] fila : seleccion.rankedAttributes()) {
			System.out.printf("  %-12s %.4f%n", data.attribute((int) fila[0]).name(), fila[1]);
		}

		// ---4. VALIDACION CRUZADA (10 FOLDS)---
		System.out.println("\n=== 4. VALIDACION CRUZADA 10 FOLDS (clase 'si le gusta') ===");
		Classifier[] modelos = { new J48(), new NaiveBayes(), new ZeroR() };
		Evaluation evalJ48 = null;
		for (Classifier modelo : modelos) {
			Evaluation eval = new Evaluation(data);
			eval.crossValidateModel(modelo, data, 10, new Random(1));
			System.out.printf("%-11s exactitud %5.1f%% | precision %.2f | recall %.2f | F1 %.2f | kappa %.2f%n",
					modelo.getClass().getSimpleName(), eval.pctCorrect(), eval.precision(0), eval.recall(0), eval.fMeasure(0), eval.kappa());
			if (evalJ48 == null) {
				evalJ48 = eval;
			}
		}
		System.out.println(evalJ48.toMatrixString("Matriz de confusion J48:"));

		// ---5. COMPARACION CON EL SISTEMA ACTUAL---
		System.out.println("=== 5. SISTEMA ACTUAL VS PROPUESTO (20% de calificaciones ocultas) ===");
		util.separarPrueba(0.2);
		J48 arbolPrueba = new J48();
		arbolPrueba.buildClassifier(util.generarDataSet());
		new Recomendador(util, arbolPrueba).compararConSistemaActual();

		// ---6. MODELO FINAL Y RECOMENDACIONES---
		util.separarPrueba(0); // vuelve a usar todas las calificaciones
		long inicio = System.nanoTime();
		J48 arbol = new J48();
		arbol.buildClassifier(util.generarDataSet());
		long msEntrenar = (System.nanoTime() - inicio) / 1_000_000;
		System.out.println("\n=== 6. ARBOL DE DECISION FINAL ===");
		System.out.println(arbol);

		Recomendador recomendador = new Recomendador(util, arbol);
		Usuario usuario = util.usuarios.get(1);
		System.out.println("=== 7. RECOMENDACIONES PARA " + usuario.nombre + " (edad " + usuario.edad
				+ ", le gusta " + usuario.favorito + " y " + usuario.secundario + ") ===");
		inicio = System.nanoTime();
		List<Nodo> top = recomendador.recomendar(usuario, 5);
		long msRecomendar = (System.nanoTime() - inicio) / 1_000_000;
		for (int i = 0; i < top.size(); i++) {
			System.out.printf("%d. %-55s puntaje %.3f%n", i + 1, top.get(i).pelicula, top.get(i).puntaje);
		}

		// ---8. PRUEBA DE RENDIMIENTO---
		System.out.println("\n=== 8. RENDIMIENTO ===");
		System.out.println("Entrenamiento J48: " + msEntrenar + " ms");
		System.out.println("Recomendar a un usuario (todas sus peliculas no vistas): " + msRecomendar + " ms");
	}

	// Correlacion de Pearson sobre todas las calificaciones:
	// conRating = true -> rating IMDb vs nota; false -> nota vs % visto
	static double correlacion(DataSetUtil util, boolean conRating) {
		double n = 0, sx = 0, sy = 0, sxx = 0, syy = 0, sxy = 0;
		for (int u = 1; u < util.notas.length; u++) {
			for (int p = 1; p < util.notas[u].length; p++) {
				if (util.notas[u][p] == 0) {
					continue;
				}
				double nota = util.notas[u][p];
				double x = conRating ? util.peliculas.get(p).rating : nota;
				double y = conRating ? nota : (double) util.minutos[u][p] / util.peliculas.get(p).duracion;
				n++; sx += x; sy += y; sxx += x * x; syy += y * y; sxy += x * y;
			}
		}
		return (n * sxy - sx * sy) / Math.sqrt((n * sxx - sx * sx) * (n * syy - sy * sy));
	}
}
