package com.trabajopractico.casatortas.modelo;

import java.io.Serializable;

public class User implements Serializable {
    private int id;
    private String nombre;
    private String email;
    private String rol;
    private String telefono;
    private String dni;
    private String avatar;
    private RolData rolData;

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getRol() { return rol; }
    public String getTelefono() { return telefono; }
    public String getDni() { return dni; }
    public String getAvatar() { return avatar; }
    public RolData getRolData() { return rolData; }

    public void setId(int id) { this.id = id; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setEmail(String email) { this.email = email; }
    public void setRol(String rol) { this.rol = rol; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public void setDni(String dni) { this.dni = dni; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    // Datos específicos del rol (para Comprador trae el compradorId que piden
    // los endpoints de estadísticas y edición de perfil).
    public static class RolData implements Serializable {
        private String tipo;
        private int compradorId;
        private String direccion;
        private String ciudad;
        private int totalCompras;

        public String getTipo() { return tipo; }
        public int getCompradorId() { return compradorId; }
        public String getDireccion() { return direccion; }
        public String getCiudad() { return ciudad; }
        public int getTotalCompras() { return totalCompras; }
    }
}
