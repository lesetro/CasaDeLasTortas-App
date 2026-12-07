package com.trabajopractico.casatortas.modelo;

// Body de POST /api/AuthApi/google: ID token de Firebase obtenido al ingresar con Google
public class GoogleLoginRequest {
    private String idToken;

    public GoogleLoginRequest(String idToken) {
        this.idToken = idToken;
    }

    public String getIdToken() { return idToken; }
}
