package com.example.proyecto.ui.actividades;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

/**
 * Actividad que muestra las actividades de voluntariado completadas por el usuario y el cálculo total de horas acumuladas,
 * sincronizando los datos en tiempo real mediante Firebase o leyéndolos desde SQLite local.
 */
public class HistorialHorasActivity extends AppCompatActivity {

    private TextView tvTotalHoras;
    private TextView tvVacioHistorial;
    private InscripcionAdapter adapter;
    private final ArrayList<Inscripcion> completadas = new ArrayList<>();
    private String correo;
    private ValueEventListener escucha;

    /**
     * Inicializa la actividad de historial, configura el RecyclerView, el adaptador y obtiene los extras del Intent.
     *
     * @param savedInstanceState estado previo de la actividad si fue recreada
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_historial_horas);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        RecyclerView rvHistorial = findViewById(R.id.rvHistorial);
        tvTotalHoras = findViewById(R.id.tvTotalHoras);
        tvVacioHistorial = findViewById(R.id.tvVacioHistorial);
        correo = getIntent().getStringExtra("correo");
        if (correo == null) {
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null && user.getEmail() != null) {
                correo = user.getEmail();
            } else {
                correo = "";
            }
        }

        adapter = new InscripcionAdapter(completadas, null);
        rvHistorial.setLayoutManager(new LinearLayoutManager(this));
        rvHistorial.setAdapter(adapter);
    }

    /**
     * Inicia la sincronización en tiempo real de las inscripciones completadas con Firebase Realtime Database o desde SQLite local al iniciar la actividad.
     */
    @Override
    protected void onStart() {
        super.onStart();
        if (InscripcionesNube.haySesion()) {
            escucha = InscripcionesNube.escuchar(VoluntariadoDbHelper.ESTADO_COMPLETADA,
                    new InscripcionesNube.OnCambio() {
                        @Override
                        public void alCambiar(ArrayList<Inscripcion> lista) {
                            int total = 0;
                            if (lista != null) {
                                for (Inscripcion inscripcion : lista) {
                                    total += inscripcion.getHoras();
                                }
                            }
                            mostrar(lista, total);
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
     * Detiene y remueve el escuchador de eventos en tiempo real de Firebase al detenerse la actividad.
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
     * Actualiza la lista de actividades completadas en el adaptador, refresca el total de horas e intercambia la visibilidad del mensaje de lista vacía.
     *
     * @param lista la lista de inscripciones completadas a mostrar
     * @param total la suma total de horas de voluntariado completadas
     */
    private void mostrar(ArrayList<Inscripcion> lista, int total) {
        completadas.clear();
        if (lista != null) {
            completadas.addAll(lista);
        }
        adapter.notifyDataSetChanged();
        tvTotalHoras.setText(getString(R.string.historial_total, total));
        tvVacioHistorial.setVisibility(completadas.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /**
     * Carga de forma asíncrona las inscripciones completadas y el total de horas desde la base de datos SQLite local.
     */
    private void cargarDesdeSqlite() {
        EjecutorBd.enSegundoPlano(() -> {
            VoluntariadoDbHelper dbHelper = new VoluntariadoDbHelper(getApplicationContext());
            long usuarioId = dbHelper.obtenerUsuarioId(correo);
            ArrayList<Inscripcion> lista = dbHelper.obtenerListaInscripciones(
                    usuarioId, VoluntariadoDbHelper.ESTADO_COMPLETADA);
            int total = dbHelper.obtenerTotalHoras(usuarioId);
            dbHelper.close();

            EjecutorBd.enPrincipal(() -> {
                if (isDestroyed()) {
                    return;
                }
                mostrar(lista, total);
            });
        });
    }
}