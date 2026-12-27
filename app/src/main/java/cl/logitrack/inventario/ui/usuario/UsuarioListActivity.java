package cl.logitrack.inventario.ui.usuario;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import cl.logitrack.inventario.R;
import cl.logitrack.inventario.model.Rol;
import cl.logitrack.inventario.service.ServiceException;
import cl.logitrack.inventario.ui.Contenedor;
import cl.logitrack.inventario.ui.adapter.UsuarioAdapter;
import cl.logitrack.inventario.ui.util.Ejecutor;
import cl.logitrack.inventario.validation.ValidationException;

/**
 * Lista y alta de usuarios (RF-02). Solo accesible para el rol administrador.
 */
public class UsuarioListActivity extends AppCompatActivity {

    private UsuarioAdapter adapter;
    private EditText etNombre;
    private EditText etUsername;
    private EditText etPassword;
    private Spinner spRol;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usuario_list);

        RecyclerView rv = findViewById(R.id.rvUsuarios);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UsuarioAdapter();
        rv.setAdapter(adapter);

        etNombre = findViewById(R.id.etNombreUsuario);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPasswordUsuario);
        spRol = findViewById(R.id.spRol);

        ArrayAdapter<Rol> rolAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Rol.values());
        spRol.setAdapter(rolAdapter);

        Button btnAgregar = findViewById(R.id.btnAgregarUsuario);
        btnAgregar.setOnClickListener(v -> agregar());

        cargar();
    }

    private void cargar() {
        Ejecutor.enSegundoPlano(this,
                () -> Contenedor.get().usuarios().listar(),
                lista -> adapter.actualizar(lista),
                error -> Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void agregar() {
        String nombre = etNombre.getText().toString();
        String username = etUsername.getText().toString();
        String password = etPassword.getText().toString();
        Rol rol = (Rol) spRol.getSelectedItem();

        Ejecutor.enSegundoPlano(this,
                () -> Contenedor.get().usuarios().crear(nombre, username, password, rol),
                creado -> {
                    limpiar();
                    cargar();
                },
                error -> {
                    String mensaje = (error instanceof ValidationException || error instanceof ServiceException)
                            ? error.getMessage()
                            : getString(R.string.msg_error_guardar);
                    Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
                });
    }

    private void limpiar() {
        etNombre.setText("");
        etUsername.setText("");
        etPassword.setText("");
    }
}
