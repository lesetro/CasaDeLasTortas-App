package com.trabajopractico.casatortas.ui.seguimiento;

// Un reembolso del pedido, ya resuelto por el ViewModel (el adapter solo lo muestra)
public class ItemReembolso {
    public final String titulo;               // "Reembolso realizado" / "Reembolso en proceso"
    public final String monto;                // "Producto — $ 30.000"
    public final String numeroTransaccion;
    public final int visibilidadNumero;
    public final String fecha;
    public final int visibilidadFecha;
    public final String urlComprobante;       // URL completa del comprobante de la devolución
    public final int visibilidadComprobante;
    public final int visibilidadNota;         // "El administrador te transferirá…"

    public ItemReembolso(String titulo, String monto, String numeroTransaccion, int visibilidadNumero,
                         String fecha, int visibilidadFecha, String urlComprobante,
                         int visibilidadComprobante, int visibilidadNota) {
        this.titulo = titulo;
        this.monto = monto;
        this.numeroTransaccion = numeroTransaccion;
        this.visibilidadNumero = visibilidadNumero;
        this.fecha = fecha;
        this.visibilidadFecha = visibilidadFecha;
        this.urlComprobante = urlComprobante;
        this.visibilidadComprobante = visibilidadComprobante;
        this.visibilidadNota = visibilidadNota;
    }
}
