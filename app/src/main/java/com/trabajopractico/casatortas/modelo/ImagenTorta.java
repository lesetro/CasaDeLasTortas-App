package com.trabajopractico.casatortas.modelo;

import java.io.Serializable;

public class ImagenTorta implements Serializable {
    private int id;
    private int tortaId;
    private String urlImagen;
    private boolean esPrincipal;

    public int getId() { return id; }
    public int getTortaId() { return tortaId; }
    public String getUrlImagen() { return urlImagen; }
    public boolean isEsPrincipal() { return esPrincipal; }

    public void setId(int id) { this.id = id; }
    public void setTortaId(int tortaId) { this.tortaId = tortaId; }
    public void setUrlImagen(String urlImagen) { this.urlImagen = urlImagen; }
    public void setEsPrincipal(boolean esPrincipal) { this.esPrincipal = esPrincipal; }
}
