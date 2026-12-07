package com.trabajopractico.casatortas.ui.util;

import com.trabajopractico.casatortas.R;

// Convierte el estado del backend (ej "EnPreparacion") a texto lindo + color, y a un "progreso" 0..1
public class EstadoVentaUtil {

    public static String mostrar(String estado) {
        if (estado == null) return "";
        switch (estado) {
            case "Pendiente": return "Pendiente de pago";
            case "PagoEnRevision": return "Pago en revisión";
            case "Pagada": return "Pagada";
            case "EnPreparacion": return "En preparación";
            case "ListaParaRetiro": return "Lista para retiro";
            case "Enviada": return "En camino";
            case "Entregada": return "Entregada";
            case "Cancelada": return "Cancelada";
            case "CanceladaParcial": return "Cancelada parcialmente";
            case "CompletadaParcial": return "Completada parcialmente";
            case "EnDisputa": return "En disputa";
            case "Reembolsada": return "Reembolsada";
            default: return estado;
        }
    }

    public static int colorRes(String estado) {
        if (estado == null) return R.color.gris_texto;
        switch (estado) {
            case "Pendiente":
            case "PagoEnRevision":
                return R.color.amarillo_pendiente;
            case "ListaParaRetiro":
            case "Entregada":
            case "CompletadaParcial":
                return R.color.verde_disponible;
            case "CanceladaParcial":
                return R.color.amarillo_pendiente;
            case "Cancelada":
            case "EnDisputa":
                return R.color.rojo_error;
            case "Reembolsada":
                return R.color.gris_texto;
            default:
                return R.color.primario;
        }
    }

    // Estado POR PRODUCTO (enum EstadoDetalleVenta del backend) → texto lindo
    public static String mostrarDetalle(String estado) {
        if (estado == null) return "";
        switch (estado) {
            case "Pendiente": return "Pendiente";
            case "Confirmado": return "Confirmado";
            case "EnPreparacion": return "En preparación";
            case "Listo": return "Listo para retirar";
            case "Entregado": return "Entregado";
            case "Cancelado": return "Cancelado";
            default: return estado;
        }
    }

    // Color del estado POR PRODUCTO
    public static int colorDetalleRes(String estado) {
        if (estado == null) return R.color.gris_texto;
        switch (estado) {
            case "Pendiente":
                return R.color.amarillo_pendiente;
            case "Listo":
            case "Entregado":
                return R.color.verde_disponible;
            case "Cancelado":
                return R.color.rojo_error;
            default:
                return R.color.primario;
        }
    }

    // Progreso para el mapa de seguimiento (0=pasteleria, 1=tu casa)
    public static float progreso(String estado) {
        if (estado == null) return 0f;
        switch (estado) {
            case "Pendiente":
            case "PagoEnRevision":
            case "Pagada":
                return 0f;
            case "EnPreparacion":
                return 0.25f;
            case "ListaParaRetiro":
            case "Enviada":
                return 0.5f;
            case "Entregada":
            case "CompletadaParcial":
                return 1f;
            default:
                return 0f;
        }
    }
}
