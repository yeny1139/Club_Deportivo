package com.club.deportivo.model;

import androidx.annotation.Nullable;

/**
 * Estado del campeonato.
 */
public enum EstadoCampeonato {
    PROGRAMADO,
    EN_CURSO,
    FINALIZADO,
    CANCELADO;

    @Nullable
    public static EstadoCampeonato desdeBd(@Nullable String valor) {
        if (valor == null) return PROGRAMADO;
        for (EstadoCampeonato e : values()) {
            if (e.name().equalsIgnoreCase(valor)) return e;
        }
        return PROGRAMADO;
    }
}
