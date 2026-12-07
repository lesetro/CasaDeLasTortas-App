package com.trabajopractico.casatortas.ui.onboarding;

public class OnboardingItem {
    private final int imagenRes;   // imagen local (drawable) de la pantalla
    private final String titulo;
    private final String descripcion;

    public OnboardingItem(int imagenRes, String titulo, String descripcion) {
        this.imagenRes = imagenRes;
        this.titulo = titulo;
        this.descripcion = descripcion;
    }

    public int getImagenRes() { return imagenRes; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
}
