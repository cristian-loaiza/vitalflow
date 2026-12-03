package com.uniajc.aplicacion_salud.ui.pruebas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.uniajc.aplicacion_salud.R;
import com.uniajc.aplicacion_salud.data.model.PruebaSalud;

import java.util.ArrayList;
import java.util.List;

public class PruebasAdapter extends RecyclerView.Adapter<PruebasAdapter.ViewHolder> {

    public interface OnPruebaActionListener {
        void onEdit(PruebaSalud prueba);
        void onDelete(PruebaSalud prueba);
    }

    private final List<PruebaSalud> items = new ArrayList<>();
    private final OnPruebaActionListener listener;

    public PruebasAdapter(OnPruebaActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<PruebaSalud> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_prueba_salud, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PruebaSalud item = items.get(position);
        holder.tvNombre.setText(item.getNombre());
        holder.tvCodigo.setText(holder.itemView.getContext()
                .getString(R.string.pruebas_code_badge, item.getCodigo()));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(item));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNombre;
        final TextView tvCodigo;
        final ImageButton btnEdit;
        final ImageButton btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvItemPruebaNombre);
            tvCodigo = itemView.findViewById(R.id.tvItemPruebaCodigo);
            btnEdit = itemView.findViewById(R.id.btnEditPrueba);
            btnDelete = itemView.findViewById(R.id.btnDeletePrueba);
        }
    }
}
