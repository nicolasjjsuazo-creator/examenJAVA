package com.example.examen_javafx.Conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionMySQL {

    private static final String URL_BD = "jdbc:mysql://localhost:3306/taller_paletas_tt";
    private static final String USUARIO_BD = "root";
    private static final String CLAVE_BD = "";

    private ConexionMySQL() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL_BD, USUARIO_BD, CLAVE_BD);
    }
}