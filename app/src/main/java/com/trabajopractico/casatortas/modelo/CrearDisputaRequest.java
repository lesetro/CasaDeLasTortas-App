package com.trabajopractico.casatortas.modelo;

// Crear reclamo/disputa (POST /api/DisputaApi).
// El backend espera { ventaId, tipoStr, descripcion } y, opcionalmente, detalleVentaId
// para reclamar UN producto puntual (si va null, el reclamo es de toda la venta).
public class CrearDisputaRequest {
    private int ventaId;
    // Integer (no int) para que Gson lo omita cuando es null → reclamo a nivel venta
    private Integer detalleVentaId;
    private String tipoStr;
    private String descripcion;

    public CrearDisputaRequest(int ventaId, String tipoStr, String descripcion) {
        this(ventaId, null, tipoStr, descripcion);
    }

    public CrearDisputaRequest(int ventaId, Integer detalleVentaId, String tipoStr, String descripcion) {
        this.ventaId = ventaId;
        this.detalleVentaId = detalleVentaId;
        this.tipoStr = tipoStr;
        this.descripcion = descripcion;
    }

    public int getVentaId() { return ventaId; }
    public Integer getDetalleVentaId() { return detalleVentaId; }
    public String getTipoStr() { return tipoStr; }
    public String getDescripcion() { return descripcion; }
}
