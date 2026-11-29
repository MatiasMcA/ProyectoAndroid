package com.example.proyecto.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.proyecto.R;
import com.example.proyecto.data.VoluntariadoDbHelper;
import com.example.proyecto.util.EjecutorBd;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

/**
 * Actividad encargada del registro de nuevos alumnos creando cuentas en Firebase Auth,
 * sincronizando datos en Realtime Database y almacenando en SQLite local.
 */
public class RegistroAlumnoActivity extends AppCompatActivity {

    private TextInputLayout tilNombre;
    private TextInputLayout tilCorreo;
    private TextInputLayout tilPassword;
    private TextInputLayout tilConfirmar;
    private TextInputEditText etNombre;
    private TextInputEditText etCorreo;
    private TextInputEditText etPassword;
    private TextInputEditText etConfirmar;
    private Spinner spCarrera;
    private Button btnRegistrarme;
    private TextView tvIrLogin;

    private FirebaseAuth mAuth;

    /**
     * Inicializa la actividad de registro, configura las vistas y establece los escuchadores de eventos.
     *
     * @param savedInstanceState estado previo de la actividad si fue recreada
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro_alumno);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        mAuth = FirebaseAuth.getInstance();

        tilNombre = findViewById(R.id.tilNombre);
        tilCorreo = findViewById(R.id.tilCorreo);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirmar = findViewById(R.id.tilConfirmar);
        etNombre = findViewById(R.id.etNombre);
        etCorreo = findViewById(R.id.etCorreo);
        etPassword = findViewById(R.id.etPassword);
        etConfirmar = findViewById(R.id.etConfirmar);
        spCarrera = findViewById(R.id.spCarrera);
        btnRegistrarme = findViewById(R.id.btnRegistrarme);
        tvIrLogin = findViewById(R.id.tvIrLogin);

        btnRegistrarme.setOnClickListener(v -> validarRegistro());
        tvIrLogin.setOnClickListener(v -> irALogin());
    }

    /**
     * Valida los campos ingresados en el formulario de registro y realiza la creación de cuenta en Firebase y la base de datos.
     */
    private void validarRegistro() {
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmar = etConfirmar.getText().toString().trim();
        String carrera = spCarrera.getSelectedItem().toString();

        tilNombre.setError(null);
        tilCorreo.setError(null);
        tilPassword.setError(null);
        tilConfirmar.setError(null);

        if (nombre.isEmpty()) {
            tilNombre.setError(getString(R.string.error_nombre_vacio));
            return;
        }

        if (correo.isEmpty()) {
            tilCorreo.setError(getString(R.string.error_correo_vacio));
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            tilCorreo.setError(getString(R.string.error_correo_invalido));
            return;
        }

        if (password.length() < 6) {
            tilPassword.setError(getString(R.string.error_password_corta));
            return;
        }

        if (!password.equals(confirmar)) {
            tilConfirmar.setError(getString(R.string.error_passwords_no_coinciden));
            return;
        }

        btnRegistrarme.setEnabled(false);

        EjecutorBd.enSegundoPlano(() -> {
            VoluntariadoDbHelper dbHelper = new VoluntariadoDbHelper(getApplicationContext());
            boolean existeLocal = dbHelper.existeCorreo(correo);
            dbHelper.close();

            EjecutorBd.enPrincipal(() -> {
                if (isDestroyed()) return;
                if (existeLocal) {
                    btnRegistrarme.setEnabled(true);
                    tilCorreo.setError(getString(R.string.error_correo_existente));
                    return;
                }

                mAuth.createUserWithEmailAndPassword(correo, password)
                        .addOnCompleteListener(this, task -> {
                            if (task.isSuccessful()) {
                                FirebaseUser user = mAuth.getCurrentUser();
                                String uid = user != null ? user.getUid() : "";

                                DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("usuarios").child(uid);
                                Map<String, Object> datosUsuario = new HashMap<>();
                                datosUsuario.put("uid", uid);
                                datosUsuario.put("nombre", nombre);
                                datosUsuario.put("correo", correo);
                                datosUsuario.put("carrera", carrera);
                                userRef.setValue(datosUsuario);

                                guardarLocalYFinalizar(nombre, correo, password, carrera);
                            } else {
                                Exception e = task.getException();
                                if (e instanceof FirebaseAuthUserCollisionException) {
                                    btnRegistrarme.setEnabled(true);
                                    tilCorreo.setError(getString(R.string.error_correo_existente));
                                } else {
                                    guardarLocalYFinalizar(nombre, correo, password, carrera);
                                }
                            }
                        });
            });
        });
    }

    /**
     * Guarda la información del usuario en la base de datos SQLite local y navega a la pantalla de inicio de sesión.
     *
     * @param nombre el nombre completo del alumno
     * @param correo el correo electrónico del alumno
     * @param password la contraseña del alumno
     * @param carrera la carrera del alumno
     */
    private void guardarLocalYFinalizar(String nombre, String correo, String password, String carrera) {
        EjecutorBd.enSegundoPlano(() -> {
            VoluntariadoDbHelper dbHelper = new VoluntariadoDbHelper(getApplicationContext());
            if (!dbHelper.existeCorreo(correo)) {
                dbHelper.insertarUsuario(nombre, correo, password, carrera);
            }
            dbHelper.close();

            EjecutorBd.enPrincipal(() -> {
                if (isDestroyed()) return;
                btnRegistrarme.setEnabled(true);
                Toast.makeText(this, R.string.msg_registro_ok, Toast.LENGTH_SHORT).show();
                irALogin();
            });
        });
    }

    /**
     * Navega a la actividad de inicio de sesión y finaliza la actividad actual.
     */
    private void irALogin() {
        startActivity(new Intent(this, LoginAlumnoActivity.class));
        finish();
    }
}