package com.club.deportivo.model;

/**
 * Entidad Equipo según modelo UML.
 */
public class Equipo {
    public int idEquipo;
    /** FK única hacia Persona.dni (donde esDelegado = 1) */
    public String dniDelegado;
    public String nombre;
    public String logotipoUrl;
    public EstadoEquipo estado = EstadoEquipo.ACTIVO;

    /** Atributos para vistas (calculados en JOIN) */
    public String nombreDelegado;

    public Equipo() { }

    public Equipo(int idEquipo, String dniDelegado, String nombre, String logotipoUrl, EstadoEquipo estado) {
        this.idEquipo = idEquipo;
        this.dniDelegado = dniDelegado;
        this.nombre = nombre;
        this.logotipoUrl = logotipoUrl;
        this.estado = estado != null ? estado : EstadoEquipo.ACTIVO;
    }
}
