package cl.logitrack.inventario.ui.producto;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import cl.logitrack.inventario.R;
import cl.logitrack.inventario.ui.Contenedor;
import cl.logitrack.inventario.ui.adapter.ProductoAdapter;
import cl.logitrack.inventario.ui.util.Ejecutor;

/**
 * Lista de productos (RF-01). Permite ver, crear y editar productos.
 */
public class ProductoListActivity extends AppCompatActivity {

    private ProductoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_producto_list);

        RecyclerView rv = findViewById(R.id.rvProductos);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductoAdapter(this::abrirFormularioEdicion);
        rv.setAdapter(adapter);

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
        Ejecutor.enSegundoPlano(this,
                () -> Contenedor.get().productos().listar(),
                lista -> adapter.actualizar(lista),
                error -> Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void abrirFormularioEdicion(cl.logitrack.inventario.model.Producto producto) {
        Intent intent = new Intent(this, ProductoFormActivity.class);
        intent.putExtra(ProductoFormActivity.EXTRA_PRODUCTO_ID, producto.getId());
        startActivity(intent);
    }
}
