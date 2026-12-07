package com.trabajopractico.casatortas.modelo;

// Body para registrar el token FCM del dispositivo en el backend
public class DeviceTokenRequest {
    private String token;

    public DeviceTokenRequest(String token) {
        this.token = token;
    }

    public String getToken() { return token; }
}
