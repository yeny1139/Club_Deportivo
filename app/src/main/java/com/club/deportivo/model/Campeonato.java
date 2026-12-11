package com.club.deportivo.model;

/**
 * Entidad Campeonato según modelo UML.
 */
public class Campeonato {
    public int idCampeonato;
    public String denominacion;
    public String temporada;
    public int anio;
    public String fechaInicio;
    public String fechaFin;
    public int puntosVictoria = 3;
    public int puntosEmpate = 1;
    public EstadoCampeonato estado = EstadoCampeonato.PROGRAMADO;

    public Campeonato() { }

    public Campeonato(int idCampeonato, String denominacion, String temporada, int anio,
                      String fechaInicio, String fechaFin, int puntosVictoria, int puntosEmpate,
                      EstadoCampeonato estado) {
        this.idCampeonato = idCampeonato;
        this.denominacion = denominacion;
        this.temporada = temporada;
        this.anio = anio;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.puntosVictoria = puntosVictoria;
        this.puntosEmpate = puntosEmpate;
        this.estado = estado != null ? estado : EstadoCampeonato.PROGRAMADO;
    }
}
