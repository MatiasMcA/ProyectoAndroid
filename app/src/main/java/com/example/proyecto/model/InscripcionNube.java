package com.example.proyecto.model;

/**
 * Modelo de datos que representa una inscripción estructurada para su almacenamiento y sincronización en Firebase Realtime Database.
 */
public class InscripcionNube {

    public long actividadId;

    public String nombre;

    public String fecha;

    public String lugar;

    public int horas;

    public String estado;

    /**
     * Constructor vacío requerido para la deserialización automática de Firebase Realtime Database.
     */
    public InscripcionNube() {
    }

    /**
     * Crea una instancia de inscripción lista para guardarse en la nube.
     *
     * @param actividadId identificador de la actividad
     * @param nombre nombre de la actividad
     * @param fecha fecha de la actividad
     * @param lugar lugar de la actividad
     * @param horas horas que otorga
     * @param estado estado de la inscripción
     */
    public InscripcionNube(long actividadId, String nombre, String fecha, String lugar,
                           int horas, String estado) {
        this.actividadId = actividadId;
        this.nombre = nombre;
        this.fecha = fecha;
        this.lugar = lugar;
        this.horas = horas;
        this.estado = estado;
    }
}