package com.example.proyecto.model;

/**
 * Modelo de datos que representa la inscripción de un usuario a una actividad de voluntariado.
 * Almacena los identificadores de inscripción y actividad, así como la información detallada de la misma.
 */
public class Inscripcion {

    private final long inscripcionId;
    private final long actividadId;
    private final String nombre;
    private final String fecha;
    private final String lugar;
    private final int horas;

    /**
     * Crea una nueva instancia de la clase Inscripcion.
     *
     * @param inscripcionId el identificador único de la inscripción
     * @param actividadId el identificador único de la actividad inscrita
     * @param nombre el nombre de la actividad
     * @param fecha la fecha de realización de la actividad
     * @param lugar el lugar donde se realiza la actividad
     * @param horas las horas de voluntariado que otorga la actividad
     */
    public Inscripcion(long inscripcionId, long actividadId, String nombre,
                       String fecha, String lugar, int horas) {
        this.inscripcionId = inscripcionId;
        this.actividadId = actividadId;
        this.nombre = nombre;
        this.fecha = fecha;
        this.lugar = lugar;
        this.horas = horas;
    }

    /**
     * Obtiene el identificador único de la inscripción.
     *
     * @return el id de la inscripción
     */
    public long getInscripcionId() {
        return inscripcionId;
    }

    /**
     * Obtiene el identificador de la actividad asociada.
     *
     * @return el id de la actividad
     */
    public long getActividadId() {
        return actividadId;
    }

    /**
     * Obtiene el nombre de la actividad.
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
     * Obtiene la cantidad de horas de voluntariado que otorga la actividad.
     *
     * @return las horas de la actividad
     */
    public int getHoras() {
        return horas;
    }
}