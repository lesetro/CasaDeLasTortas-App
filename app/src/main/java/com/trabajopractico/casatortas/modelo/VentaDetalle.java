package com.trabajopractico.casatortas.modelo;

import java.io.Serializable;
import java.util.List;

// Detalle completo de una venta (GET /api/VentaApi/{id} → MapVentaDetalle)
public class VentaDetalle implements Serializable {
    private int id;
    private String numeroOrden;
    private String fechaVenta;
    private String estado;
    private double subtotal;
    private double descuentoTotal;
    private double total;
    private double totalVigente;   // total − productos cancelados (lo que queda a cargo del comprador)
    private String direccionEntrega;
    private String ciudad;
    private String provincia;
    private String codigoPostal;
    private String notasCliente;
    private String fechaEntregaEstimada;
    private String fechaEntregaReal;
    private List<DetalleVenta> detalles;
    private List<PagoVenta> pagos;
    private List<ReembolsoVenta> reembolsos;

    public int getId() { return id; }
    public String getNumeroOrden() { return numeroOrden; }
    public String getFechaVenta() { return fechaVenta; }
    public String getEstado() { return estado; }
    public double getSubtotal() { return subtotal; }
    public double getDescuentoTotal() { return descuentoTotal; }
    public double getTotal() { return total; }
    public double getTotalVigente() { return totalVigente; }
    public String getDireccionEntrega() { return direccionEntrega; }
    public String getCiudad() { return ciudad; }
    public String getProvincia() { return provincia; }
    public String getCodigoPostal() { return codigoPostal; }
    public String getNotasCliente() { return notasCliente; }
    public String getFechaEntregaEstimada() { return fechaEntregaEstimada; }
    public String getFechaEntregaReal() { return fechaEntregaReal; }
    public List<DetalleVenta> getDetalles() { return detalles; }
    public List<PagoVenta> getPagos() { return pagos; }
    public List<ReembolsoVenta> getReembolsos() { return reembolsos; }
}
