package pos;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;

public class DevolucionesPanel extends JPanel {
    private VentasController ventasController;
    private JTextField txtTicket;
    private JTextArea txtDetalleVenta;

    public DevolucionesPanel(VentasController vc) {
        this.ventasController = vc;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        // Panel superior - Búsqueda
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelBusqueda.setBorder(BorderFactory.createTitledBorder("Buscar Venta"));

        panelBusqueda.add(new JLabel("No. Ticket:"));
        txtTicket = new JTextField(15);
        panelBusqueda.add(txtTicket);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> buscarVenta());
        panelBusqueda.add(btnBuscar);

        JButton btnReimprimir = new JButton("Reimprimir Ticket");
        btnReimprimir.addActionListener(e -> reimprimirTicket());
        panelBusqueda.add(btnReimprimir);

        add(panelBusqueda, BorderLayout.NORTH);

        // Panel central - Detalle
        JPanel panelDetalle = new JPanel(new BorderLayout());
        panelDetalle.setBorder(BorderFactory.createTitledBorder("Detalle de la Venta"));

        txtDetalleVenta = new JTextArea();
        txtDetalleVenta.setEditable(false);
        txtDetalleVenta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollDetalle = new JScrollPane(txtDetalleVenta);
        panelDetalle.add(scrollDetalle, BorderLayout.CENTER);

        add(panelDetalle, BorderLayout.CENTER);

        // Panel inferior - Acciones
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton btnDevolucion = new JButton("Procesar Devolución");
        btnDevolucion.setPreferredSize(new Dimension(180, 40));
        btnDevolucion.addActionListener(e -> procesarDevolucion());
        panelAcciones.add(btnDevolucion);

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setPreferredSize(new Dimension(180, 40));
        btnLimpiar.addActionListener(e -> limpiar());
        panelAcciones.add(btnLimpiar);

        add(panelAcciones, BorderLayout.SOUTH);

        txtTicket.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    buscarVenta();
                }
            }
        });
    }

    private void buscarVenta() {
        String numeroTicket = txtTicket.getText().trim();
        if (numeroTicket.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un número de ticket", "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        Venta venta = ventasController.buscarVentaPorTicket(numeroTicket);
        if (venta == null) {
            JOptionPane.showMessageDialog(this, "Venta no encontrada", "Error", 
                JOptionPane.ERROR_MESSAGE);
            txtDetalleVenta.setText("");
            return;
        }

        String ticket = ventasController.generarTicket(venta);
        txtDetalleVenta.setText(ticket);
    }

    private void reimprimirTicket() {
        String numeroTicket = txtTicket.getText().trim();
        if (numeroTicket.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un número de ticket", "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        Venta venta = ventasController.buscarVentaPorTicket(numeroTicket);
        if (venta == null) {
            JOptionPane.showMessageDialog(this, "Venta no encontrada", "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        String ticket = ventasController.generarTicket(venta);
        
        JTextArea textArea = new JTextArea(ticket);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(450, 400));
        
        JOptionPane.showMessageDialog(this, scrollPane, "Reimpresión de Ticket", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void procesarDevolucion() {
        String numeroTicket = txtTicket.getText().trim();
        if (numeroTicket.isEmpty() || txtDetalleVenta.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primero busque una venta", "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        Venta venta = ventasController.buscarVentaPorTicket(numeroTicket);
        if (venta == null) {
            JOptionPane.showMessageDialog(this, "Venta no encontrada", "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (venta.getEstado().equals("DEVUELTA")) {
            JOptionPane.showMessageDialog(this, "Esta venta ya fue devuelta", "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(this, 
            "¿Confirmar devolución del ticket " + numeroTicket + "?\n" +
            "Se restaurará el inventario de todos los productos.", 
            "Confirmar Devolución", JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            if (ventasController.procesarDevolucion(numeroTicket)) {
                JOptionPane.showMessageDialog(this, "Devolución procesada correctamente.\n" +
                    "Se ha restaurado el inventario.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                buscarVenta(); // Actualizar vista
            } else {
                JOptionPane.showMessageDialog(this, "Error al procesar la devolución", "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiar() {
        txtTicket.setText("");
        txtDetalleVenta.setText("");
        txtTicket.requestFocus();
    }
}