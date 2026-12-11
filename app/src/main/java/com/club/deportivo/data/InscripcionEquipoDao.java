package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.club.deportivo.data.DbContract.InscripcionEquipoT;
import com.club.deportivo.model.InscripcionEquipo;

import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla inscripcion_equipo.
 */
public class InscripcionEquipoDao {

    private static final String SELECT_BASE =
            "SELECT ie.*, e.nombre AS nombre_equipo, e.logotipo_url AS logotipo_equipo, " +
            "c.denominacion AS denominacion_campeonato, u.email AS usuario_registro_email " +
            "FROM inscripcion_equipo ie " +
            "INNER JOIN equipo e ON e.id_equipo = ie.id_equipo " +
            "INNER JOIN campeonato c ON c.id_campeonato = ie.id_campeonato " +
            "INNER JOIN usuario u ON u.id = ie.registrado_por ";

    private final DbHelper helper;

    public InscripcionEquipoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public List<InscripcionEquipo> listarPorCampeonato(int idCampeonato) {
        String sql = SELECT_BASE + "WHERE ie.id_campeonato = ? ORDER BY e.nombre COLLATE NOCASE ASC";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato)}));
    }

    public List<InscripcionEquipo> listarPorEquipo(int idEquipo) {
        String sql = SELECT_BASE + "WHERE ie.id_equipo = ? ORDER BY ie.fecha_inscripcion DESC";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idEquipo)}));
    }

    public boolean existeInscripcion(int idCampeonato, int idEquipo) {
        String sql = "SELECT 1 FROM inscripcion_equipo WHERE id_campeonato = ? AND id_equipo = ? LIMIT 1";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql,
                new String[]{String.valueOf(idCampeonato), String.valueOf(idEquipo)})) {
            return c.moveToFirst();
        }
    }

    public long inscribir(InscripcionEquipo ie) {
        try {
            ContentValues v = new ContentValues();
            v.put(InscripcionEquipoT.ID_CAMPEONATO, ie.idCampeonato);
            v.put(InscripcionEquipoT.ID_EQUIPO, ie.idEquipo);
            if (ie.fechaInscripcion != null) {
                v.put(InscripcionEquipoT.FECHA_INSCRIPCION, ie.fechaInscripcion);
            }
            v.put(InscripcionEquipoT.REGISTRADO_POR, ie.registradoPor);
            return helper.getWritableDatabase().insertOrThrow(InscripcionEquipoT.TABLA, null, v);
        } catch (android.database.sqlite.SQLiteException e) {
            throw e;
        }
    }

    public void cancelarInscripcion(int idCampeonato, int idEquipo) {
        try {
            helper.getWritableDatabase().delete(InscripcionEquipoT.TABLA,
                    "id_campeonato = ? AND id_equipo = ?",
                    new String[]{String.valueOf(idCampeonato), String.valueOf(idEquipo)});
        } catch (android.database.sqlite.SQLiteException e) {
            throw e;
        }
    }

    private List<InscripcionEquipo> leerLista(Cursor c) {
        List<InscripcionEquipo> lista = new ArrayList<>();
        try {
            int iCamp = c.getColumnIndexOrThrow(InscripcionEquipoT.ID_CAMPEONATO);
            int iEq = c.getColumnIndexOrThrow(InscripcionEquipoT.ID_EQUIPO);
            int iFecha = c.getColumnIndexOrThrow(InscripcionEquipoT.FECHA_INSCRIPCION);
            int iReg = c.getColumnIndexOrThrow(InscripcionEquipoT.REGISTRADO_POR);
            int iNomEq = c.getColumnIndexOrThrow("nombre_equipo");
            int iLogoEq = c.getColumnIndexOrThrow("logotipo_equipo");
            int iDenCamp = c.getColumnIndexOrThrow("denominacion_campeonato");
            int iUsrEmail = c.getColumnIndexOrThrow("usuario_registro_email");

            while (c.moveToNext()) {
                InscripcionEquipo ie = new InscripcionEquipo();
                ie.idCampeonato = c.getInt(iCamp);
                ie.idEquipo = c.getInt(iEq);
                ie.fechaInscripcion = c.getString(iFecha);
                ie.registradoPor = c.getLong(iReg);
                ie.nombreEquipo = c.getString(iNomEq);
                ie.logotipoEquipo = c.getString(iLogoEq);
                ie.denominacionCampeonato = c.getString(iDenCamp);
                ie.usuarioRegistroEmail = c.getString(iUsrEmail);
                lista.add(ie);
            }
        } finally {
            c.close();
        }
        return lista;
    }
}
