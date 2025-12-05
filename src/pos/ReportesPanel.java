package pos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import com.toedter.calendar.JDateChooser;

public class ReportesPanel extends JPanel {
    private VentasController ventasController;
    private DefaultTableModel modeloTabla;
    private JTable tablaReportes;
    private JDateChooser dateChooserInicio, dateChooserFin;
    private JRadioButton rbFechaUnica, rbRangoFechas;
    private DecimalFormat df = new DecimalFormat("#,##0.00");
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

    public ReportesPanel(VentasController vc) {
        this.ventasController = vc;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        // Panel superior - Filtros
        JPanel panelFiltros = new JPanel(new GridBagLayout());
        panelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros de Búsqueda"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        ButtonGroup grupo = new ButtonGroup();
        rbFechaUnica = new JRadioButton("Fecha única", true);
        rbRangoFechas = new JRadioButton("Rango de fechas");
        grupo.add(rbFechaUnica);
        grupo.add(rbRangoFechas);

        gbc.gridx = 0; gbc.gridy = 0;
        panelFiltros.add(rbFechaUnica, gbc);
        gbc.gridy = 1;
        panelFiltros.add(rbRangoFechas, gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        panelFiltros.add(new JLabel("Fecha / Inicio:"), gbc);
        gbc.gridx = 2;
        dateChooserInicio = new JDateChooser(new Date());
        dateChooserInicio.setDateFormatString("dd/MM/yyyy");
        panelFiltros.add(dateChooserInicio, gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        panelFiltros.add(new JLabel("Fecha Fin:"), gbc);
        gbc.gridx = 2;
        dateChooserFin = new JDateChooser(new Date());
        dateChooserFin.setDateFormatString("dd/MM/yyyy");
        dateChooserFin.setEnabled(false);
        panelFiltros.add(dateChooserFin, gbc);

        rbRangoFechas.addActionListener(e -> dateChooserFin.setEnabled(true));
        rbFechaUnica.addActionListener(e -> dateChooserFin.setEnabled(false));

        JPanel panelBotones = new JPanel(new FlowLayout());
        JButton btnBuscar = new JButton("Generar Reporte");
        btnBuscar.addActionListener(e -> generarReporte());
        panelBotones.add(btnBuscar);

        JButton btnExportar = new JButton("Exportar a Excel");
        btnExportar.addActionListener(e -> exportarExcel());
        panelBotones.add(btnExportar);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3;
        panelFiltros.add(panelBotones, gbc);

        add(panelFiltros, BorderLayout.NORTH);

        // Tabla
        String[] columnas = {"No. Ticket", "Fecha", "Hora", "Subtotal", "Descuento", "Total", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaReportes = new JTable(modeloTabla);
        JScrollPane scrollTabla = new JScrollPane(tablaReportes);
        add(scrollTabla, BorderLayout.CENTER);

        // Panel inferior - Resumen
        JPanel panelResumen = new JPanel(new GridLayout(1, 3, 10, 5));
        panelResumen.setBorder(BorderFactory.createTitledBorder("Resumen"));
        
        JLabel lblTotalVentas = new JLabel("Total Ventas: 0", SwingConstants.CENTER);
        JLabel lblTotalMonto = new JLabel("Monto Total: $0.00", SwingConstants.CENTER);
        JLabel lblDescuentos = new JLabel("Descuentos: $0.00", SwingConstants.CENTER);

        lblTotalVentas.setFont(new Font("Arial", Font.BOLD, 14));
        lblTotalMonto.setFont(new Font("Arial", Font.BOLD, 14));
        lblDescuentos.setFont(new Font("Arial", Font.BOLD, 14));

        panelResumen.add(lblTotalVentas);
        panelResumen.add(lblTotalMonto);
        panelResumen.add(lblDescuentos);

        add(panelResumen, BorderLayout.SOUTH);

        tablaReportes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    mostrarDetalleVenta();
                }
            }
        });
    }

    private void generarReporte() {
        java.util.List<Venta> ventas;

        if (rbFechaUnica.isSelected()) {
            Date fecha = dateChooserInicio.getDate();
            if (fecha == null) {
                JOptionPane.showMessageDialog(this, "Seleccione una fecha", "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            ventas = ventasController.obtenerVentasPorFecha(fecha);
        } else {
            Date inicio = dateChooserInicio.getDate();
            Date fin = dateChooserFin.getDate();
            
            if (inicio == null || fin == null) {
                JOptionPane.showMessageDialog(this, "Seleccione las fechas", "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (inicio.after(fin)) {
                JOptionPane.showMessageDialog(this, "La fecha de inicio debe ser menor a la fecha fin", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            ventas = ventasController.obtenerVentasPorRango(inicio, fin);
        }

        mostrarVentas(ventas);
    }

    private void mostrarVentas(java.util.List<Venta> ventas) {
        modeloTabla.setRowCount(0);
        
        double totalMonto = 0;
        double totalDescuentos = 0;

        SimpleDateFormat sdfFecha = new SimpleDateFormat("dd/MM/yyyy");
        SimpleDateFormat sdfHora = new SimpleDateFormat("HH:mm:ss");

        for (Venta v : ventas) {
            modeloTabla.addRow(new Object[]{
                v.getNumeroTicket(),
                sdfFecha.format(v.getFecha()),
                sdfHora.format(v.getFecha()),
                "$" + df.format(v.getSubtotal()),
                "$" + df.format(v.getDescuento()),
                "$" + df.format(v.getTotal()),
                v.getEstado()
            });

            if (v.getEstado().equals("COMPLETADA")) {
                totalMonto += v.getTotal();
                totalDescuentos += v.getDescuento();
            }
        }

        // Actualizar resumen
        JPanel panelResumen = (JPanel) getComponent(2);
        ((JLabel) panelResumen.getComponent(0)).setText("Total Ventas: " + ventas.size());
        ((JLabel) panelResumen.getComponent(1)).setText("Monto Total: $" + df.format(totalMonto));
        ((JLabel) panelResumen.getComponent(2)).setText("Descuentos: $" + df.format(totalDescuentos));
    }

    private void mostrarDetalleVenta() {
        int fila = tablaReportes.getSelectedRow();
        if (fila < 0) return;

        String numeroTicket = (String) modeloTabla.getValueAt(fila, 0);
        Venta venta = ventasController.buscarVentaPorTicket(numeroTicket);

        if (venta != null) {
            String ticket = ventasController.generarTicket(venta);
            
            JTextArea textArea = new JTextArea(ticket);
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(450, 400));
            
            JOptionPane.showMessageDialog(this, scrollPane, "Detalle de Venta", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void exportarExcel() {
        if (modeloTabla.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos para exportar", "Aviso", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Reporte");
        fileChooser.setSelectedFile(new java.io.File("Reporte_Ventas_" + 
            new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".xlsx"));

        int resultado = fileChooser.showSaveDialog(this);
        if (resultado == JFileChooser.APPROVE_OPTION) {
            try {
                java.util.List<Venta> ventas = new ArrayList<>();
                for (int i = 0; i < modeloTabla.getRowCount(); i++) {
                    String numeroTicket = (String) modeloTabla.getValueAt(i, 0);
                    Venta venta = ventasController.buscarVentaPorTicket(numeroTicket);
                    if (venta != null) {
                        ventas.add(venta);
                    }
                }

                String archivo = fileChooser.getSelectedFile().getAbsolutePath();
                if (!archivo.endsWith(".xlsx")) {
                    archivo += ".xlsx";
                }

                ventasController.generarReporteExcel(ventas, archivo);
                JOptionPane.showMessageDialog(this, "Reporte exportado correctamente:\n" + archivo, 
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al exportar: " + ex.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}