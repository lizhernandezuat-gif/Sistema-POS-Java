package pos;

import java.util.*;

public class InventarioController {
    private ProductoDAO productoDAO;

    public InventarioController() {
        this.productoDAO = new ProductoDAO();
    }

    public boolean agregarProducto(Producto producto) {
        return productoDAO.insertar(producto);
    }

    public boolean actualizarProducto(Producto producto) {
        return productoDAO.actualizar(producto);
    }

    public boolean eliminarProducto(String codigo) {
        return productoDAO.eliminar(codigo);
    }

    public Producto buscarProducto(String codigo) {
        return productoDAO.buscarPorCodigo(codigo);
    }

    public List<Producto> listarProductos() {
        return productoDAO.listarTodos();
    }

    public List<Producto> buscarProductosPorNombre(String nombre) {
        List<Producto> todos = productoDAO.listarTodos();
        List<Producto> resultado = new ArrayList<>();
        
        for (Producto p : todos) {
            if (p.getNombre().toLowerCase().contains(nombre.toLowerCase())) {
                resultado.add(p);
            }
        }
        return resultado;
    }

    public boolean agregarStock(String codigo, int cantidad) {
        Producto p = buscarProducto(codigo);
        if (p != null) {
            p.setStock(p.getStock() + cantidad);
            return productoDAO.actualizarStock(codigo, p.getStock());
        }
        return false;
    }

    public boolean reducirStock(String codigo, int cantidad) {
        Producto p = buscarProducto(codigo);
        if (p != null && p.getStock() >= cantidad) {
            p.setStock(p.getStock() - cantidad);
            return productoDAO.actualizarStock(codigo, p.getStock());
        }
        return false;
    }

    public List<Producto> obtenerProductosBajoStock() {
        return productoDAO.obtenerBajoStock();
    }
}