package pos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class VentasPanel extends JPanel {
    private InventarioController inventarioController;
    private VentasController ventasController;
    private Venta ventaActual;
    private DefaultTableModel modeloTabla;
    private JTable tablaProductos;
    private JTextField txtCodigo, txtCantidad, txtDescuento;
    private JLabel lblSubtotal, lblDescuento, lblTotal;
    private DecimalFormat df = new DecimalFormat("#,##0.00");

    public VentasPanel(InventarioController ic, VentasController vc) {
        this.inventarioController = ic;
        this.ventasController = vc;
        this.ventaActual = vc.crearVenta();
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        // Panel superior - Información
        JPanel panelInfo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelInfo.add(new JLabel("Ticket No: " + ventaActual.getNumeroTicket()));
        add(panelInfo, BorderLayout.NORTH);

        // Panel central - Tabla y entrada de productos
        JPanel panelCentro = new JPanel(new BorderLayout(5, 5));
        
        // Tabla de productos
        String[] columnas = {"Código", "Producto", "Cantidad", "Precio Unit.", "Subtotal"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaProductos = new JTable(modeloTabla);
        JScrollPane scrollTabla = new JScrollPane(tablaProductos);
        panelCentro.add(scrollTabla, BorderLayout.CENTER);

        // Panel de entrada de productos
        JPanel panelEntrada = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panelEntrada.add(new JLabel("Código:"), gbc);
        gbc.gridx = 1;
        txtCodigo = new JTextField(15);
        panelEntrada.add(txtCodigo, gbc);

        gbc.gridx = 2; gbc.gridy = 0;
        panelEntrada.add(new JLabel("Cantidad:"), gbc);
        gbc.gridx = 3;
        txtCantidad = new JTextField(5);
        txtCantidad.setText("1");
        panelEntrada.add(txtCantidad, gbc);

        gbc.gridx = 4;
        JButton btnAgregar = new JButton("Agregar (F1)");
        btnAgregar.addActionListener(e -> agregarProducto());
        panelEntrada.add(btnAgregar, gbc);

        gbc.gridx = 5;
        JButton btnEliminar = new JButton("Eliminar (F2)");
        btnEliminar.addActionListener(e -> eliminarProducto());
        panelEntrada.add(btnEliminar, gbc);

        gbc.gridx = 6;
        JButton btnBuscar = new JButton("Buscar (F3)");
        btnBuscar.addActionListener(e -> buscarProducto());
        panelEntrada.add(btnBuscar, gbc);

        panelCentro.add(panelEntrada, BorderLayout.NORTH);
        add(panelCentro, BorderLayout.CENTER);

        // Panel inferior - Totales y acciones
        JPanel panelInferior = new JPanel(new BorderLayout(10, 10));
        
        // Totales
        JPanel panelTotales = new JPanel(new GridLayout(4, 2, 5, 5));
        panelTotales.setBorder(BorderFactory.createTitledBorder("Totales"));
        
        panelTotales.add(new JLabel("Subtotal:"));
        lblSubtotal = new JLabel("$0.00");
        lblSubtotal.setFont(new Font("Arial", Font.BOLD, 14));
        panelTotales.add(lblSubtotal);

        panelTotales.add(new JLabel("Descuento:"));
        txtDescuento = new JTextField("0");
        panelTotales.add(txtDescuento);

        panelTotales.add(new JLabel("Descuento Aplicado:"));
        lblDescuento = new JLabel("$0.00");
        panelTotales.add(lblDescuento);

        panelTotales.add(new JLabel("TOTAL:"));
        lblTotal = new JLabel("$0.00");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 18));
        lblTotal.setForeground(Color.BLUE);
        panelTotales.add(lblTotal);

        panelInferior.add(panelTotales, BorderLayout.EAST);

        // Botones de acción
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton btnProcesar = new JButton("Procesar Venta (F5)");
        btnProcesar.setPreferredSize(new Dimension(150, 40));
        btnProcesar.addActionListener(e -> procesarVenta());
        panelBotones.add(btnProcesar);

        JButton btnCancelar = new JButton("Cancelar (ESC)");
        btnCancelar.setPreferredSize(new Dimension(150, 40));
        btnCancelar.addActionListener(e -> cancelarVenta());
        panelBotones.add(btnCancelar);

        JButton btnAplicarDesc = new JButton("Aplicar Desc.");
        btnAplicarDesc.addActionListener(e -> aplicarDescuento());
        panelBotones.add(btnAplicarDesc);

        panelInferior.add(panelBotones, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);

        // Atajos de teclado
        configurarAtajos();
        
        txtCodigo.requestFocus();
    }

    private void configurarAtajos() {
        KeyStroke f1 = KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0);
        KeyStroke f2 = KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0);
        KeyStroke f3 = KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0);
        KeyStroke f5 = KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0);
        KeyStroke esc = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(f1, "agregar");
        getActionMap().put("agregar", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { agregarProducto(); }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(f2, "eliminar");
        getActionMap().put("eliminar", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { eliminarProducto(); }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(f3, "buscar");
        getActionMap().put("buscar", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { buscarProducto(); }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(f5, "procesar");
        getActionMap().put("procesar", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { procesarVenta(); }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(esc, "cancelar");
        getActionMap().put("cancelar", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { cancelarVenta(); }
        });

        txtCodigo.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    agregarProducto();
                }
            }
        });
    }

    private void agregarProducto() {
        try {
            String codigo = txtCodigo.getText().trim();
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());

            if (codigo.isEmpty() || cantidad <= 0) {
                JOptionPane.showMessageDialog(this, "Datos inválidos", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Producto producto = inventarioController.buscarProducto(codigo);
            if (producto == null) {
                JOptionPane.showMessageDialog(this, "Producto no encontrado", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (producto.getStock() < cantidad) {
                JOptionPane.showMessageDialog(this, "Stock insuficiente. Disponible: " + producto.getStock(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            DetalleVenta detalle = new DetalleVenta(producto.getCodigo(), producto.getNombre(), 
                cantidad, producto.getPrecioVenta());
            ventaActual.agregarDetalle(detalle);

            actualizarTabla();
            limpiarCampos();
            txtCodigo.requestFocus();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Cantidad inválida", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarProducto() {
        int fila = tablaProductos.getSelectedRow();
        if (fila >= 0) {
            ventaActual.eliminarDetalle(fila);
            actualizarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un producto", "Aviso", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void buscarProducto() {
        String termino = JOptionPane.showInputDialog(this, "Ingrese nombre o código del producto:");
        if (termino != null && !termino.trim().isEmpty()) {
            java.util.List<Producto> productos = inventarioController.buscarProductosPorNombre(termino);
            
            if (productos.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No se encontraron productos", "Búsqueda", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                String[] opciones = productos.stream()
                    .map(p -> p.getCodigo() + " - " + p.getNombre() + " ($" + df.format(p.getPrecioVenta()) + 
                         ") Stock: " + p.getStock())
                    .toArray(String[]::new);
                
                String seleccion = (String) JOptionPane.showInputDialog(this, "Seleccione un producto:", 
                    "Resultados", JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
                
                if (seleccion != null) {
                    String codigo = seleccion.split(" - ")[0];
                    txtCodigo.setText(codigo);
                    txtCantidad.requestFocus();
                }
            }
        }
    }

    private void aplicarDescuento() {
        try {
            double descuento = Double.parseDouble(txtDescuento.getText().trim());
            if (descuento < 0 || descuento > ventaActual.getSubtotal()) {
                JOptionPane.showMessageDialog(this, "Descuento inválido", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            ventaActual.setDescuento(descuento);
            actualizarTotales();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Descuento inválido", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void procesarVenta() {
        if (ventaActual.getDetalles().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agregue productos a la venta", "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(this, 
            "¿Confirmar venta por $" + df.format(ventaActual.getTotal()) + "?", 
            "Confirmar", JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            if (ventasController.procesarVenta(ventaActual)) {
                String ticket = ventasController.generarTicket(ventaActual);
                
                JTextArea textArea = new JTextArea(ticket);
                textArea.setEditable(false);
                textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                JScrollPane scrollPane = new JScrollPane(textArea);
                scrollPane.setPreferredSize(new Dimension(450, 400));
                
                JOptionPane.showMessageDialog(this, scrollPane, "Ticket de Venta", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Reiniciar venta
                ventaActual = ventasController.crearVenta();
                limpiarTodo();
                ((JLabel)((JPanel)getComponent(0)).getComponent(0))
                    .setText("Ticket No: " + ventaActual.getNumeroTicket());
            } else {
                JOptionPane.showMessageDialog(this, "Error al procesar la venta", "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cancelarVenta() {
        if (!ventaActual.getDetalles().isEmpty()) {
            int confirmar = JOptionPane.showConfirmDialog(this, "¿Cancelar venta actual?", 
                "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirmar == JOptionPane.YES_OPTION) {
                ventaActual = ventasController.crearVenta();
                limpiarTodo();
                ((JLabel)((JPanel)getComponent(0)).getComponent(0))
                    .setText("Ticket No: " + ventaActual.getNumeroTicket());
            }
        }
    }

    private void actualizarTabla() {
        modeloTabla.setRowCount(0);
        for (DetalleVenta detalle : ventaActual.getDetalles()) {
            modeloTabla.addRow(new Object[]{
                detalle.getCodigoProducto(),
                detalle.getNombreProducto(),
                detalle.getCantidad(),
                "$" + df.format(detalle.getPrecioUnitario()),
                "$" + df.format(detalle.getSubtotal())
            });
        }
        actualizarTotales();
    }

    private void actualizarTotales() {
        lblSubtotal.setText("$" + df.format(ventaActual.getSubtotal()));
        lblDescuento.setText("$" + df.format(ventaActual.getDescuento()));
        lblTotal.setText("$" + df.format(ventaActual.getTotal()));
    }

    private void limpiarCampos() {
        txtCodigo.setText("");
        txtCantidad.setText("1");
    }

    private void limpiarTodo() {
        limpiarCampos();
        txtDescuento.setText("0");
        modeloTabla.setRowCount(0);
        actualizarTotales();
    }
}
