package cl.logitrack.inventario.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import cl.logitrack.inventario.R;
import cl.logitrack.inventario.model.Usuario;
import cl.logitrack.inventario.service.ServiceException;

/**
 * Pantalla de inicio de sesion (RF-02).
 *
 * <p>Captura usuario y contrasena, delega la autenticacion en
 * {@link cl.logitrack.inventario.service.AutenticacionService} y, si es correcta,
 * abre el menu principal. Los errores se muestran como mensajes al usuario sin
 * revelar si fallo el usuario o la contrasena.</p>
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUsuario;
    private EditText etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsuario = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);
        Button btnIngresar = findViewById(R.id.btnIngresar);

        btnIngresar.setOnClickListener(v -> intentarIngreso());
    }

    private void intentarIngreso() {
        String usuario = etUsuario.getText().toString().trim();
        String password = etPassword.getText().toString();
        try {
            Usuario autenticado = Contenedor.get().autenticacion().autenticar(usuario, password);
            Contenedor.get().sesion().iniciarSesion(autenticado);
            startActivity(new Intent(this, MenuActivity.class));
            finish();
        } catch (ServiceException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            etPassword.setText("");
        }
    }
}
