package com.trabajopractico.casatortas.modelo;

public class ActualizarItemRequest {
    // El backend identifica el ítem por tortaId y ASIGNA la cantidad (no la suma).
    // Si se manda cantidad 0, el backend quita el ítem del carrito.
    private int tortaId;
    private int cantidad;

    public ActualizarItemRequest(int tortaId, int cantidad) {
        this.tortaId = tortaId;
        this.cantidad = cantidad;
    }

    public int getTortaId() { return tortaId; }
    public int getCantidad() { return cantidad; }
}
