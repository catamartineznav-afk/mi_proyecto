package cl.logitrack.inventario.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import cl.logitrack.inventario.R;
import cl.logitrack.inventario.model.Ubicacion;

/**
 * Adaptador de {@link RecyclerView} para la lista de ubicaciones (RF-01).
 */
public class UbicacionAdapter extends RecyclerView.Adapter<UbicacionAdapter.UbicacionViewHolder> {

    private final List<Ubicacion> ubicaciones = new ArrayList<>();

    public void actualizar(List<Ubicacion> nuevas) {
        ubicaciones.clear();
        ubicaciones.addAll(nuevas);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UbicacionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto, parent, false);
        return new UbicacionViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull UbicacionViewHolder holder, int position) {
        Ubicacion u = ubicaciones.get(position);
        holder.tvNombre.setText(u.getCodigo());
        holder.tvDetalle.setText(holder.itemView.getContext()
                .getString(R.string.ubicacion_detalle, u.getZona(), u.getCapacidad()));
    }

    @Override
    public int getItemCount() {
        return ubicaciones.size();
    }

    static class UbicacionViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNombre;
        final TextView tvDetalle;

        UbicacionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvDetalle = itemView.findViewById(R.id.tvDetalle);
        }
    }
}
