package com.trabajopractico.casatortas.modelo;

import java.io.Serializable;

// Reembolso tal como lo devuelve el detalle de venta (api/VentaApi/{id} → reembolsos[]).
// Es la prueba de la devolución: monto, estado (Pendiente/Procesado), producto y comprobante.
public class ReembolsoVenta implements Serializable {
    private int id;
    private double monto;
    private String estado;
    private String producto;
    private String fechaSolicitud;
    private String fechaProcesado;
    private String comprobanteUrl;
    private String numeroTransaccion;
    private String motivo;

    public int getId() { return id; }
    public double getMonto() { return monto; }
    public String getEstado() { return estado; }
    public String getProducto() { return producto; }
    public String getFechaSolicitud() { return fechaSolicitud; }
    public String getFechaProcesado() { return fechaProcesado; }
    public String getComprobanteUrl() { return comprobanteUrl; }
    public String getNumeroTransaccion() { return numeroTransaccion; }
    public String getMotivo() { return motivo; }
}
