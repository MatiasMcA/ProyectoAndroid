package com.example.proyecto.model;

/**
 * Modelo de datos que representa una actividad de voluntariado.
 * Contiene la información básica de la actividad como identificador, nombre, fecha, lugar y cupos disponibles.
 */
public class Actividad {

    private final long id;
    private final String nombre;
    private final String fecha;
    private final String lugar;
    private final int cupos;

    /**
     * Crea una nueva instancia de la clase Actividad.
     *
     * @param id el identificador único de la actividad
     * @param nombre el nombre o título de la actividad
     * @param fecha la fecha de realización de la actividad
     * @param lugar la ubicación o dirección donde se realiza la actividad
     * @param cupos la cantidad de cupos disponibles para la actividad
     */
    public Actividad(long id, String nombre, String fecha, String lugar, int cupos) {
        this.id = id;
        this.nombre = nombre;
        this.fecha = fecha;
        this.lugar = lugar;
        this.cupos = cupos;
    }

    /**
     * Obtiene el identificador único de la actividad.
     *
     * @return el id de la actividad
     */
    public long getId() {
        return id;
    }

    /**
     * Obtiene el nombre o título de la actividad.
     *
     * @return el nombre de la actividad
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Obtiene la fecha de realización de la actividad.
     *
     * @return la fecha de la actividad
     */
    public String getFecha() {
        return fecha;
    }

    /**
     * Obtiene el lugar donde se realiza la actividad.
     *
     * @return el lugar de la actividad
     */
    public String getLugar() {
        return lugar;
    }

    /**
     * Obtiene la cantidad de cupos disponibles.
     *
     * @return la cantidad de cupos
     */
    public int getCupos() {
        return cupos;
    }
}