package com.club.deportivo.model;

import androidx.annotation.Nullable;

/**
 * Estado del equipo.
 */
public enum EstadoEquipo {
    ACTIVO,
    INACTIVO;

    @Nullable
    public static EstadoEquipo desdeBd(@Nullable String valor) {
        if (valor == null) return ACTIVO;
        for (EstadoEquipo e : values()) {
            if (e.name().equalsIgnoreCase(valor)) return e;
        }
        return ACTIVO;
    }
}
