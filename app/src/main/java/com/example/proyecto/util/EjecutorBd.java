package com.example.proyecto.util;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Gestor de hilos para la ejecución asíncrona de tareas de base de datos.
 * Permite ejecutar operaciones pesadas en un hilo secundario y enviar callbacks
 * de vuelta al hilo principal de la interfaz de usuario.
 */
public final class EjecutorBd {

    private static final ExecutorService EJECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler HANDLER_PRINCIPAL = new Handler(Looper.getMainLooper());

    /**
     * Constructor privado para prevenir la instanciación de esta clase de utilidad.
     */
    private EjecutorBd() {
    }

    /**
     * Ejecuta una tarea en segundo plano utilizando un hilo secundario.
     *
     * @param tarea la tarea a ejecutar fuera del hilo principal
     */
    public static void enSegundoPlano(Runnable tarea) {
        EJECUTOR.execute(tarea);
    }

    /**
     * Publica una tarea para ser ejecutada en el hilo principal de la interfaz de usuario.
     *
     * @param tarea la tarea a ejecutar en el hilo principal
     */
    public static void enPrincipal(Runnable tarea) {
        HANDLER_PRINCIPAL.post(tarea);
    }
}