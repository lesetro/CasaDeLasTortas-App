package com.trabajopractico.casatortas.modelo;

public class CrearVentaRequest {
    // El backend espera { direccionEntrega, notas }
    private String notas;
    private String direccionEntrega;

    public CrearVentaRequest(String notas, String direccionEntrega) {
        this.notas = notas;
        this.direccionEntrega = direccionEntrega;
    }

    public String getNotas() { return notas; }
    public String getDireccionEntrega() { return direccionEntrega; }
}
