package com.trabajopractico.casatortas.modelo;

import java.io.Serializable;

// Item dentro del detalle de una venta (MapVentaDetalle.detalles)
public class DetalleVenta implements Serializable {
    private int id;
    private int tortaId;
    private String nombreTorta;
    private String imagenTorta;
    private String nombreVendedor;
    private int cantidad;
    private double precioUnitario;
    private double subtotal;
    private String estado;
    // Info de retiro POR PRODUCTO (cada vendedor tiene su punto de retiro)
    private String direccionRetiro;
    private String horarioRetiro;
    private String telefonoVendedor;
    // Reclamo POR PRODUCTO: entregado y sin un reclamo ya abierto
    private boolean puedeReclamar;
    private boolean enDisputa;
    private String notasPersonalizacion;

    public int getId() { return id; }
    public int getTortaId() { return tortaId; }
    public String getNombreTorta() { return nombreTorta; }
    public String getImagenTorta() { return imagenTorta; }
    public String getNombreVendedor() { return nombreVendedor; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public double getSubtotal() { return subtotal; }
    public String getEstado() { return estado; }
    public String getDireccionRetiro() { return direccionRetiro; }
    public String getHorarioRetiro() { return horarioRetiro; }
    public String getTelefonoVendedor() { return telefonoVendedor; }
    public boolean isPuedeReclamar() { return puedeReclamar; }
    public boolean isEnDisputa() { return enDisputa; }
    public String getNotasPersonalizacion() { return notasPersonalizacion; }
}
