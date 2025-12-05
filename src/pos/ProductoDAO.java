package pos;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {
    
    // Insertar producto
    public boolean insertar(Producto p) {
        String sql = "INSERT INTO PRODUCTOS (nombre_producto, codigo_barras, id_categoria, " +
                    "precio_compra, precio_venta, stock_actual, stock_minimo) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getCodigo());
            ps.setInt(3, 1); // Categoría por defecto
            ps.setDouble(4, p.getPrecioCompra());
            ps.setDouble(5, p.getPrecioVenta());
            ps.setInt(6, p.getStock());
            ps.setInt(7, p.getStockMinimo());
            
            int filas = ps.executeUpdate();
            return filas > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al insertar producto: " + e.getMessage());
            return false;
        }
    }
    
    // Buscar producto por código de barras
    public Producto buscarPorCodigo(String codigo) {
        String sql = "SELECT * FROM PRODUCTOS WHERE codigo_barras = ? AND activo = 1";
        
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return new Producto(
                    rs.getString("codigo_barras"),
                    rs.getString("nombre_producto"),
                    rs.getDouble("precio_compra"),
                    rs.getDouble("precio_venta"),
                    rs.getInt("stock_actual"),
                    rs.getInt("stock_minimo"),
                    "General"
                );
            }
            
        } catch (SQLException e) {
            System.err.println("Error al buscar producto: " + e.getMessage());
        }
        return null;
    }
    
    // Listar todos los productos
    public List<Producto> listarTodos() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM PRODUCTOS WHERE activo = 1 ORDER BY nombre_producto";
        
        try (Connection conn = ConexionDB.getConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Producto p = new Producto(
                    rs.getString("codigo_barras"),
                    rs.getString("nombre_producto"),
                    rs.getDouble("precio_compra"),
                    rs.getDouble("precio_venta"),
                    rs.getInt("stock_actual"),
                    rs.getInt("stock_minimo"),
                    "General"
                );
                lista.add(p);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al listar productos: " + e.getMessage());
        }
        return lista;
    }
    
    // Actualizar producto
    public boolean actualizar(Producto p) {
        String sql = "UPDATE PRODUCTOS SET nombre_producto = ?, precio_compra = ?, " +
                    "precio_venta = ?, stock_actual = ?, stock_minimo = ? " +
                    "WHERE codigo_barras = ?";
        
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPrecioCompra());
            ps.setDouble(3, p.getPrecioVenta());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getStockMinimo());
            ps.setString(6, p.getCodigo());
            
            int filas = ps.executeUpdate();
            return filas > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al actualizar producto: " + e.getMessage());
            return false;
        }
    }
    
    // Eliminar producto
    public boolean eliminar(String codigo) {
        String sql = "UPDATE PRODUCTOS SET activo = 0 WHERE codigo_barras = ?";
        
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            return filas > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al eliminar producto: " + e.getMessage());
            return false;
        }
    }
    
    // Actualizar stock
    public boolean actualizarStock(String codigo, int nuevoStock) {
        String sql = "UPDATE PRODUCTOS SET stock_actual = ? WHERE codigo_barras = ?";
        
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, nuevoStock);
            ps.setString(2, codigo);
            
            int filas = ps.executeUpdate();
            return filas > 0;
            
        } catch (SQLException e) {
            System.err.println("Error al actualizar stock: " + e.getMessage());
            return false;
        }
    }
    
    // Buscar productos con bajo stock
    public List<Producto> obtenerBajoStock() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM PRODUCTOS WHERE stock_actual <= stock_minimo AND activo = 1";
        
        try (Connection conn = ConexionDB.getConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Producto p = new Producto(
                    rs.getString("codigo_barras"),
                    rs.getString("nombre_producto"),
                    rs.getDouble("precio_compra"),
                    rs.getDouble("precio_venta"),
                    rs.getInt("stock_actual"),
                    rs.getInt("stock_minimo"),
                    "General"
                );
                lista.add(p);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al obtener productos bajo stock: " + e.getMessage());
        }
        return lista;
    }
}