package pos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;

public class InventarioPanel extends JPanel {
    private InventarioController inventarioController;
    private DefaultTableModel modeloTabla;
    private JTable tablaInventario;
    private DecimalFormat df = new DecimalFormat("#,##0.00");

    public InventarioPanel(InventarioController ic) {
        this.inventarioController = ic;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        // Panel superior - Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        JButton btnAgregar = new JButton("Agregar Producto");
        btnAgregar.addActionListener(e -> mostrarDialogoAgregar());
        panelBotones.add(btnAgregar);

        JButton btnModificar = new JButton("Modificar");
        btnModificar.addActionListener(e -> mostrarDialogoModificar());
        panelBotones.add(btnModificar);

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.addActionListener(e -> eliminarProducto());
        panelBotones.add(btnEliminar);

        JButton btnAgregarStock = new JButton("Agregar Stock");
        btnAgregarStock.addActionListener(e -> agregarStock());
        panelBotones.add(btnAgregarStock);

        JButton btnCambiarPrecio = new JButton("Cambiar Precio");
        btnCambiarPrecio.addActionListener(e -> cambiarPrecio());
        panelBotones.add(btnCambiarPrecio);

        JButton btnBajoStock = new JButton("Productos Bajo Stock");
        btnBajoStock.addActionListener(e -> mostrarBajoStock());
        panelBotones.add(btnBajoStock);

        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.addActionListener(e -> cargarProductos());
        panelBotones.add(btnActualizar);

        add(panelBotones, BorderLayout.NORTH);

        // Tabla
        String[] columnas = {"Código", "Nombre", "Categoría", "P. Compra", "P. Venta", 
                            "Stock", "Stock Mín.", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaInventario = new JTable(modeloTabla);
        JScrollPane scrollTabla = new JScrollPane(tablaInventario);
        add(scrollTabla, BorderLayout.CENTER);

        cargarProductos();
    }

    private void mostrarDialogoAgregar() {
        JDialog dialogo = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Agregar Producto", true);
        dialogo.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtCodigo = new JTextField(15);
        JTextField txtNombre = new JTextField(15);
        JTextField txtCategoria = new JTextField(15);
        JTextField txtPrecioCompra = new JTextField(15);
        JTextField txtPrecioVenta = new JTextField(15);
        JTextField txtStock = new JTextField(15);
        JTextField txtStockMin = new JTextField(15);

        gbc.gridx = 0; gbc.gridy = 0;
        dialogo.add(new JLabel("Código:"), gbc);
        gbc.gridx = 1;
        dialogo.add(txtCodigo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialogo.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1;
        dialogo.add(txtNombre, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialogo.add(new JLabel("Categoría:"), gbc);
        gbc.gridx = 1;
        dialogo.add(txtCategoria, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        dialogo.add(new JLabel("Precio Compra:"), gbc);
        gbc.gridx = 1;
        dialogo.add(txtPrecioCompra, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        dialogo.add(new JLabel("Precio Venta:"), gbc);
        gbc.gridx = 1;
        dialogo.add(txtPrecioVenta, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        dialogo.add(new JLabel("Stock Inicial:"), gbc);
        gbc.gridx = 1;
        dialogo.add(txtStock, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        dialogo.add(new JLabel("Stock Mínimo:"), gbc);
        gbc.gridx = 1;
        dialogo.add(txtStockMin, gbc);

        JPanel panelBotones = new JPanel();
        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");

        btnGuardar.addActionListener(e -> {
            try {
                Producto producto = new Producto(
                    txtCodigo.getText().trim(),
                    txtNombre.getText().trim(),
                    Double.parseDouble(txtPrecioCompra.getText().trim()),
                    Double.parseDouble(txtPrecioVenta.getText().trim()),
                    Integer.parseInt(txtStock.getText().trim()),
                    Integer.parseInt(txtStockMin.getText().trim()),
                    txtCategoria.getText().trim()
                );

                if (inventarioController.agregarProducto(producto)) {
                    JOptionPane.showMessageDialog(dialogo, "Producto agregado correctamente");
                    cargarProductos();
                    dialogo.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialogo, "El código ya existe", "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialogo, "Datos numéricos inválidos", "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancelar.addActionListener(e -> dialogo.dispose());

        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        dialogo.add(panelBotones, gbc);

        dialogo.pack();
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private void mostrarDialogoModificar() {
        int fila = tablaInventario.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto", "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        String codigo = (String) modeloTabla.getValueAt(fila, 0);
        Producto producto = inventarioController.buscarProducto(codigo);

        if (producto == null) return;

        JDialog dialogo = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Modificar Producto", true);
        dialogo.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtNombre = new JTextField(producto.getNombre(), 15);
        JTextField txtCategoria = new JTextField(producto.getCategoria(), 15);
        JTextField txtPrecioCompra = new JTextField(String.valueOf(producto.getPrecioCompra()), 15);
        JTextField txtPrecioVenta = new JTextField(String.valueOf(producto.getPrecioVenta()), 15);
        JTextField txtStockMin = new JTextField(String.valueOf(producto.getStockMinimo()), 15);

        gbc.gridx = 0; gbc.gridy = 0;
        dialogo.add(new JLabel("Código: " + producto.getCodigo()), gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        dialogo.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1;
        dialogo.add(txtNombre, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        dialogo.add(new JLabel("Categoría:"), gbc);
        gbc.gridx = 1;
        dialogo.add(txtCategoria, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        dialogo.add(new JLabel("Precio Compra:"), gbc);
        gbc.gridx = 1;
        dialogo.add(txtPrecioCompra, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        dialogo.add(new JLabel("Precio Venta:"), gbc);
        gbc.gridx = 1;
        dialogo.add(txtPrecioVenta, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        dialogo.add(new JLabel("Stock Mínimo:"), gbc);
        gbc.gridx = 1;
        dialogo.add(txtStockMin, gbc);

        JPanel panelBotones = new JPanel();
        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");

        btnGuardar.addActionListener(e -> {
            try {
                producto.setNombre(txtNombre.getText().trim());
                producto.setCategoria(txtCategoria.getText().trim());
                producto.setPrecioCompra(Double.parseDouble(txtPrecioCompra.getText().trim()));
                producto.setPrecioVenta(Double.parseDouble(txtPrecioVenta.getText().trim()));
                producto.setStockMinimo(Integer.parseInt(txtStockMin.getText().trim()));

                inventarioController.actualizarProducto(producto);
                JOptionPane.showMessageDialog(dialogo, "Producto actualizado correctamente");
                cargarProductos();
                dialogo.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialogo, "Datos numéricos inválidos", "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancelar.addActionListener(e -> dialogo.dispose());

        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        dialogo.add(panelBotones, gbc);

        dialogo.pack();
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private void eliminarProducto() {
        int fila = tablaInventario.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto", "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(this, "¿Eliminar el producto seleccionado?", 
            "Confirmar", JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            String codigo = (String) modeloTabla.getValueAt(fila, 0);
            if (inventarioController.eliminarProducto(codigo)) {
                JOptionPane.showMessageDialog(this, "Producto eliminado correctamente");
                cargarProductos();
            }
        }
    }

    private void agregarStock() {
        int fila = tablaInventario.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto", "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        String codigo = (String) modeloTabla.getValueAt(fila, 0);
        String cantidadStr = JOptionPane.showInputDialog(this, "Ingrese cantidad a agregar:");

        if (cantidadStr != null) {
            try {
                int cantidad = Integer.parseInt(cantidadStr.trim());
                if (cantidad > 0) {
                    inventarioController.agregarStock(codigo, cantidad);
                    JOptionPane.showMessageDialog(this, "Stock actualizado correctamente");
                    cargarProductos();
                } else {
                    JOptionPane.showMessageDialog(this, "Cantidad inválida", "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Cantidad inválida", "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cambiarPrecio() {
        int fila = tablaInventario.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto", "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        String codigo = (String) modeloTabla.getValueAt(fila, 0);
        Producto producto = inventarioController.buscarProducto(codigo);

        if (producto != null) {
            String nuevoPrecioStr = JOptionPane.showInputDialog(this, 
                "Precio actual: $" + df.format(producto.getPrecioVenta()) + "\nIngrese nuevo precio de venta:");

            if (nuevoPrecioStr != null) {
                try {
                    double nuevoPrecio = Double.parseDouble(nuevoPrecioStr.trim());
                    if (nuevoPrecio > 0) {
                        producto.setPrecioVenta(nuevoPrecio);
                        inventarioController.actualizarProducto(producto);
                        JOptionPane.showMessageDialog(this, "Precio actualizado correctamente");
                        cargarProductos();
                    } else {
                        JOptionPane.showMessageDialog(this, "Precio inválido", "Error", 
                            JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Precio inválido", "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void mostrarBajoStock() {
        java.util.List<Producto> productosBajoStock = inventarioController.obtenerProductosBajoStock();
        
        if (productosBajoStock.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay productos con bajo stock", "Información", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder mensaje = new StringBuilder("Productos con stock bajo o agotado:\n\n");
        for (Producto p : productosBajoStock) {
            mensaje.append(String.format("%s - %s: Stock=%d (Mín=%d)\n", 
                p.getCodigo(), p.getNombre(), p.getStock(), p.getStockMinimo()));
        }

        JTextArea textArea = new JTextArea(mensaje.toString());
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        
        JOptionPane.showMessageDialog(this, scrollPane, "Productos Bajo Stock", 
            JOptionPane.WARNING_MESSAGE);
    }

    private void cargarProductos() {
        modeloTabla.setRowCount(0);
        java.util.List<Producto> productos = inventarioController.listarProductos();

        for (Producto p : productos) {
            String estado = p.getStock() <= p.getStockMinimo() ? "⚠️ BAJO STOCK" : "OK";
            modeloTabla.addRow(new Object[]{
                p.getCodigo(),
                p.getNombre(),
                p.getCategoria(),
                "$" + df.format(p.getPrecioCompra()),
                "$" + df.format(p.getPrecioVenta()),
                p.getStock(),
                p.getStockMinimo(),
                estado
            });
        }
    }
}