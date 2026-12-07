package com.trabajopractico.casatortas.ui.seguimiento;

// Un paso de la línea de tiempo, ya resuelto por el ViewModel (el adapter solo lo muestra)
public class ItemPaso {
    public final String titulo;
    public final String detalle;          // descripción corta del paso
    public final int visibilidadDetalle;  // View.VISIBLE / View.GONE
    public final int fondoCirculoRes;     // drawable: hecho / actual / pendiente
    public final String textoCirculo;     // "✓" si está hecho
    public final int colorTitulo;         // color ARGB del título
    public final int estiloTitulo;        // Typeface.BOLD para el paso actual, NORMAL el resto
    public final int colorLinea;          // color ARGB de la línea hacia el paso siguiente
    public final int visibilidadLinea;    // el último paso no tiene línea

    public ItemPaso(String titulo, String detalle, int visibilidadDetalle, int fondoCirculoRes,
                    String textoCirculo, int colorTitulo, int estiloTitulo,
                    int colorLinea, int visibilidadLinea) {
        this.titulo = titulo;
        this.detalle = detalle;
        this.visibilidadDetalle = visibilidadDetalle;
        this.fondoCirculoRes = fondoCirculoRes;
        this.textoCirculo = textoCirculo;
        this.colorTitulo = colorTitulo;
        this.estiloTitulo = estiloTitulo;
        this.colorLinea = colorLinea;
        this.visibilidadLinea = visibilidadLinea;
    }
}
