package com.trabajopractico.casatortas.modelo;

// Recuperar contraseña (POST /api/AuthApi/recuperar-password): solo el email.
// El servidor hace que Firebase mande al correo un enlace de un solo uso para elegir
// la nueva contraseña (ya no se puede cambiar sin acceso al correo).
public class ResetPasswordRequest {
    private String email;

    public ResetPasswordRequest(String email) {
        this.email = email;
    }

    public String getEmail() { return email; }
}
