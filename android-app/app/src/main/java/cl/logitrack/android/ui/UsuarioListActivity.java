package cl.logitrack.android.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import cl.logitrack.android.R;
import cl.logitrack.android.data.ConexionLogiTrack;
import cl.logitrack.core.model.Usuario;

import java.util.ArrayList;
import java.util.List;

/**
 * Listado de usuarios y accesos (RF-02). Evidencia el control de permisos: la
 * gestión real (alta, deshabilitación, cambio de rol) exige el permiso
 * GESTION_USUARIOS, validado en el core.
 */
public class UsuarioListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usuario_list);

        ListView lista = findViewById(R.id.listaUsuarios);
        List<String> items = new ArrayList<>();
        ArrayAdapter<String> adapter =
            new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        lista.setAdapter(adapter);

        ConexionLogiTrack app = ConexionLogiTrack.get();
        app.ejecutor().execute(() -> {
            try {
                List<Usuario> usuarios = app.usuarios().listar();
                runOnUiThread(() -> {
                    for (Usuario u : usuarios) {
                        items.add(u.getUsername() + "  ·  " + u.getNombre()
                            + (u.isActivo() ? "  (activo)" : "  (inactivo)"));
                    }
                    adapter.notifyDataSetChanged();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                    "Error al cargar usuarios: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }
}
