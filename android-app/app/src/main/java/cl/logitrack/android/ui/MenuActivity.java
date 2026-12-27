package cl.logitrack.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import cl.logitrack.android.R;
import cl.logitrack.android.data.ConexionLogiTrack;
import cl.logitrack.core.model.Usuario;

/**
 * Menú principal tras el login. Ofrece navegación a inventario (RF-01) y, si
 * el usuario tiene permisos, a la gestión de usuarios (RF-02).
 */
public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        Usuario sesion = ConexionLogiTrack.get().getSesion();
        TextView tvBienvenida = findViewById(R.id.tvBienvenida);
        tvBienvenida.setText("Bienvenido/a, " + (sesion != null ? sesion.getNombre() : ""));

        Button btnInventario = findViewById(R.id.btnInventario);
        Button btnUsuarios = findViewById(R.id.btnUsuarios);
        Button btnSalir = findViewById(R.id.btnSalir);

        btnInventario.setOnClickListener(v ->
            startActivity(new Intent(this, ProductoListActivity.class)));

        btnUsuarios.setOnClickListener(v ->
            startActivity(new Intent(this, UsuarioListActivity.class)));

        btnSalir.setOnClickListener(v -> {
            ConexionLogiTrack.get().cerrarSesion();
            finish();
        });
    }
}
