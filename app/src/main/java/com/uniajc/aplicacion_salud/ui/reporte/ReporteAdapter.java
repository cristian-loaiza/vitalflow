package com.uniajc.aplicacion_salud.ui.reporte;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.uniajc.aplicacion_salud.R;
import com.uniajc.aplicacion_salud.data.model.ResultadoPrueba;
import com.uniajc.aplicacion_salud.util.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class ReporteAdapter extends RecyclerView.Adapter<ReporteAdapter.ViewHolder> {

    public interface OnResultadoDeleteListener {
        void onDelete(ResultadoPrueba resultado);
    }

    private final List<ResultadoPrueba> items = new ArrayList<>();
    private final OnResultadoDeleteListener listener;

    public ReporteAdapter(OnResultadoDeleteListener listener) {
        this.listener = listener;
    }

    public void setItems(List<ResultadoPrueba> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_resultado, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ResultadoPrueba r = items.get(position);
        holder.tvNombre.setText(r.getNombrePrueba());
        holder.tvCodigo.setText(r.getCodigoPrueba());
        holder.tvFecha.setText(DateUtils.isoToDisplay(r.getFechaIso()));
        holder.tvValor.setText(DateUtils.formatValue(r.getValor()));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(r));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNombre;
        final TextView tvCodigo;
        final TextView tvFecha;
        final TextView tvValor;
        final ImageButton btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvRepPruebaNombre);
            tvCodigo = itemView.findViewById(R.id.tvRepPruebaCodigo);
            tvFecha = itemView.findViewById(R.id.tvRepFecha);
            tvValor = itemView.findViewById(R.id.tvRepValor);
            btnDelete = itemView.findViewById(R.id.btnDeleteResultado);
        }
    }
}
