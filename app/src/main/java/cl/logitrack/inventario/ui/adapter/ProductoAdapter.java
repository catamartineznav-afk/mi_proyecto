package cl.logitrack.inventario.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import cl.logitrack.inventario.R;
import cl.logitrack.inventario.model.Producto;

/**
 * Adaptador de {@link RecyclerView} para mostrar la lista de productos (RF-01).
 */
public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    private final List<Producto> productos = new ArrayList<>();
    private final Consumer<Producto> alSeleccionar;

    public ProductoAdapter(Consumer<Producto> alSeleccionar) {
        this.alSeleccionar = alSeleccionar;
    }

    public void actualizar(List<Producto> nuevos) {
        productos.clear();
        productos.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto p = productos.get(position);
        holder.tvNombre.setText(p.getNombre());
        holder.tvDetalle.setText(holder.itemView.getContext()
                .getString(R.string.producto_detalle, p.getSku(), p.getUnidadMedida(), p.getStockMinimo()));
        holder.itemView.setOnClickListener(v -> alSeleccionar.accept(p));
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNombre;
        final TextView tvDetalle;

        ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvDetalle = itemView.findViewById(R.id.tvDetalle);
        }
    }
}
