package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.Nullable;

import com.club.deportivo.data.DbContract.PersonaT;
import com.club.deportivo.data.DbContract.UsuarioT;
import com.club.deportivo.model.FiltroPersonas;
import com.club.deportivo.model.Persona;
import com.club.deportivo.model.Posicion;
import com.club.deportivo.model.ResumenInicio;

import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla persona con SQL directo (SQLiteOpenHelper).
 * Todos los métodos son bloqueantes: llamarlos desde un hilo de fondo (AppExecutors).
 */
public class PersonaDao {

    /** Columnas de persona + indicador de acceso (LEFT JOIN con usuario y equipo). */
    private static final String SELECT_BASE =
            "SELECT p.*, (u.id IS NOT NULL) AS tiene_acceso, e.nombre AS nombre_equipo " +
            "FROM persona p " +
            "LEFT JOIN usuario u ON u.persona_id = p.id " +
            "LEFT JOIN equipo e ON e.id_equipo = p.id_equipo ";

    private static final String ORDEN = " ORDER BY p.apellidos COLLATE NOCASE, p.nombre COLLATE NOCASE";

    private final DbHelper helper;

    public PersonaDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    // ------------------------------------------------------------------ consultas

    public List<Persona> listar(FiltroPersonas f) {
        StringBuilder where = new StringBuilder("WHERE 1 = 1");
        List<String> args = new ArrayList<>();

        if (f.texto != null && !f.texto.trim().isEmpty()) {
            String q = "%" + f.texto.trim() + "%";
            where.append(" AND (p.nombre LIKE ? OR p.apellidos LIKE ? OR p.dni LIKE ? OR (p.nombre || ' ' || p.apellidos) LIKE ?)");
            args.add(q);
            args.add(q);
            args.add(q);
            args.add(q);
        }

        if (f.tipo == FiltroPersonas.TIPO_JUGADORES) {
            where.append(" AND p.es_jugador = 1");
        } else if (f.tipo == FiltroPersonas.TIPO_DELEGADOS) {
            where.append(" AND p.es_delegado = 1");
        }

        if (f.activos != f.inactivos) {
            where.append(" AND p.activo = ").append(f.activos ? 1 : 0);
        }

        if (f.posicion != null) {
            where.append(" AND p.posicion = ?");
            args.add(f.posicion.name());
        }

        String sql = SELECT_BASE + where + ORDEN;
        return leerLista(helper.getReadableDatabase().rawQuery(sql, args.toArray(new String[0])));
    }

    @Nullable
    public Persona obtener(long id) {
        String sql = SELECT_BASE + "WHERE p.id = ?";
        List<Persona> r = leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)}));
        return r.isEmpty() ? null : r.get(0);
    }

    /**
     * Personas activas que aún no tienen usuario (para vincular en el formulario de usuario).
     * @param incluirId id de una persona que debe aparecer aunque ya tenga usuario (modo edición), o 0.
     */
    public List<Persona> listarSinUsuario(String texto, long incluirId) {
        StringBuilder where = new StringBuilder("WHERE p.activo = 1 AND (u.id IS NULL OR p.id = ?)");
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(incluirId));

        if (texto != null && !texto.trim().isEmpty()) {
            String q = "%" + texto.trim() + "%";
            where.append(" AND (p.dni LIKE ? OR (p.nombre || ' ' || p.apellidos) LIKE ?)");
            args.add(q);
            args.add(q);
        }

        String sql = SELECT_BASE + where + ORDEN + " LIMIT 20";
        return leerLista(helper.getReadableDatabase().rawQuery(sql, args.toArray(new String[0])));
    }

    /** true si ya existe otra persona con ese DNI. */
    public boolean existeDni(String dni, long excluirId) {
        String sql = "SELECT 1 FROM persona WHERE dni = ? AND id <> ? LIMIT 1";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{dni, String.valueOf(excluirId)})) {
            return c.moveToFirst();
        }
    }

    public ResumenInicio resumen() {
        String sql = "SELECT " +
                "COALESCE(SUM(es_jugador), 0), " +
                "COALESCE(SUM(es_delegado), 0), " +
                "COALESCE(SUM(CASE WHEN fecha_nacimiento > date('now','localtime','-18 years') THEN 1 ELSE 0 END), 0), " +
                "COALESCE(SUM(CASE WHEN NOT EXISTS (SELECT 1 FROM usuario u WHERE u.persona_id = persona.id) THEN 1 ELSE 0 END), 0) " +
                "FROM persona WHERE activo = 1";
        ResumenInicio r = new ResumenInicio();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            if (c.moveToFirst()) {
                r.jugadores = c.getInt(0);
                r.delegados = c.getInt(1);
                r.menores = c.getInt(2);
                r.sinAcceso = c.getInt(3);
            }
        }
        return r;
    }

    public List<Persona> listarJugadoresPorEquipo(long idEquipo) {
        try {
            String sql = SELECT_BASE + "WHERE p.es_jugador = 1 AND p.activo = 1 AND p.id_equipo = ?" + ORDEN;
            return leerLista(helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idEquipo)}));
        } catch (android.database.sqlite.SQLiteException e) {
            return new ArrayList<>();
        }
    }

    // ------------------------------------------------------------------ escritura

    public long insertar(Persona p) {
        return helper.getWritableDatabase().insertOrThrow(PersonaT.TABLA, null, aValores(p));
    }

    public void actualizar(Persona p) {
        helper.getWritableDatabase().update(PersonaT.TABLA, aValores(p),
                PersonaT.ID + " = ?", new String[]{String.valueOf(p.id)});
    }

    public void actualizarFoto(long personaId, @Nullable String ruta) {
        ContentValues v = new ContentValues();
        v.put(PersonaT.FOTO, ruta);
        helper.getWritableDatabase().update(PersonaT.TABLA, v,
                PersonaT.ID + " = ?", new String[]{String.valueOf(personaId)});
    }

    /**
     * Activa o desactiva una persona (borrado lógico).
     * Al desactivar también se desactiva su usuario, para que no pueda ingresar a la app.
     * Ambas actualizaciones van en una transacción: o se aplican las dos o ninguna.
     */
    public void cambiarEstado(long personaId, boolean activo) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues v = new ContentValues();
            v.put(PersonaT.ACTIVO, activo ? 1 : 0);
            db.update(PersonaT.TABLA, v, PersonaT.ID + " = ?", new String[]{String.valueOf(personaId)});

            if (!activo) {
                ContentValues vUsr = new ContentValues();
                vUsr.put(UsuarioT.ACTIVO, 0);
                db.update(UsuarioT.TABLA, vUsr, UsuarioT.PERSONA_ID + " = ?", new String[]{String.valueOf(personaId)});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // ------------------------------------------------------------------ mapeo

    private ContentValues aValores(Persona p) {
        ContentValues v = new ContentValues();
        v.put(PersonaT.DNI, p.dni);
        v.put(PersonaT.NOMBRE, p.nombre);
        v.put(PersonaT.APELLIDOS, p.apellidos);
        v.put(PersonaT.FECHA_NACIMIENTO, p.fechaNacimiento);
        v.put(PersonaT.ACTIVO, p.activo ? 1 : 0);
        v.put(PersonaT.ES_JUGADOR, p.esJugador ? 1 : 0);
        v.put(PersonaT.ES_DELEGADO, p.esDelegado ? 1 : 0);

        if (p.esJugador && p.posicion != null) {
            v.put(PersonaT.POSICION, p.posicion.name());
        } else {
            v.putNull(PersonaT.POSICION);
        }

        if (p.esDelegado) {
            v.put(PersonaT.TELEFONO, p.telefono);
            v.put(PersonaT.CORREO, p.correo);
        } else {
            v.putNull(PersonaT.TELEFONO);
            v.putNull(PersonaT.CORREO);
        }

        if (p.idEquipo != null && p.idEquipo != 0) {
            v.put(PersonaT.ID_EQUIPO, p.idEquipo);
        } else {
            v.putNull(PersonaT.ID_EQUIPO);
        }

        v.put(PersonaT.FOTO, p.foto);
        v.put(PersonaT.CONSENTIMIENTO, p.consentimientoAdulto ? 1 : 0);
        return v;
    }

    private List<Persona> leerLista(Cursor c) {
        List<Persona> lista = new ArrayList<>();
        try {
            int iId = c.getColumnIndexOrThrow(PersonaT.ID);
            int iDni = c.getColumnIndexOrThrow(PersonaT.DNI);
            int iNombre = c.getColumnIndexOrThrow(PersonaT.NOMBRE);
            int iApellidos = c.getColumnIndexOrThrow(PersonaT.APELLIDOS);
            int iFecha = c.getColumnIndexOrThrow(PersonaT.FECHA_NACIMIENTO);
            int iActivo = c.getColumnIndexOrThrow(PersonaT.ACTIVO);
            int iJug = c.getColumnIndexOrThrow(PersonaT.ES_JUGADOR);
            int iDel = c.getColumnIndexOrThrow(PersonaT.ES_DELEGADO);
            int iPos = c.getColumnIndexOrThrow(PersonaT.POSICION);
            int iFoto = c.getColumnIndexOrThrow(PersonaT.FOTO);
            int iTel = c.getColumnIndexOrThrow(PersonaT.TELEFONO);
            int iCorreo = c.getColumnIndexOrThrow(PersonaT.CORREO);
            int iCons = c.getColumnIndexOrThrow(PersonaT.CONSENTIMIENTO);
            int iReg = c.getColumnIndexOrThrow(PersonaT.FECHA_REGISTRO);
            int iAcceso = c.getColumnIndexOrThrow("tiene_acceso");
            int iEqId = c.getColumnIndex(PersonaT.ID_EQUIPO);
            int iNomEq = c.getColumnIndex("nombre_equipo");

            while (c.moveToNext()) {
                Persona p = new Persona();
                p.id = c.getLong(iId);
                p.dni = c.getString(iDni);
                p.nombre = c.getString(iNombre);
                p.apellidos = c.getString(iApellidos);
                p.fechaNacimiento = c.getString(iFecha);
                p.activo = c.getInt(iActivo) == 1;
                p.esJugador = c.getInt(iJug) == 1;
                p.esDelegado = c.getInt(iDel) == 1;
                p.posicion = Posicion.desdeBd(c.getString(iPos));
                p.foto = c.getString(iFoto);
                p.telefono = c.getString(iTel);
                p.correo = c.getString(iCorreo);
                p.consentimientoAdulto = c.getInt(iCons) == 1;
                p.fechaRegistro = c.getString(iReg);
                p.tieneAcceso = c.getInt(iAcceso) == 1;
                if (iEqId != -1 && !c.isNull(iEqId)) p.idEquipo = c.getInt(iEqId);
                if (iNomEq != -1 && !c.isNull(iNomEq)) p.nombreEquipo = c.getString(iNomEq);
                lista.add(p);
            }
        } finally {
            c.close();
        }
        return lista;
    }
}
