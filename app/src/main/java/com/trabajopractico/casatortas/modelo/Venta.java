package com.trabajopractico.casatortas.modelo;

import java.io.Serializable;

public class Venta implements Serializable {
    private int id;
    private int compradorId;
    private String estado;
    private String fecha;
    private double subtotal;
    private double comision;
    private double total;
    private String notasEntrega;
    private Pago pago;

    public int getId() { return id; }
    public int getCompradorId() { return compradorId; }
    public String getEstado() { return estado; }
    public String getFecha() { return fecha; }
    public double getSubtotal() { return subtotal; }
    public double getComision() { return comision; }
    public double getTotal() { return total; }
    public String getNotasEntrega() { return notasEntrega; }
    public Pago getPago() { return pago; }

    public void setId(int id) { this.id = id; }
    public void setCompradorId(int compradorId) { this.compradorId = compradorId; }
    public void setEstado(String estado) { this.estado = estado; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    public void setComision(double comision) { this.comision = comision; }
    public void setTotal(double total) { this.total = total; }
    public void setNotasEntrega(String notasEntrega) { this.notasEntrega = notasEntrega; }
    public void setPago(Pago pago) { this.pago = pago; }
}
