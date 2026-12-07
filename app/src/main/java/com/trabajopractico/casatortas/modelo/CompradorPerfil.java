package com.trabajopractico.casatortas.modelo;

import java.io.Serializable;

// Sirve para leer GET /api/CompradorApi/{id} y para enviar el PUT (CompradorUpdateDTO).
// Traemos todos los campos para no pisar con null los que no editamos en la app.
public class CompradorPerfil implements Serializable {
    private String direccion;
    private String telefono;
    private String ciudad;
    private String provincia;
    private String codigoPostal;
    private String fechaNacimiento;
    private String preferencias;
    private boolean activo = true;

    public String getDireccion() { return direccion; }
    public String getTelefono() { return telefono; }
    public String getCiudad() { return ciudad; }

    public void setDireccion(String direccion) { this.direccion = direccion; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
}
