package com.club.deportivo.model;

/**
 * Entidad InscripcionEquipo según modelo UML.
 * Relación muchos a muchos entre Campeonato y Equipo, registrada por un Usuario.
 */
public class InscripcionEquipo {
    public int idCampeonato;
    public int idEquipo;
    public String fechaInscripcion;
    /** FK hacia Usuario.id */
    public long registradoPor;

    /** Atributos para vistas (calculados en JOIN) */
    public String nombreEquipo;
    public String logotipoEquipo;
    public String denominacionCampeonato;
    public String usuarioRegistroEmail;

    public InscripcionEquipo() { }

    public InscripcionEquipo(int idCampeonato, int idEquipo, String fechaInscripcion, long registradoPor) {
        this.idCampeonato = idCampeonato;
        this.idEquipo = idEquipo;
        this.fechaInscripcion = fechaInscripcion;
        this.registradoPor = registradoPor;
    }

    public int getIdCampeonato() { return idCampeonato; }
    public void setIdCampeonato(int idCampeonato) { this.idCampeonato = idCampeonato; }

    public int getIdEquipo() { return idEquipo; }
    public void setIdEquipo(int idEquipo) { this.idEquipo = idEquipo; }

    public String getFechaInscripcion() { return fechaInscripcion; }
    public void setFechaInscripcion(String fechaInscripcion) { this.fechaInscripcion = fechaInscripcion; }

    public long getRegistradoPor() { return registradoPor; }
    public void setRegistradoPor(long registradoPor) { this.registradoPor = registradoPor; }

    public String getNombreEquipo() { return nombreEquipo; }
    public void setNombreEquipo(String nombreEquipo) { this.nombreEquipo = nombreEquipo; }

    public String getLogotipoEquipo() { return logotipoEquipo; }
    public void setLogotipoEquipo(String logotipoEquipo) { this.logotipoEquipo = logotipoEquipo; }

    public String getDenominacionCampeonato() { return denominacionCampeonato; }
    public void setDenominacionCampeonato(String denominacionCampeonato) { this.denominacionCampeonato = denominacionCampeonato; }

    public String getUsuarioRegistroEmail() { return usuarioRegistroEmail; }
    public void setUsuarioRegistroEmail(String usuarioRegistroEmail) { this.usuarioRegistroEmail = usuarioRegistroEmail; }
}
