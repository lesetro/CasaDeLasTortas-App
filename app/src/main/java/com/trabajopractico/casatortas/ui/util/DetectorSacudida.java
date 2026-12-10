package com.trabajopractico.casatortas.ui.util;

import android.hardware.SensorManager;

/**
 * Decide si un movimiento del acelerómetro fue una "sacudida" del celular.
 * Lo usan los ViewModel (Catálogo y Login): la vista solo les pasa los valores del sensor.
 */
public class DetectorSacudida {

    // Aceleración (sin contar la gravedad) a partir de la cual se considera sacudida
    private static final float UMBRAL = 12.0f;
    // Tiempo mínimo entre dos sacudidas, para no dispararla varias veces seguidas
    private static final long ESPERA_MS = 2000;

    private long ultimaSacudida = 0;

    /** true si los valores x, y, z del acelerómetro son una sacudida nueva. */
    public boolean esSacudida(float x, float y, float z) {
        float aceleracion = (float) Math.sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH;
        long ahora = System.currentTimeMillis();
        boolean sacudida = aceleracion > UMBRAL && ahora - ultimaSacudida > ESPERA_MS;
        if (sacudida) ultimaSacudida = ahora;
        return sacudida;
    }
}
