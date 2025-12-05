package pos;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class VentasController {
    private List<Venta> ventas;
    private InventarioController inventarioController;
    private int contadorTickets;
    private static final String ARCHIVO_VENTAS = "ventas.dat";
    private static final String ARCHIVO_CONTADOR = "contador.dat";

    public VentasController(InventarioController inventarioController) {
        this.inventarioController = inventarioController;
        this.ventas = new ArrayList<>();
        cargarVentas();
        cargarContador();
    }

    public Venta crearVenta() {
        String numeroTicket = generarNumeroTicket();
        return new Venta(numeroTicket);
    }

    public boolean procesarVenta(Venta venta) {
        // Validar stock antes de procesar
        for (DetalleVenta detalle : venta.getDetalles()) {
            Producto p = inventarioController.buscarProducto(detalle.getCodigoProducto());
            if (p == null || p.getStock() < detalle.getCantidad()) {
                return false;
            }
        }

        // Reducir stock
        for (DetalleVenta detalle : venta.getDetalles()) {
            inventarioController.reducirStock(detalle.getCodigoProducto(), detalle.getCantidad());
        }

        ventas.add(venta);
        guardarVentas();
        return true;
    }

    public boolean procesarDevolucion(String numeroTicket) {
        Venta venta = buscarVentaPorTicket(numeroTicket);
        if (venta == null || venta.getEstado().equals("DEVUELTA")) {
            return false;
        }

        // Restaurar stock
        for (DetalleVenta detalle : venta.getDetalles()) {
            inventarioController.agregarStock(detalle.getCodigoProducto(), detalle.getCantidad());
        }

        venta.setEstado("DEVUELTA");
        guardarVentas();
        return true;
    }

    public Venta buscarVentaPorTicket(String numeroTicket) {
        return ventas.stream()
            .filter(v -> v.getNumeroTicket().equals(numeroTicket))
            .findFirst()
            .orElse(null);
    }

    public List<Venta> obtenerVentasPorFecha(Date fecha) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String fechaBusqueda = sdf.format(fecha);
        
        return ventas.stream()
            .filter(v -> sdf.format(v.getFecha()).equals(fechaBusqueda))
            .collect(Collectors.toList());
    }

    public List<Venta> obtenerVentasPorRango(Date inicio, Date fin) {
        return ventas.stream()
            .filter(v -> !v.getFecha().before(inicio) && !v.getFecha().after(fin))
            .collect(Collectors.toList());
    }

    public void generarReporteExcel(List<Venta> ventasReporte, String nombreArchivo) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Reporte de Ventas");

        // Encabezados
        Row headerRow = sheet.createRow(0);
        String[] columnas = {"No. Ticket", "Fecha", "Hora", "Código Producto", 
                            "Producto", "Cantidad", "Precio Unit.", "Subtotal", "Total Venta"};
        
        for (int i = 0; i < columnas.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columnas[i]);
        }

        // Datos
        int rowNum = 1;
        SimpleDateFormat sdfFecha = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdfHora = new SimpleDateFormat("HH:mm:ss");

        for (Venta venta : ventasReporte) {
            for (DetalleVenta detalle : venta.getDetalles()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(venta.getNumeroTicket());
                row.createCell(1).setCellValue(sdfFecha.format(venta.getFecha()));
                row.createCell(2).setCellValue(sdfHora.format(venta.getFecha()));
                row.createCell(3).setCellValue(detalle.getCodigoProducto());
                row.createCell(4).setCellValue(detalle.getNombreProducto());
                row.createCell(5).setCellValue(detalle.getCantidad());
                row.createCell(6).setCellValue(detalle.getPrecioUnitario());
                row.createCell(7).setCellValue(detalle.getSubtotal());
                row.createCell(8).setCellValue(venta.getTotal());
            }
        }

        // Autoajustar columnas
        for (int i = 0; i < columnas.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Guardar archivo
        try (FileOutputStream fileOut = new FileOutputStream(nombreArchivo)) {
            workbook.write(fileOut);
        }
        workbook.close();
    }

    public String generarTicket(Venta venta) {
        StringBuilder ticket = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        
        ticket.append("========================================\n");
        ticket.append("        ABARROTES EL BUEN PRECIO\n");
        ticket.append("========================================\n");
        ticket.append("Ticket No: ").append(venta.getNumeroTicket()).append("\n");
        ticket.append("Fecha: ").append(sdf.format(venta.getFecha())).append("\n");
        ticket.append("========================================\n");
        ticket.append(String.format("%-10s %-15s %5s %8s\n", "CÓDIGO", "PRODUCTO", "CANT", "PRECIO"));
        ticket.append("----------------------------------------\n");

        for (DetalleVenta detalle : venta.getDetalles()) {
            ticket.append(String.format("%-10s %-15s %5d $%7.2f\n",
                detalle.getCodigoProducto(),
                detalle.getNombreProducto().substring(0, Math.min(15, detalle.getNombreProducto().length())),
                detalle.getCantidad(),
                detalle.getSubtotal()));
        }

        ticket.append("========================================\n");
        ticket.append(String.format("SUBTOTAL:                     $%8.2f\n", venta.getSubtotal()));
        ticket.append(String.format("DESCUENTO:                    $%8.2f\n", venta.getDescuento()));
        ticket.append(String.format("TOTAL A PAGAR:                $%8.2f\n", venta.getTotal()));
        ticket.append("========================================\n");
        ticket.append("      ¡GRACIAS POR SU COMPRA!\n");
        ticket.append("========================================\n");

        return ticket.toString();
    }

    private String generarNumeroTicket() {
        contadorTickets++;
        guardarContador();
        return String.format("T%06d", contadorTickets);
    }

    private void guardarVentas() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_VENTAS))) {
            oos.writeObject(ventas);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private void cargarVentas() {
        File file = new File(ARCHIVO_VENTAS);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                ventas = (List<Venta>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        }
    }

    private void guardarContador() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_CONTADOR))) {
            oos.writeInt(contadorTickets);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void cargarContador() {
        File file = new File(ARCHIVO_CONTADOR);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                contadorTickets = ois.readInt();
            } catch (IOException e) {
                contadorTickets = 0;
            }
        }
    }
}