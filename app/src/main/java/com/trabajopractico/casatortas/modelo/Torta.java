package com.trabajopractico.casatortas.modelo;

import java.io.Serializable;
import java.util.List;

public class Torta implements Serializable {
    private int id;
    private String nombre;
    private String descripcion;
    private String ingredientes;     // "rellenos" / detalle de ingredientes
    private double precio;
    private int stock;
    private String categoria;
    private String tamanio;
    private Integer tiempoPreparacion; // días (puede venir null)
    private boolean personalizable;
    private int vecesVendida;
    private double calificacion;
    private boolean disponible;
    private int vendedorId;
    private String nombreVendedor;
    private String especialidadVendedor;
    private String direccionVendedor;
    private String imagenPrincipal;
    private List<ImagenTorta> imagenes;

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public String getIngredientes() { return ingredientes; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }
    public String getCategoria() { return categoria; }
    public String getTamanio() { return tamanio; }
    public Integer getTiempoPreparacion() { return tiempoPreparacion; }
    public boolean isPersonalizable() { return personalizable; }
    public int getVecesVendida() { return vecesVendida; }
    public double getCalificacion() { return calificacion; }
    public boolean isDisponible() { return disponible; }
    public int getVendedorId() { return vendedorId; }
    public String getNombreVendedor() { return nombreVendedor; }
    public String getEspecialidadVendedor() { return especialidadVendedor; }
    public String getDireccionVendedor() { return direccionVendedor; }
    public String getImagenPrincipal() { return imagenPrincipal; }
    public List<ImagenTorta> getImagenes() { return imagenes; }

    public void setId(int id) { this.id = id; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setIngredientes(String ingredientes) { this.ingredientes = ingredientes; }
    public void setPrecio(double precio) { this.precio = precio; }
    public void setStock(int stock) { this.stock = stock; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public void setTamanio(String tamanio) { this.tamanio = tamanio; }
    public void setTiempoPreparacion(Integer tiempoPreparacion) { this.tiempoPreparacion = tiempoPreparacion; }
    public void setPersonalizable(boolean personalizable) { this.personalizable = personalizable; }
    public void setVecesVendida(int vecesVendida) { this.vecesVendida = vecesVendida; }
    public void setCalificacion(double calificacion) { this.calificacion = calificacion; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    public void setVendedorId(int vendedorId) { this.vendedorId = vendedorId; }
    public void setNombreVendedor(String nombreVendedor) { this.nombreVendedor = nombreVendedor; }
    public void setEspecialidadVendedor(String especialidadVendedor) { this.especialidadVendedor = especialidadVendedor; }
    public void setDireccionVendedor(String direccionVendedor) { this.direccionVendedor = direccionVendedor; }
    public void setImagenPrincipal(String imagenPrincipal) { this.imagenPrincipal = imagenPrincipal; }
    public void setImagenes(List<ImagenTorta> imagenes) { this.imagenes = imagenes; }
}
