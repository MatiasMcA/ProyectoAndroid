package com.example.proyecto.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.proyecto.R;
import com.example.proyecto.data.VoluntariadoDbHelper;
import com.example.proyecto.ui.menu.MenuPrincipalActivity;
import com.example.proyecto.util.EjecutorBd;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Actividad encargada de gestionar el inicio de sesión de alumnos mediante Firebase Authentication
 * con respaldo en la base de datos SQLite local.
 */
public class LoginAlumnoActivity extends AppCompatActivity {

    private TextInputLayout tilCorreo;
    private TextInputLayout tilPassword;
    private TextInputEditText etCorreo;
    private TextInputEditText etPassword;
    private Button btnIngresar;
    private TextView tvIrRegistro;

    private FirebaseAuth mAuth;

    /**
     * Inicializa la actividad, configura las vistas, la bandera de seguridad y los escuchadores de los botones.
     *
     * @param savedInstanceState estado previo de la actividad si fue recreada
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login_alumno);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        mAuth = FirebaseAuth.getInstance();

        tilCorreo = findViewById(R.id.tilCorreo);
        tilPassword = findViewById(R.id.tilPassword);
        etCorreo = findViewById(R.id.etCorreo);
        etPassword = findViewById(R.id.etPassword);
        btnIngresar = findViewById(R.id.btnIngresar);
        tvIrRegistro = findViewById(R.id.tvIrRegistro);

        btnIngresar.setOnClickListener(v -> validarLogin());

        tvIrRegistro.setOnClickListener(v ->
                startActivity(new Intent(this, RegistroAlumnoActivity.class)));
    }

    /**
     * Valida las credenciales ingresadas por el usuario y autentica a través de Firebase Auth o la base de datos local.
     */
    private void validarLogin() {
        String correo = etCorreo.getText() != null ? etCorreo.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        tilCorreo.setError(null);
        tilPassword.setError(null);

        if (correo.isEmpty()) {
            tilCorreo.setError(getString(R.string.error_correo_vacio));
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            tilCorreo.setError(getString(R.string.error_correo_invalido));
            return;
        }

        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.error_password_vacia));
            return;
        }

        btnIngresar.setEnabled(false);

        mAuth.signInWithEmailAndPassword(correo, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        ingresoExitoso(correo);
                    } else {
                        EjecutorBd.enSegundoPlano(() -> {
                            VoluntariadoDbHelper dbHelper = new VoluntariadoDbHelper(getApplicationContext());
                            boolean validoLocal = dbHelper.validarLogin(correo, password);
                            dbHelper.close();

                            EjecutorBd.enPrincipal(() -> {
                                if (isDestroyed()) return;
                                if (validoLocal) {
                                    ingresoExitoso(correo);
                                } else {
                                    btnIngresar.setEnabled(true);
                                    tilPassword.setError(getString(R.string.error_credenciales));
                                }
                            });
                        });
                    }
                });
    }

    /**
     * Muestra un mensaje de éxito y navega hacia el menú principal de la aplicación.
     *
     * @param correo el correo electrónico del usuario autenticado
     */
    private void ingresoExitoso(String correo) {
        if (isDestroyed()) return;
        btnIngresar.setEnabled(true);
        Toast.makeText(this, R.string.msg_login_ok, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, MenuPrincipalActivity.class);
        intent.putExtra("correo", correo);
        startActivity(intent);
        finish();
    }
}