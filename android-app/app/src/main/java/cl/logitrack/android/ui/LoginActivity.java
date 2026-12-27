package cl.logitrack.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import cl.logitrack.android.R;
import cl.logitrack.android.data.ConexionLogiTrack;
import cl.logitrack.core.model.Usuario;

import java.util.Optional;

/**
 * Pantalla de inicio de sesión (RF-02). Captura usuario y contraseña mediante
 * componentes gráficos (EditText/Button) y delega la autenticación al core.
 */
public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText etUsuario = findViewById(R.id.etUsuario);
        EditText etClave = findViewById(R.id.etClave);
        Button btnIngresar = findViewById(R.id.btnIngresar);

        ConexionLogiTrack app = ConexionLogiTrack.get();

        btnIngresar.setOnClickListener(v -> {
            String usuario = etUsuario.getText().toString().trim();
            String clave = etClave.getText().toString();

            // Acceso a datos en segundo plano (no en el hilo de UI)
            app.ejecutor().execute(() -> {
                try {
                    Optional<Usuario> r = app.usuarios().autenticar(usuario, clave);
                    runOnUiThread(() -> {
                        if (r.isPresent()) {
                            app.setSesion(r.get());
                            startActivity(new Intent(this, MenuActivity.class));
                            finish();
                        } else {
                            Toast.makeText(this, "Credenciales inválidas o acceso deshabilitado",
                                Toast.LENGTH_LONG).show();
                        }
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(this,
                        "Error de conexión: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            });
        });
    }
}
