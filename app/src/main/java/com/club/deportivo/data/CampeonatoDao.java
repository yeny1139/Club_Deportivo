package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.club.deportivo.data.DbContract.CampeonatoT;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.EstadoCampeonato;

import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla campeonato.
 */
public class CampeonatoDao {

    private static final String SELECT_BASE =
            "SELECT c.* FROM campeonato c ";

    private final DbHelper helper;

    public CampeonatoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public List<Campeonato> listar() {
        String sql = SELECT_BASE + "ORDER BY c.anio DESC, c.denominacion ASC";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, null));
    }

    public List<Campeonato> listarPorEstado(EstadoCampeonato estado) {
        String sql = SELECT_BASE + "WHERE c.estado = ? ORDER BY c.anio DESC, c.denominacion ASC";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{estado.name()}));
    }

    @Nullable
    public Campeonato obtener(int id) {
        String sql = SELECT_BASE + "WHERE c.id_campeonato = ?";
        List<Campeonato> r = leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)}));
        return r.isEmpty() ? null : r.get(0);
    }

    public long insertar(Campeonato c) {
        try {
            return helper.getWritableDatabase().insertOrThrow(CampeonatoT.TABLA, null, aValores(c));
        } catch (android.database.sqlite.SQLiteException e) {
            throw e;
        }
    }

    public void actualizar(Campeonato c) {
        try {
            helper.getWritableDatabase().update(CampeonatoT.TABLA, aValores(c),
                    CampeonatoT.ID + " = ?", new String[]{String.valueOf(c.idCampeonato)});
        } catch (android.database.sqlite.SQLiteException e) {
            throw e;
        }
    }

    public void cambiarEstado(int idCampeonato, EstadoCampeonato estado) {
        try {
            ContentValues v = new ContentValues();
            v.put(CampeonatoT.ESTADO, estado.name());
            helper.getWritableDatabase().update(CampeonatoT.TABLA, v,
                    CampeonatoT.ID + " = ?", new String[]{String.valueOf(idCampeonato)});
        } catch (android.database.sqlite.SQLiteException e) {
            throw e;
        }
    }

    private ContentValues aValores(Campeonato c) {
        ContentValues v = new ContentValues();
        v.put(CampeonatoT.DENOMINACION, c.denominacion);
        v.put(CampeonatoT.TEMPORADA, c.temporada);
        v.put(CampeonatoT.ANIO, c.anio);
        v.put(CampeonatoT.FECHA_INICIO, c.fechaInicio);
        v.put(CampeonatoT.FECHA_FIN, c.fechaFin);
        v.put(CampeonatoT.PUNTOS_VICTORIA, c.puntosVictoria);
        v.put(CampeonatoT.PUNTOS_EMPATE, c.puntosEmpate);
        v.put(CampeonatoT.ESTADO, c.estado != null ? c.estado.name() : EstadoCampeonato.PROGRAMADO.name());
        return v;
    }

    private List<Campeonato> leerLista(Cursor c) {
        List<Campeonato> lista = new ArrayList<>();
        try {
            int iId = c.getColumnIndexOrThrow(CampeonatoT.ID);
            int iDenom = c.getColumnIndexOrThrow(CampeonatoT.DENOMINACION);
            int iTemp = c.getColumnIndexOrThrow(CampeonatoT.TEMPORADA);
            int iAnio = c.getColumnIndexOrThrow(CampeonatoT.ANIO);
            int iInicio = c.getColumnIndexOrThrow(CampeonatoT.FECHA_INICIO);
            int iFin = c.getColumnIndexOrThrow(CampeonatoT.FECHA_FIN);
            int iVic = c.getColumnIndexOrThrow(CampeonatoT.PUNTOS_VICTORIA);
            int iEmp = c.getColumnIndexOrThrow(CampeonatoT.PUNTOS_EMPATE);
            int iEstado = c.getColumnIndexOrThrow(CampeonatoT.ESTADO);

            while (c.moveToNext()) {
                Campeonato item = new Campeonato();
                item.idCampeonato = c.getInt(iId);
                item.denominacion = c.getString(iDenom);
                item.temporada = c.getString(iTemp);
                item.anio = c.getInt(iAnio);
                item.fechaInicio = c.getString(iInicio);
                item.fechaFin = c.getString(iFin);
                item.puntosVictoria = c.getInt(iVic);
                item.puntosEmpate = c.getInt(iEmp);
                item.estado = EstadoCampeonato.desdeBd(c.getString(iEstado));
                lista.add(item);
            }
        } finally {
            c.close();
        }
        return lista;
    }
}
