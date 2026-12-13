package datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AccesoDB {
	// Base de datos local en MySQL (Laragon/XAMPP: usuario root sin contraseña)
	static final String URL = "jdbc:mysql://localhost:3306/streamflix";
	static final String USUARIO = "root";
	static final String CLAVE = "";
	static Connection cn; // una sola conexion para todo el programa

	/**
	 * Ejecuta una consulta SELECT y retorna sus filas
	 * @return {@link ResultSet}
	 */
	public ResultSet cargarRs(String sql) throws SQLException {
		if (cn == null) {
			cn = DriverManager.getConnection(URL, USUARIO, CLAVE);
		}
		PreparedStatement ps = cn.prepareStatement(sql);
		return ps.executeQuery();
	}
}
