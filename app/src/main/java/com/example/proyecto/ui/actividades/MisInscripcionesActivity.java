package com.example.proyecto.ui.actividades;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto.R;
import com.example.proyecto.adapter.InscripcionAdapter;
import com.example.proyecto.data.InscripcionesNube;
import com.example.proyecto.data.VoluntariadoDbHelper;
import com.example.proyecto.model.Inscripcion;
import com.example.proyecto.util.EjecutorBd;
import com.example.proyecto.util.RecordatorioHelper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

/**
 * Actividad que muestra las inscripciones vigentes del usuario y permite marcarlas como completadas o cancelarlas.
 * Sincroniza la información en tiempo real con Firebase Realtime Database o desde la base de datos SQLite local.
 */
public class MisInscripcionesActivity extends AppCompatActivity {

    private TextView tvVacio;
    private InscripcionAdapter adapter;
    private final ArrayList<Inscripcion> inscripciones = new ArrayList<>();
    private String correo;
    private ValueEventListener escucha;

    /**
     * Inicializa la actividad de inscripciones, configura el RecyclerView, el adaptador y los escuchadores de los botones.
     *
     * @param savedInstanceState estado previo de la actividad si fue recreada
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mis_inscripciones);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        RecyclerView rvInscripciones = findViewById(R.id.rvInscripciones);
        tvVacio = findViewById(R.id.tvVacio);
        correo = getIntent().getStringExtra("correo");
        if (correo == null) {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null && user.getEmail() != null) {
                correo = user.getEmail();
            } else {
                correo = "";
            }
        }

        adapter = new InscripcionAdapter(inscripciones, this::mostrarOpciones);
        rvInscripciones.setLayoutManager(new LinearLayoutManager(this));
        rvInscripciones.setAdapter(adapter);
    }

    /**
     * Inicia el escuchador de cambios en tiempo real con Firebase Realtime Database para las inscripciones vigentes o las lee de SQLite local.
     */
    @Override
    protected void onStart() {
        super.onStart();
        if (InscripcionesNube.haySesion()) {
            escucha = InscripcionesNube.escuchar(VoluntariadoDbHelper.ESTADO_INSCRITO,
                    new InscripcionesNube.OnCambio() {
                        @Override
                        public void alCambiar(ArrayList<Inscripcion> lista) {
                            mostrarLista(lista);
                        }

                        @Override
                        public void alFallar() {
                            cargarDesdeSqlite();
                        }
                    });
        } else {
            cargarDesdeSqlite();
        }
    }

    /**
     * Detiene y remueve el escuchador de tiempo real de Firebase al detener la actividad.
     */
    @Override
    protected void onStop() {
        super.onStop();
        if (escucha != null) {
            InscripcionesNube.dejarDeEscuchar(escucha);
            escucha = null;
        }
    }

    /**
     * Actualiza la lista de inscripciones en el adaptador y alterna la visibilidad del mensaje de lista vacía.
     *
     * @param lista la lista de inscripciones a desplegar
     */
    private void mostrarLista(ArrayList<Inscripcion> lista) {
        inscripciones.clear();
        if (lista != null) {
            inscripciones.addAll(lista);
        }
        adapter.notifyDataSetChanged();
        tvVacio.setVisibility(inscripciones.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /**
     * Carga de manera asíncrona las inscripciones vigentes del usuario desde la base de datos SQLite local.
     */
    private void cargarDesdeSqlite() {
        EjecutorBd.enSegundoPlano(() -> {
            VoluntariadoDbHelper dbHelper = new VoluntariadoDbHelper(getApplicationContext());
            long usuarioId = dbHelper.obtenerUsuarioId(correo);
            ArrayList<Inscripcion> lista = dbHelper.obtenerListaInscripciones(
                    usuarioId, VoluntariadoDbHelper.ESTADO_INSCRITO);
            dbHelper.close();

            EjecutorBd.enPrincipal(() -> {
                if (isDestroyed()) {
                    return;
                }
                mostrarLista(lista);
            });
        });
    }

    /**
     * Muestra un cuadro de diálogo con las opciones disponibles para completar o cancelar una inscripción seleccionada.
     *
     * @param inscripcion la inscripción sobre la cual se realizarán las opciones
     */
    private void mostrarOpciones(Inscripcion inscripcion) {
        if (inscripcion == null) return;
        String[] opciones = {getString(R.string.opcion_completar), getString(R.string.opcion_cancelar)};
        new AlertDialog.Builder(this)
                .setTitle(R.string.opciones_titulo)
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) {
                        completar(inscripcion);
                    } else {
                        confirmarCancelacion(inscripcion);
                    }
                })
                .show();
    }

    /**
     * Muestra un cuadro de diálogo de confirmación antes de cancelar una inscripción.
     *
     * @param inscripcion la inscripción que se desea cancelar
     */
    private void confirmarCancelacion(Inscripcion inscripcion) {
        if (inscripcion == null) return;
        new AlertDialog.Builder(this)
                .setTitle(R.string.cancelar_titulo)
                .setMessage(R.string.cancelar_mensaje)
                .setPositiveButton(R.string.cancelar_si, (dialog, which) -> cancelar(inscripcion))
                .setNegativeButton(R.string.cancelar_no, null)
                .show();
    }

    /**
     * Marca una inscripción como completada en SQLite, cancela su recordatorio programado y actualiza el estado en Firebase Realtime Database.
     *
     * @param inscripcion la inscripción que se marcará como completada
     */
    private void completar(Inscripcion inscripcion) {
        if (inscripcion == null) return;
        EjecutorBd.enSegundoPlano(() -> {
            VoluntariadoDbHelper dbHelper = new VoluntariadoDbHelper(getApplicationContext());
            long usuarioId = dbHelper.obtenerUsuarioId(correo);
            dbHelper.completarInscripcionPorActividad(usuarioId, inscripcion.getActividadId());
            dbHelper.close();

            EjecutorBd.enPrincipal(() -> {
                if (isDestroyed()) {
                    return;
                }
                RecordatorioHelper.cancelar(getApplicationContext(), inscripcion.getActividadId());
                InscripcionesNube.actualizarEstado(inscripcion.getActividadId(),
                        VoluntariadoDbHelper.ESTADO_COMPLETADA);
                Toast.makeText(this, R.string.msg_inscripcion_completada, Toast.LENGTH_SHORT).show();
                if (!InscripcionesNube.haySesion()) {
                    cargarDesdeSqlite();
                }
            });
        });
    }

    /**
     * Cancela una inscripción en SQLite devolviendo el cupo a la actividad, destruye el recordatorio y elimina el registro en Firebase Realtime Database.
     *
     * @param inscripcion la inscripción que se cancelará
     */
    private void cancelar(Inscripcion inscripcion) {
        if (inscripcion == null) return;
        EjecutorBd.enSegundoPlano(() -> {
            VoluntariadoDbHelper dbHelper = new VoluntariadoDbHelper(getApplicationContext());
            long usuarioId = dbHelper.obtenerUsuarioId(correo);
            dbHelper.cancelarInscripcionPorActividad(usuarioId, inscripcion.getActividadId());
            dbHelper.close();

            EjecutorBd.enPrincipal(() -> {
                if (isDestroyed()) {
                    return;
                }
                RecordatorioHelper.cancelar(getApplicationContext(), inscripcion.getActividadId());
                InscripcionesNube.eliminar(inscripcion.getActividadId());
                Toast.makeText(this, R.string.msg_inscripcion_cancelada, Toast.LENGTH_SHORT).show();
                if (!InscripcionesNube.haySesion()) {
                    cargarDesdeSqlite();
                }
            });
        });
    }
}