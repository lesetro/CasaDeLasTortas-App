package com.trabajopractico.casatortas.modelo;

import java.io.Serializable;

// Datos de pago de la plataforma (GET /api/PagoApi/datos-plataforma).
// Cada atributo se llama igual que su clave en el JSON.
public class DatosPlataforma implements Serializable {

    private String nombrePlataforma;

    private String aliasCBU;

    private String cbu;

    private String banco;

    private String titularCuenta;

    private String instruccionesPago;

    public String getNombrePlataforma() { return nombrePlataforma; }
    public String getAliasCBU() { return aliasCBU; }
    public String getCbu() { return cbu; }
    public String getBanco() { return banco; }
    public String getTitularCuenta() { return titularCuenta; }
    public String getInstruccionesPago() { return instruccionesPago; }
}
