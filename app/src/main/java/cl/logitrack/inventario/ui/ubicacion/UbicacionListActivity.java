package cl.logitrack.inventario.ui.ubicacion;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import cl.logitrack.inventario.R;
import cl.logitrack.inventario.model.Ubicacion;
import cl.logitrack.inventario.service.ServiceException;
import cl.logitrack.inventario.ui.Contenedor;
import cl.logitrack.inventario.ui.adapter.UbicacionAdapter;
import cl.logitrack.inventario.ui.util.Ejecutor;
import cl.logitrack.inventario.validation.ValidationException;

/**
 * Lista y alta rapida de ubicaciones de almacenamiento (RF-01).
 */
public class UbicacionListActivity extends AppCompatActivity {

    private UbicacionAdapter adapter;
    private EditText etCodigo;
    private EditText etZona;
    private EditText etCapacidad;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ubicacion_list);

        RecyclerView rv = findViewById(R.id.rvUbicaciones);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UbicacionAdapter();
        rv.setAdapter(adapter);

        etCodigo = findViewById(R.id.etCodigoUbicacion);
        etZona = findViewById(R.id.etZonaUbicacion);
        etCapacidad = findViewById(R.id.etCapacidadUbicacion);
        Button btnAgregar = findViewById(R.id.btnAgregarUbicacion);
        btnAgregar.setOnClickListener(v -> agregar());

        cargar();
    }

    private void cargar() {
        Ejecutor.enSegundoPlano(this,
                () -> Contenedor.get().ubicaciones().listar(),
                lista -> adapter.actualizar(lista),
                error -> Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void agregar() {
        Ubicacion u = new Ubicacion();
        u.setCodigo(etCodigo.getText().toString());
        u.setZona(etZona.getText().toString());
        u.setDescripcion(etZona.getText().toString());
        u.setCapacidad(enteroSeguro(etCapacidad.getText().toString()));
        u.setActivo(true);

        Ejecutor.enSegundoPlano(this,
                () -> Contenedor.get().ubicaciones().crear(u),
                creada -> {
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
        etCodigo.setText("");
        etZona.setText("");
        etCapacidad.setText("");
    }

    private int enteroSeguro(String valor) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
