package com.trabajopractico.casatortas.modelo;

// Registro de comprador (POST /api/AuthApi/register). El rol queda "Comprador" por defecto en el backend.
// El backend exige Nombre y Apellido por separado ([Required] en RegisterViewModel):
// la app pide "Nombre y apellido" en un solo campo y lo parte por el primer espacio.
public class RegisterRequest {
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private String dni;
    private String password;

    public RegisterRequest(String nombreCompleto, String email, String telefono, String dni, String password) {
        String limpio = nombreCompleto == null ? "" : nombreCompleto.trim().replaceAll("\\s+", " ");
        int espacio = limpio.indexOf(' ');
        if (espacio > 0) {
            this.nombre = limpio.substring(0, espacio);
            this.apellido = limpio.substring(espacio + 1);
        } else {
            this.nombre = limpio;
            this.apellido = "";
        }
        this.email = email;
        this.telefono = telefono;
        this.dni = dni;
        this.password = password;
    }

    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public String getDni() { return dni; }
    public String getPassword() { return password; }
}
