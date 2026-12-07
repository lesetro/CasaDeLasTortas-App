package com.trabajopractico.casatortas.modelo;

import java.io.Serializable;

// Item del historial de compras (GET /api/VentaApi/mis-compras → MapVentaResumen)
public class VentaResumen implements Serializable {
    private int id;
    private String numeroOrden;
    private String fechaVenta;
    private String estado;
    private double subtotal;
    private double descuentoTotal;
    private double total;
    private int totalItems;
    private String primerProducto;
    private String imagenPrincipal;

    public int getId() { return id; }
    public String getNumeroOrden() { return numeroOrden; }
    public String getFechaVenta() { return fechaVenta; }
    public String getEstado() { return estado; }
    public double getSubtotal() { return subtotal; }
    public double getDescuentoTotal() { return descuentoTotal; }
    public double getTotal() { return total; }
    public int getTotalItems() { return totalItems; }
    public String getPrimerProducto() { return primerProducto; }
    public String getImagenPrincipal() { return imagenPrincipal; }
}
