package cl.logitrack.android.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import cl.logitrack.android.R;
import cl.logitrack.android.data.ConexionLogiTrack;
import cl.logitrack.core.model.Producto;

/**
 * Formulario de captura de productos (RF-01). Valida y persiste a través del
 * core; los mensajes de error provienen de las excepciones de dominio
 * (campos incompletos, SKU duplicado, ubicación inexistente).
 */
public class ProductoFormActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_producto_form);

        EditText etSku = findViewById(R.id.etSku);
        EditText etNombre = findViewById(R.id.etNombre);
        EditText etDescripcion = findViewById(R.id.etDescripcion);
        EditText etStock = findViewById(R.id.etStock);
        EditText etUbicacionId = findViewById(R.id.etUbicacionId);
        Button btnGuardar = findViewById(R.id.btnGuardar);

        ConexionLogiTrack app = ConexionLogiTrack.get();

        btnGuardar.setOnClickListener(v -> {
            String sku = etSku.getText().toString().trim();
            String nombre = etNombre.getText().toString().trim();
            String descripcion = etDescripcion.getText().toString().trim();
            int stock = parseEntero(etStock.getText().toString());
            Integer ubicacionId = parseEnteroNullable(etUbicacionId.getText().toString());

            app.ejecutor().execute(() -> {
                try {
                    Producto creado = app.productos().registrar(
                        new Producto(sku, nombre, descripcion, stock, ubicacionId));
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Producto guardado (id=" + creado.getId() + ")",
                            Toast.LENGTH_LONG).show();
                        finish();
                    });
                } catch (Exception e) {
                    // Captura ValidationException/DuplicadoException/NoEncontradoException
                    runOnUiThread(() -> Toast.makeText(this, e.getMessage(),
                        Toast.LENGTH_LONG).show());
                }
            });
        });
    }

    private int parseEntero(String s) {
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return -1; }
    }

    private Integer parseEnteroNullable(String s) {
        try { return Integer.valueOf(s.trim()); } catch (NumberFormatException e) { return null; }
    }
}
