package pos;

import java.sql.*;

public class ConexionDB {
    
    private static final String URL = "jdbc:sqlserver://localhost\\SQLEXPRESS;databaseName=tienda_abarrotes;encrypt=false;trustServerCertificate=true";
    private static final String USUARIO = "sa";
    private static final String PASSWORD = "Admin123456";
    
    private static Connection conexion = null;
    
    public static Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            }
            return conexion;
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            return null;
        }
    }
    
    public static void cerrarConexion() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
  /*  public static void main(String[] args) {
        System.out.println("Probando con SA...");
        if (getConexion() != null) {
            System.out.println("🎉 ¡FUNCIONA CON SA!");
            cerrarConexion();
        } else {
            System.out.println("❌ Falla");
        }
    }*/
}