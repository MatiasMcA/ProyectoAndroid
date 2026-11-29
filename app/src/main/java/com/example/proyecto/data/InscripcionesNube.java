package com.example.proyecto.data;

import androidx.annotation.NonNull;

import com.example.proyecto.model.Inscripcion;
import com.example.proyecto.model.InscripcionNube;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

/**
 * Acceso a las inscripciones guardadas en Firebase Realtime Database.
 * <p>
 * Estructura: {@code inscripciones/{uid}/{clavePush}}, donde cada inscripción tiene una clave
 * generada con {@code push().getKey()}.
 */
public final class InscripcionesNube {

    private static final String NODO = "inscripciones";

    /** Avisa a la pantalla cuando cambian las inscripciones en la nube. */
    public interface OnCambio {

        /**
         * Se llama cada vez que cambian los datos en la nube.
         *
         * @param lista inscripciones con el estado pedido
         */
        void alCambiar(ArrayList<Inscripcion> lista);

        /** Se llama si no hay sesión o si Firebase no pudo leer los datos. */
        void alFallar();
    }

    /** Evita crear instancias: la clase solo tiene métodos estáticos. */
    private InscripcionesNube() {
    }

    /**
     * Indica si hay un usuario con sesión iniciada en Firebase.
     *
     * @return true si existe una sesión activa
     */
    public static boolean haySesion() {
        return FirebaseAuth.getInstance().getCurrentUser() != null;
    }

    private static DatabaseReference referencia() {
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        if (usuario == null) {
            return null;
        }
        return FirebaseDatabase.getInstance().getReference(NODO).child(usuario.getUid());
    }

    /**
     * Guarda una inscripción nueva con una clave generada por {@code push().getKey()}.
     *
     * @param inscripcion datos que se guardan
     * @return clave generada, o null si no hay sesión o no se pudo crear
     */
    public static String guardar(InscripcionNube inscripcion) {
        DatabaseReference ref = referencia();
        if (ref == null || inscripcion == null) {
            return null;
        }
        String clave = ref.push().getKey();
        if (clave == null) {
            return null;
        }
        ref.child(clave).setValue(inscripcion);
        return clave;
    }

    /**
     * Cambia el estado de la inscripción de una actividad.
     *
     * @param actividadId identificador de la actividad
     * @param estado      estado nuevo (Inscrito o Completada)
     */
    public static void actualizarEstado(long actividadId, String estado) {
        DatabaseReference ref = referencia();
        if (ref == null) {
            return;
        }
        ref.orderByChild("actividadId").equalTo(actividadId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot hijo : snapshot.getChildren()) {
                            hijo.getRef().child("estado").setValue(estado);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
    }

    /**
     * Elimina de la nube la inscripción de una actividad.
     *
     * @param actividadId identificador de la actividad
     */
    public static void eliminar(long actividadId) {
        DatabaseReference ref = referencia();
        if (ref == null) {
            return;
        }
        ref.orderByChild("actividadId").equalTo(actividadId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot hijo : snapshot.getChildren()) {
                            hijo.getRef().removeValue();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
    }

    /**
     * Escucha en tiempo real las inscripciones del usuario con un estado dado.
     *
     * @param estado   estado que se filtra (Inscrito o Completada)
     * @param callback recibe la lista cada vez que cambian los datos
     * @return oyente registrado, que debe quitarse con {@link #dejarDeEscuchar(ValueEventListener)};
     *         null si no hay sesión
     */
    public static ValueEventListener escuchar(String estado, OnCambio callback) {
        DatabaseReference ref = referencia();
        if (ref == null) {
            callback.alFallar();
            return null;
        }
        ValueEventListener escucha = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ArrayList<Inscripcion> lista = new ArrayList<>();
                for (DataSnapshot hijo : snapshot.getChildren()) {
                    InscripcionNube nube = hijo.getValue(InscripcionNube.class);
                    if (nube != null && estado.equals(nube.estado)) {
                        lista.add(new Inscripcion(-1, nube.actividadId, nube.nombre,
                                nube.fecha, nube.lugar, nube.horas));
                    }
                }
                callback.alCambiar(lista);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.alFallar();
            }
        };
        ref.addValueEventListener(escucha);
        return escucha;
    }

    /**
     * Quita un oyente registrado con {@link #escuchar(String, OnCambio)}.
     *
     * @param escucha oyente que se quita
     */
    public static void dejarDeEscuchar(ValueEventListener escucha) {
        DatabaseReference ref = referencia();
        if (ref != null && escucha != null) {
            ref.removeEventListener(escucha);
        }
    }
}