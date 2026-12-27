package cl.logitrack.inventario.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import cl.logitrack.inventario.R;
import cl.logitrack.inventario.model.Usuario;
import cl.logitrack.inventario.ui.producto.ProductoListActivity;
import cl.logitrack.inventario.ui.ubicacion.UbicacionListActivity;
import cl.logitrack.inventario.ui.usuario.UsuarioListActivity;

/**
 * Menu principal de la aplicacion.
 *
 * <p>Muestra el usuario y rol activos y da acceso a los modulos de productos,
 * ubicaciones y usuarios. El modulo de usuarios solo se habilita para el rol
 * administrador (control de acceso, RF-02).</p>
 */
public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        Usuario usuario = Contenedor.get().sesion().getUsuarioActual();
        TextView tvBienvenida = findViewById(R.id.tvBienvenida);
        if (usuario != null) {
            tvBienvenida.setText(getString(R.string.menu_bienvenida, usuario.getNombre(),
                    usuario.getRol().getEtiqueta()));
        }

        Button btnProductos = findViewById(R.id.btnProductos);
        Button btnUbicaciones = findViewById(R.id.btnUbicaciones);
        Button btnUsuarios = findViewById(R.id.btnUsuarios);
        Button btnSalir = findViewById(R.id.btnSalir);

        btnProductos.setOnClickListener(v -> startActivity(new Intent(this, ProductoListActivity.class)));
        btnUbicaciones.setOnClickListener(v -> startActivity(new Intent(this, UbicacionListActivity.class)));

        // Control de acceso por rol: solo el administrador gestiona usuarios.
        if (usuario != null && usuario.esAdministrador()) {
            btnUsuarios.setVisibility(View.VISIBLE);
            btnUsuarios.setOnClickListener(v -> startActivity(new Intent(this, UsuarioListActivity.class)));
        } else {
            btnUsuarios.setVisibility(View.GONE);
        }

        btnSalir.setOnClickListener(v -> {
            Contenedor.get().sesion().cerrarSesion();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
