package cl.logitrack.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import cl.logitrack.android.R;
import cl.logitrack.android.data.ConexionLogiTrack;
import cl.logitrack.core.model.Producto;

import java.util.ArrayList;
import java.util.List;

/**
 * Listado y consulta de productos (RF-01). Muestra el inventario en un
 * componente gráfico ListView y permite abrir el formulario de alta.
 */
public class ProductoListActivity extends AppCompatActivity {

    private ArrayAdapter<String> adapter;
    private final List<String> items = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_producto_list);

        ListView lista = findViewById(R.id.listaProductos);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        lista.setAdapter(adapter);

        Button btnNuevo = findViewById(R.id.btnNuevoProducto);
        btnNuevo.setOnClickListener(v ->
            startActivity(new Intent(this, ProductoFormActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargar();
    }

    private void cargar() {
        ConexionLogiTrack app = ConexionLogiTrack.get();
        app.ejecutor().execute(() -> {
            try {
                List<Producto> productos = app.productos().listar();
                runOnUiThread(() -> {
                    items.clear();
                    for (Producto p : productos) {
                        items.add(p.getSku() + "  ·  " + p.getNombre()
                            + "  ·  stock " + p.getStock());
                    }
                    adapter.notifyDataSetChanged();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                    "Error al cargar: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }
}
