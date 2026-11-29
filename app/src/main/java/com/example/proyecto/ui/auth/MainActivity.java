package com.example.proyecto.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.proyecto.R;
import com.example.proyecto.ui.menu.MenuPrincipalActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Actividad de bienvenida y punto de entrada principal que verifica la persistencia de la sesión del usuario en Firebase.
 */
public class MainActivity extends AppCompatActivity {

    private Button btnIrLogin;
    private Button btnIrRegistro;

    /**
     * Inicializa la actividad y verifica si existe una sesión activa de Firebase antes de mostrar la pantalla principal.
     *
     * @param savedInstanceState estado previo de la actividad si fue recreada
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseUser usuarioActual = FirebaseAuth.getInstance().getCurrentUser();
        if (usuarioActual != null && usuarioActual.getEmail() != null) {
            Intent intent = new Intent(this, MenuPrincipalActivity.class);
            intent.putExtra("correo", usuarioActual.getEmail());
            startActivity(intent);
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnIrLogin = findViewById(R.id.btnIrLogin);
        btnIrRegistro = findViewById(R.id.btnIrRegistro);

        btnIrLogin.setOnClickListener(view ->
                startActivity(new Intent(this, LoginAlumnoActivity.class)));

        btnIrRegistro.setOnClickListener(view ->
                startActivity(new Intent(this, RegistroAlumnoActivity.class)));
    }
}