package com.trabajopractico.casatortas.modelo;

import java.io.Serializable;

public class Pago implements Serializable {
    private int id;
    private int ventaId;
    private String estado;
    private double monto;
    private String fecha;
    private String comprobanteUrl;
    private String cbuDestino;
    private String aliasCbu;
    private String titular;

    public int getId() { return id; }
    public int getVentaId() { return ventaId; }
    public String getEstado() { return estado; }
    public double getMonto() { return monto; }
    public String getFecha() { return fecha; }
    public String getComprobanteUrl() { return comprobanteUrl; }
    public String getCbuDestino() { return cbuDestino; }
    public String getAliasCbu() { return aliasCbu; }
    public String getTitular() { return titular; }

    public void setId(int id) { this.id = id; }
    public void setVentaId(int ventaId) { this.ventaId = ventaId; }
    public void setEstado(String estado) { this.estado = estado; }
    public void setMonto(double monto) { this.monto = monto; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public void setComprobanteUrl(String comprobanteUrl) { this.comprobanteUrl = comprobanteUrl; }
    public void setCbuDestino(String cbuDestino) { this.cbuDestino = cbuDestino; }
    public void setAliasCbu(String aliasCbu) { this.aliasCbu = aliasCbu; }
    public void setTitular(String titular) { this.titular = titular; }
}
