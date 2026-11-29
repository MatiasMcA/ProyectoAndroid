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
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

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
                    } else {
                        btnRegistrarme.setEnabled(true);
                        tilCorreo.setError(getString(R.string.error_correo_existente));
                    }
                });
    }

    private void irALogin() {
        startActivity(new Intent(this, LoginAlumnoActivity.class));
        finish();
    }
}