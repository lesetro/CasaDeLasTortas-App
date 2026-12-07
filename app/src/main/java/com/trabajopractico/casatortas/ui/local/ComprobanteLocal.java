package com.trabajopractico.casatortas.ui.local;

public class ComprobanteLocal {
    public final int idVenta;
    public final String fecha;
    public final double monto;
    public final String estado;
    // Ruta del archivo de imagen guardado en el celular (la arma ComprobanteStorage)
    public final String rutaImagen;

    public ComprobanteLocal(int idVenta, String fecha, double monto, String estado, String rutaImagen) {
        this.idVenta = idVenta;
        this.fecha = fecha;
        this.monto = monto;
        this.estado = estado;
        this.rutaImagen = rutaImagen;
    }
}
