package pos;

import java.sql.*;

public class UsuarioDAO {
    
    // Autenticar usuario
    public Usuario autenticar(String nombreUsuario, String password) {
        String sql = "SELECT * FROM USUARIOS WHERE nombre_usuario = ? AND password = ? AND activo = 1";
        
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, nombreUsuario);
            ps.setString(2, password);
            
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                Usuario usuario = new Usuario();
                usuario.setIdUsuario(rs.getInt("id_usuario"));
                usuario.setNombreUsuario(rs.getString("nombre_usuario"));
                usuario.setNombreCompleto(rs.getString("nombre_completo"));
                usuario.setTipoUsuario(rs.getString("tipo_usuario"));
                usuario.setActivo(rs.getBoolean("activo"));
                usuario.setFechaCreacion(rs.getTimestamp("fecha_creacion"));
                return usuario;
            }
            
        } catch (SQLException e) {
            System.err.println("Error al autenticar usuario: " + e.getMessage());
        }
        return null;
    }
    
    // Insertar nuevo usuario
    public boolean insertar(Usuario usuario) {
        String sql = "INSERT INTO USUARIOS (nombre_usuario, password, nombre_completo, tipo_usuario) " +
                    "VALUES (?, ?, ?, ?)";
        
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, usuario.getNombreUsuario());
            ps.setString(2, usuario.getPassword());
            ps.setString(3, usuario.getNombreCompleto());
            ps.setString(4, usuario.getTipoUsuario());
            
            int filas = ps.executeUpdate();
            return filas > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al insertar usuario: " + e.getMessage());
            return false;
        }
    }
    
    // Cambiar contraseña
    public boolean cambiarPassword(String nombreUsuario, String passwordAntigua, String passwordNueva) {
        // verificar que la contraseña antigua sea correcta
        if (autenticar(nombreUsuario, passwordAntigua) == null) {
            return false;
        }
        
        String sql = "UPDATE USUARIOS SET password = ? WHERE nombre_usuario = ?";
        
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, passwordNueva);
            ps.setString(2, nombreUsuario);
            
            int filas = ps.executeUpdate();
            return filas > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al cambiar contraseña: " + e.getMessage());
            return false;
        }
    }
}