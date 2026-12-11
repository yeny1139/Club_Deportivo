package com.club.deportivo.ui.campeonatos;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.R;
import com.club.deportivo.databinding.ItemCampeonatoBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.EstadoCampeonato;

import java.util.ArrayList;
import java.util.List;

public class CampeonatoAdapter extends RecyclerView.Adapter<CampeonatoAdapter.VH> {

    public interface OnCampeonatoClick { void alTocar(Campeonato c); }

    private final List<Campeonato> lista = new ArrayList<>();
    private final OnCampeonatoClick listener;

    public CampeonatoAdapter(OnCampeonatoClick listener) {
        this.listener = listener;
    }

    public void setLista(List<Campeonato> nueva) {
        lista.clear();
        lista.addAll(nueva);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemCampeonatoBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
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
        private final ItemCampeonatoBinding b;

        VH(ItemCampeonatoBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(Campeonato c) {
            Context ctx = b.getRoot().getContext();
            b.tvDenominacion.setText(c.denominacion);
            b.tvTemporadaAnio.setText(ctx.getString(R.string.usuario_detalle, c.temporada, String.valueOf(c.anio)));
            b.tvFechas.setText("Inicio: " + c.fechaInicio + " · Fin: " + c.fechaFin);
            b.tvPuntos.setText("Vic: " + c.puntosVictoria + " pts | Emp: " + c.puntosEmpate + " pt");

            EstadoCampeonato estado = c.estado != null ? c.estado : EstadoCampeonato.PROGRAMADO;
            b.chipEstado.setText(estado.name());

            int colorBg;
            int colorTxt;
            switch (estado) {
                case EN_CURSO:
                    colorBg = ContextCompat.getColor(ctx, R.color.rol_delegado_chip_bg);
                    colorTxt = ContextCompat.getColor(ctx, R.color.rol_delegado_primary);
                    break;
                case FINALIZADO:
                    colorBg = ContextCompat.getColor(ctx, R.color.club_surface_variant);
                    colorTxt = ContextCompat.getColor(ctx, R.color.club_on_surface_variant);
                    break;
                case CANCELADO:
                    colorBg = ContextCompat.getColor(ctx, R.color.club_error_container);
                    colorTxt = ContextCompat.getColor(ctx, R.color.club_error);
                    break;
                default: // PROGRAMADO
                    colorBg = ContextCompat.getColor(ctx, R.color.rol_admin_chip_bg);
                    colorTxt = ContextCompat.getColor(ctx, R.color.rol_admin_primary);
                    break;
            }
            b.chipEstado.setChipBackgroundColor(ColorStateList.valueOf(colorBg));
            b.chipEstado.setTextColor(colorTxt);

            b.getRoot().setOnClickListener(v -> listener.alTocar(c));
        }
    }
}
