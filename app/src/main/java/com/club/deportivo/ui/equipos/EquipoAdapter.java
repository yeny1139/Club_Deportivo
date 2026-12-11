package com.club.deportivo.ui.equipos;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.R;
import com.club.deportivo.databinding.ItemEquipoBinding;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoEquipo;
import com.club.deportivo.util.FotoUtils;

import java.util.ArrayList;
import java.util.List;

public class EquipoAdapter extends RecyclerView.Adapter<EquipoAdapter.VH> {

    public interface OnEquipoClick { void alTocar(Equipo eq); }

    private final List<Equipo> lista = new ArrayList<>();
    private final OnEquipoClick listener;

    public EquipoAdapter(OnEquipoClick listener) {
        this.listener = listener;
    }

    public void setLista(List<Equipo> nueva) {
        lista.clear();
        lista.addAll(nueva);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemEquipoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        h.bind(lista.get(position));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    class VH extends RecyclerView.ViewHolder {
        private final ItemEquipoBinding b;

        VH(ItemEquipoBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(Equipo eq) {
            Context ctx = b.getRoot().getContext();
            b.tvNombreEquipo.setText(eq.nombre);

            String del = eq.nombreDelegado != null ? eq.nombreDelegado : ("DNI: " + eq.dniDelegado);
            b.tvDelegado.setText("Delegado: " + del);

            boolean activo = eq.estado == EstadoEquipo.ACTIVO;
            b.chipEstado.setText(activo ? R.string.estado_activo : R.string.estado_inactivo);

            int colorBg = ContextCompat.getColor(ctx, activo ? R.color.rol_delegado_chip_bg : R.color.club_error_container);
            int colorTxt = ContextCompat.getColor(ctx, activo ? R.color.rol_delegado_primary : R.color.club_error);
            b.chipEstado.setChipBackgroundColor(ColorStateList.valueOf(colorBg));
            b.chipEstado.setTextColor(colorTxt);

            FotoUtils.cargar(b.ivLogo, eq.logotipoUrl, 96);

            b.getRoot().setOnClickListener(v -> listener.alTocar(eq));
        }
    }
}
