package com.trabajopractico.casatortas.modelo;

public class AgregarItemRequest {
    private int tortaId;
    private int cantidad;

    public AgregarItemRequest(int tortaId, int cantidad) {
        this.tortaId = tortaId;
        this.cantidad = cantidad;
    }

    public int getTortaId() { return tortaId; }
    public int getCantidad() { return cantidad; }
}
