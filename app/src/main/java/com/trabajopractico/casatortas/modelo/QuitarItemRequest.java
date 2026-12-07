package com.trabajopractico.casatortas.modelo;

public class QuitarItemRequest {
    // El backend identifica el ítem del carrito por tortaId
    private int tortaId;

    public QuitarItemRequest(int tortaId) {
        this.tortaId = tortaId;
    }

    public int getTortaId() { return tortaId; }
}
