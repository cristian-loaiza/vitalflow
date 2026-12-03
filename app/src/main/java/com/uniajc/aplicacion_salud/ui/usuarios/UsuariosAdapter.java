package com.uniajc.aplicacion_salud.ui.usuarios;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.uniajc.aplicacion_salud.R;
import com.uniajc.aplicacion_salud.data.model.Usuario;

import java.util.ArrayList;
import java.util.List;

public class UsuariosAdapter extends RecyclerView.Adapter<UsuariosAdapter.ViewHolder> {

    public interface OnUsuarioActionListener {
        void onEdit(Usuario usuario);
        void onToggleEstado(Usuario usuario);
    }

    private final List<Usuario> items = new ArrayList<>();
    private final OnUsuarioActionListener listener;

    public UsuariosAdapter(OnUsuarioActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Usuario> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_usuario, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Usuario u = items.get(position);
        holder.tvNombre.setText(u.getNombreCompleto());
        holder.tvMeta.setText("@" + u.getLogin() + "  •  " + u.getPerfil());
        holder.tvEstado.setText(u.getEstado());

        if (u.isActivo()) {
            holder.tvEstado.setBackgroundResource(R.drawable.bg_status_active);
            holder.tvEstado.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.vf_success));
        } else {
            holder.tvEstado.setBackgroundResource(R.drawable.bg_status_inactive);
            holder.tvEstado.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.vf_error));
        }

        holder.tvEstado.setOnClickListener(v -> listener.onToggleEstado(u));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(u));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNombre;
        final TextView tvEstado;
        final TextView tvMeta;
        final ImageButton btnEdit;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvItemUsrNombre);
            tvEstado = itemView.findViewById(R.id.tvItemUsrEstado);
            tvMeta = itemView.findViewById(R.id.tvItemUsrMeta);
            btnEdit = itemView.findViewById(R.id.btnEditUsuario);
        }
    }
}
