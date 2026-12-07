package com.trabajopractico.casatortas.modelo;

import java.io.Serializable;

public class ItemCarrito implements Serializable {
    private int tortaId;
    private String nombre;
    private double precioUnitario;
    private int cantidad;
    private double subtotal;
    private double total;
    private String imagenPrincipal;

    // En el carrito de sesión del backend la torta se identifica por tortaId
    public int getId() { return tortaId; }
    public int getTortaId() { return tortaId; }
    public String getNombre() { return nombre; }
    public double getPrecioUnitario() { return precioUnitario; }
    public int getCantidad() { return cantidad; }
    public String getImagenPrincipal() { return imagenPrincipal; }

    public void setTortaId(int tortaId) { this.tortaId = tortaId; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public void setImagenPrincipal(String imagenPrincipal) { this.imagenPrincipal = imagenPrincipal; }

    // El backend ya calcula el subtotal (con descuentos); si no viene, lo calculamos.
    public double getSubtotal() {
        return subtotal > 0 ? subtotal : precioUnitario * cantidad;
    }

    public double getTotal() {
        return total > 0 ? total : getSubtotal();
    }
}
