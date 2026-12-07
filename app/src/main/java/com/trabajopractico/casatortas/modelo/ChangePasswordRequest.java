package com.trabajopractico.casatortas.modelo;

// Body de PUT /api/PersonaApi/{id}/cambiar-password (ChangePasswordDTO)
// El backend exige ConfirmNewPassword ([Required]); la app no tiene campo de
// confirmación, así que se manda igual a la nueva.
public class ChangePasswordRequest {
    private String currentPassword;
    private String newPassword;
    private String confirmNewPassword;

    public ChangePasswordRequest(String currentPassword, String newPassword) {
        this.currentPassword = currentPassword;
        this.newPassword = newPassword;
        this.confirmNewPassword = newPassword;
    }

    public String getCurrentPassword() { return currentPassword; }
    public String getNewPassword() { return newPassword; }
    public String getConfirmNewPassword() { return confirmNewPassword; }
}
