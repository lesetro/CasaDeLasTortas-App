package com.trabajopractico.casatortas.modelo;

import java.io.Serializable;

// Pago tal como lo devuelve el detalle de venta (api/VentaApi/{id}).
// Los nombres de campo coinciden con las claves JSON para que Gson los mapee directo.
// Los datos del reembolso NO viven acá: están en la lista Reembolsos (ver ReembolsoVenta).
public class PagoVenta implements Serializable {
    private int id;
    private double monto;
    private String estado;
    private String metodoPago;
    private String fechaPago;

    public int getId() { return id; }
    public double getMonto() { return monto; }
    public String getEstado() { return estado; }
    public String getMetodoPago() { return metodoPago; }
    public String getFechaPago() { return fechaPago; }
}
