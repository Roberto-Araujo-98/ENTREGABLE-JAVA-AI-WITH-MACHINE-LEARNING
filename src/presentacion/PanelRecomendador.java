package presentacion;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import datos.Usuario;
import utilitarios.DataSetUtil;
import utilitarios.Nodo;
import utilitarios.Recomendador;
import weka.classifiers.trees.J48;

// Ventana para ingresar tu perfil y recibir recomendaciones de peliculas
public class PanelRecomendador {
	public static void main(String[] args) throws Exception {
		// Carga los datos de MySQL y entrena el arbol J48 una sola vez
		DataSetUtil util = new DataSetUtil();
		try {
			util.cargarDatos();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, "No se pudo conectar a MySQL.\nEnciende Laragon (Start All) e intenta de nuevo.");
			return;
		}
		J48 arbol = new J48();
		arbol.setMinNumObj(10); // hojas con al menos 10 casos: evita reglas con muy pocos ejemplos
		arbol.buildClassifier(util.generarDataSet());
		Recomendador recomendador = new Recomendador(util, arbol);

		// Formulario
		String[] generos = util.generos.toArray(new String[0]);
		JTextField nombre = new JTextField("Invitado");
		JSpinner edad = new JSpinner(new SpinnerNumberModel(20, 10, 90, 1));
		JComboBox<String> favorito = new JComboBox<String>(generos);
		JComboBox<String> secundario = new JComboBox<String>(generos);
		secundario.setSelectedIndex(1);
		JSpinner cantidad = new JSpinner(new SpinnerNumberModel(5, 1, 10, 1));
		JButton boton = new JButton("Recomendar");

		JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
		formulario.add(new JLabel("Nombre:"));
		formulario.add(nombre);
		formulario.add(new JLabel("Edad:"));
		formulario.add(edad);
		formulario.add(new JLabel("Género favorito:"));
		formulario.add(favorito);
		formulario.add(new JLabel("Género secundario:"));
		formulario.add(secundario);
		formulario.add(new JLabel("¿Cuántas películas?"));
		formulario.add(cantidad);
		formulario.add(new JLabel());
		formulario.add(boton);

		JTextArea resultado = new JTextArea(12, 80);
		resultado.setEditable(false);
		resultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
		resultado.setText("Completa tus datos y pulsa Recomendar.");

		boton.addActionListener(evento -> {
			// id 0 = fila libre de la matriz de notas: usuario nuevo sin historial
			Usuario usuario = new Usuario(0, nombre.getText(), (Integer) edad.getValue(),
					(String) favorito.getSelectedItem(), (String) secundario.getSelectedItem());
			try {
				List<Nodo> top = recomendador.recomendar(usuario, (Integer) cantidad.getValue());
				StringBuilder texto = new StringBuilder("Recomendaciones para " + usuario.nombre + ":\n\n");
				for (int i = 0; i < top.size(); i++) {
					texto.append(String.format("%2d. %-55s puntaje %.3f%n", i + 1, top.get(i).pelicula, top.get(i).puntaje));
				}
				texto.append("\nPuntaje = 50% árbol J48 (tu perfil) + 50% nota promedio de otros usuarios.");
				resultado.setText(texto.toString());
				resultado.setCaretPosition(0); // muestra el inicio del texto
			} catch (Exception e) {
				resultado.setText("Error al recomendar: " + e.getMessage());
			}
		});

		JPanel contenido = new JPanel(new BorderLayout(10, 10));
		contenido.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		contenido.add(formulario, BorderLayout.NORTH);
		contenido.add(new JScrollPane(resultado), BorderLayout.CENTER);

		JFrame ventana = new JFrame("StreamFlix - Recomendador de Películas");
		ventana.setContentPane(contenido);
		ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		ventana.pack();
		ventana.setLocationRelativeTo(null);
		ventana.setVisible(true);
	}
}
