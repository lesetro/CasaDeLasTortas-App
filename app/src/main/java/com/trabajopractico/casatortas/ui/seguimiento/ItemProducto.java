package com.trabajopractico.casatortas.ui.seguimiento;

// Un producto del pedido, ya resuelto por el ViewModel (el adapter solo lo muestra)
public class ItemProducto {
    public final int ventaId;
    public final int detalleVentaId;
    public final String nombre;
    public final String cantidad;            // "x2"
    public final String estado;              // "Listo para retirar"
    public final int colorTextoEstado;       // color ARGB del texto del estado
    public final int colorFondoEstado;       // color ARGB (suave) del fondo del estado
    public final String retiro;              // dirección, horario y teléfono del vendedor
    public final int visibilidadRetiro;
    public final int visibilidadEnReclamo;   // "● En reclamo"
    public final int visibilidadReclamar;    // botón "Reclamar este producto"
    public final int visibilidadSeparador;   // el primero no lleva línea arriba

    public ItemProducto(int ventaId, int detalleVentaId, String nombre, String cantidad,
                        String estado, int colorTextoEstado, int colorFondoEstado,
                        String retiro, int visibilidadRetiro, int visibilidadEnReclamo,
                        int visibilidadReclamar, int visibilidadSeparador) {
        this.ventaId = ventaId;
        this.detalleVentaId = detalleVentaId;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.estado = estado;
        this.colorTextoEstado = colorTextoEstado;
        this.colorFondoEstado = colorFondoEstado;
        this.retiro = retiro;
        this.visibilidadRetiro = visibilidadRetiro;
        this.visibilidadEnReclamo = visibilidadEnReclamo;
        this.visibilidadReclamar = visibilidadReclamar;
        this.visibilidadSeparador = visibilidadSeparador;
    }
}
