package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.club.deportivo.data.DbContract.EquipoT;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoEquipo;

import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla equipo.
 */
public class EquipoDao {

    private static final String SELECT_BASE =
            "SELECT e.*, (p.nombre || ' ' || p.apellidos) AS nombre_delegado " +
            "FROM equipo e LEFT JOIN persona p ON p.dni = e.dni_delegado ";

    private final DbHelper helper;

    public EquipoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public List<Equipo> listar() {
        String sql = SELECT_BASE + "ORDER BY e.nombre COLLATE NOCASE ASC";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, null));
    }

    public List<Equipo> listarActivos() {
        String sql = SELECT_BASE + "WHERE e.estado = 'ACTIVO' ORDER BY e.nombre COLLATE NOCASE ASC";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, null));
    }

    @Nullable
    public Equipo obtener(int id) {
        String sql = SELECT_BASE + "WHERE e.id_equipo = ?";
        List<Equipo> r = leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)}));
        return r.isEmpty() ? null : r.get(0);
    }

    @Nullable
    public Equipo obtenerPorDelegado(String dniDelegado) {
        String sql = SELECT_BASE + "WHERE e.dni_delegado = ?";
        List<Equipo> r = leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{dniDelegado}));
        return r.isEmpty() ? null : r.get(0);
    }

    public boolean existeNombre(String nombre, int excluirId) {
        String sql = "SELECT 1 FROM equipo WHERE nombre = ? COLLATE NOCASE AND id_equipo <> ? LIMIT 1";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{nombre, String.valueOf(excluirId)})) {
            return c.moveToFirst();
        }
    }

    public boolean existeDelegado(String dniDelegado, int excluirId) {
        String sql = "SELECT 1 FROM equipo WHERE dni_delegado = ? AND id_equipo <> ? LIMIT 1";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{dniDelegado, String.valueOf(excluirId)})) {
            return c.moveToFirst();
        }
    }

    public long insertar(Equipo eq) {
        try {
            return helper.getWritableDatabase().insertOrThrow(EquipoT.TABLA, null, aValores(eq));
        } catch (android.database.sqlite.SQLiteException e) {
            throw e;
        }
    }

    public void actualizar(Equipo eq) {
        try {
            helper.getWritableDatabase().update(EquipoT.TABLA, aValores(eq),
                    EquipoT.ID + " = ?", new String[]{String.valueOf(eq.idEquipo)});
        } catch (android.database.sqlite.SQLiteException e) {
            throw e;
        }
    }

    private ContentValues aValores(Equipo eq) {
        ContentValues v = new ContentValues();
        v.put(EquipoT.DNI_DELEGADO, eq.dniDelegado);
        v.put(EquipoT.NOMBRE, eq.nombre);
        v.put(EquipoT.LOGOTIPO_URL, eq.logotipoUrl);
        v.put(EquipoT.ESTADO, eq.estado != null ? eq.estado.name() : EstadoEquipo.ACTIVO.name());
        return v;
    }

    private List<Equipo> leerLista(Cursor c) {
        List<Equipo> lista = new ArrayList<>();
        try {
            int iId = c.getColumnIndexOrThrow(EquipoT.ID);
            int iDni = c.getColumnIndexOrThrow(EquipoT.DNI_DELEGADO);
            int iNom = c.getColumnIndexOrThrow(EquipoT.NOMBRE);
            int iLogo = c.getColumnIndexOrThrow(EquipoT.LOGOTIPO_URL);
            int iEst = c.getColumnIndexOrThrow(EquipoT.ESTADO);
            int iNomDel = c.getColumnIndexOrThrow("nombre_delegado");

            while (c.moveToNext()) {
                Equipo eq = new Equipo();
                eq.idEquipo = c.getInt(iId);
                eq.dniDelegado = c.getString(iDni);
                eq.nombre = c.getString(iNom);
                eq.logotipoUrl = c.getString(iLogo);
                eq.estado = EstadoEquipo.desdeBd(c.getString(iEst));
                eq.nombreDelegado = c.getString(iNomDel);
                lista.add(eq);
            }
        } finally {
            c.close();
        }
        return lista;
    }
}
