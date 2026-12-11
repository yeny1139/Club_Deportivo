package com.club.deportivo.util;

import android.content.Context;
import android.content.res.ColorStateList;

import androidx.core.content.ContextCompat;

import com.club.deportivo.R;
import com.club.deportivo.model.Rol;
import com.google.android.material.chip.Chip;

/**
 * Utilidad para aplicar esquemas de colores según el rol:
 *  - ADMIN: Azul
 *  - DELEGADO: Verde
 *  - JUGADOR: Naranja
 */
public final class RolColorUtils {

    private RolColorUtils() {}

    public static int getRolColor(Context context, String rol) {
        if (Rol.ADMIN.equals(rol)) {
            return ContextCompat.getColor(context, R.color.rol_admin_primary);
        } else if (Rol.DELEGADO.equals(rol)) {
            return ContextCompat.getColor(context, R.color.rol_delegado_primary);
        } else {
            return ContextCompat.getColor(context, R.color.rol_jugador_primary);
        }
    }

    public static int getRolContainerColor(Context context, String rol) {
        if (Rol.ADMIN.equals(rol)) {
            return ContextCompat.getColor(context, R.color.rol_admin_container);
        } else if (Rol.DELEGADO.equals(rol)) {
            return ContextCompat.getColor(context, R.color.rol_delegado_container);
        } else {
            return ContextCompat.getColor(context, R.color.rol_jugador_container);
        }
    }

    public static int getRolChipBg(Context context, String rol) {
        if (Rol.ADMIN.equals(rol)) {
            return ContextCompat.getColor(context, R.color.rol_admin_chip_bg);
        } else if (Rol.DELEGADO.equals(rol)) {
            return ContextCompat.getColor(context, R.color.rol_delegado_chip_bg);
        } else {
            return ContextCompat.getColor(context, R.color.rol_jugador_chip_bg);
        }
    }

    public static void estilarChipRol(Chip chip, String rol) {
        if (chip == null || rol == null) return;
        Context ctx = chip.getContext();
        int textColor = getRolColor(ctx, rol);
        int bgColor = getRolChipBg(ctx, rol);

        chip.setChipBackgroundColor(ColorStateList.valueOf(bgColor));
        chip.setTextColor(textColor);
        chip.setChipIconTint(ColorStateList.valueOf(textColor));
        chip.setChipStrokeColor(ColorStateList.valueOf(textColor));
        chip.setChipStrokeWidth(2f);
    }
}
