package cl.logitrack.inventario.ui.producto;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import cl.logitrack.inventario.R;
import cl.logitrack.inventario.model.Producto;
import cl.logitrack.inventario.service.ServiceException;
import cl.logitrack.inventario.ui.Contenedor;
import cl.logitrack.inventario.ui.util.Ejecutor;
import cl.logitrack.inventario.validation.ValidationException;

/**
 * Formulario para crear o editar un {@link Producto} (RF-01).
 *
 * <p>Si recibe {@link #EXTRA_PRODUCTO_ID} edita el producto indicado; en caso
 * contrario crea uno nuevo. Las reglas de negocio se validan en la capa de
 * servicios; aqui solo se capturan los datos y se muestran los mensajes.</p>
 */
public class ProductoFormActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCTO_ID = "producto_id";

    private EditText etSku;
    private EditText etNombre;
    private EditText etDescripcion;
    private EditText etUnidad;
    private EditText etStockMinimo;

    private Integer productoId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_producto_form);

        etSku = findViewById(R.id.etSku);
        etNombre = findViewById(R.id.etNombreProducto);
        etDescripcion = findViewById(R.id.etDescripcion);
        etUnidad = findViewById(R.id.etUnidad);
        etStockMinimo = findViewById(R.id.etStockMinimo);
        Button btnGuardar = findViewById(R.id.btnGuardarProducto);

        if (getIntent().hasExtra(EXTRA_PRODUCTO_ID)) {
            productoId = getIntent().getIntExtra(EXTRA_PRODUCTO_ID, -1);
            cargarProducto(productoId);
        }

        btnGuardar.setOnClickListener(v -> guardar());
    }

    private void cargarProducto(int id) {
        Contenedor.get().productos().buscarPorId(id).ifPresent(p -> {
            etSku.setText(p.getSku());
            etNombre.setText(p.getNombre());
            etDescripcion.setText(p.getDescripcion());
            etUnidad.setText(p.getUnidadMedida());
            etStockMinimo.setText(String.valueOf(p.getStockMinimo()));
        });
    }

    private void guardar() {
        Producto producto = new Producto();
        producto.setId(productoId);
        producto.setSku(etSku.getText().toString());
        producto.setNombre(etNombre.getText().toString());
        producto.setDescripcion(etDescripcion.getText().toString());
        producto.setUnidadMedida(textoODefecto(etUnidad.getText().toString(), "UN"));
        producto.setStockMinimo(enteroSeguro(etStockMinimo.getText().toString()));
        producto.setActivo(true);

        Ejecutor.enSegundoPlano(this,
                () -> {
                    if (productoId == null) {
                        Contenedor.get().productos().crear(producto);
                    } else {
                        Contenedor.get().productos().actualizar(producto);
                    }
                    return true;
                },
                ok -> {
                    Toast.makeText(this, R.string.msg_guardado, Toast.LENGTH_SHORT).show();
                    finish();
                },
                error -> {
                    String mensaje = (error instanceof ValidationException || error instanceof ServiceException)
                            ? error.getMessage()
                            : getString(R.string.msg_error_guardar);
                    Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
                });
    }

    private String textoODefecto(String valor, String porDefecto) {
        return valor == null || valor.trim().isEmpty() ? porDefecto : valor.trim();
    }

    private int enteroSeguro(String valor) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
