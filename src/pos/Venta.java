package pos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Venta implements Serializable {
    private static final long serialVersionUID = 1L;
    private String numeroTicket;
    private Date fecha;
    private List<DetalleVenta> detalles;
    private double subtotal;
    private double descuento;
    private double total;
    private String estado;

    public Venta(String numeroTicket) {
        this.numeroTicket = numeroTicket;
        this.fecha = new Date();
        this.detalles = new ArrayList<>();
        this.descuento = 0;
        this.estado = "COMPLETADA";
    }

    public void agregarDetalle(DetalleVenta detalle) {
        detalles.add(detalle);
        calcularTotales();
    }

    public void eliminarDetalle(int index) {
        if (index >= 0 && index < detalles.size()) {
            detalles.remove(index);
            calcularTotales();
        }
    }

    public void calcularTotales() {
        subtotal = detalles.stream().mapToDouble(DetalleVenta::getSubtotal).sum();
        total = subtotal - descuento;
    }

    // Getters y Setters
    public String getNumeroTicket() { return numeroTicket; }
    public Date getFecha() { return fecha; }
    public List<DetalleVenta> getDetalles() { return detalles; }
    public double getSubtotal() { return subtotal; }
    public double getDescuento() { return descuento; }
    public void setDescuento(double descuento) { 
        this.descuento = descuento;
        calcularTotales();
    }
    public double getTotal() { return total; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}