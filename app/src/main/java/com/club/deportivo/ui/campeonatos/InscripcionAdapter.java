package com.club.deportivo.ui.campeonatos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.databinding.ItemInscripcionBinding;
import com.club.deportivo.model.InscripcionEquipo;
import com.club.deportivo.util.FotoUtils;

import java.util.ArrayList;
import java.util.List;

public class InscripcionAdapter extends RecyclerView.Adapter<InscripcionAdapter.VH> {

    public interface OnCancelarInscripcionClick { void alCancelar(InscripcionEquipo ie); }
    public interface CanCancelChecker { boolean puedeCancelar(InscripcionEquipo ie); }

    private final List<InscripcionEquipo> lista = new ArrayList<>();
    private final OnCancelarInscripcionClick listener;
    private boolean puedeCancelar = true;
    private CanCancelChecker checker;

    public InscripcionAdapter(OnCancelarInscripcionClick listener) {
        this.listener = listener;
    }

    public void setPuedeCancelar(boolean puede) {
        this.puedeCancelar = puede;
    }

    public void setCanCancelChecker(CanCancelChecker checker) {
        this.checker = checker;
    }

    public void setLista(List<InscripcionEquipo> nueva) {
        lista.clear();
        lista.addAll(nueva);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemInscripcionBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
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
        private final ItemInscripcionBinding b;

        VH(ItemInscripcionBinding b) {
            super(b.getRoot());
            this.b = b;
        }

        void bind(InscripcionEquipo ie) {
            Context ctx = b.getRoot().getContext();
            b.tvNombreEquipo.setText(ie.nombreEquipo != null ? ie.nombreEquipo : "Equipo " + ie.idEquipo);

            String usr = ie.usuarioRegistroEmail != null ? ie.usuarioRegistroEmail : String.valueOf(ie.registradoPor);
            b.tvDetalleInscripcion.setText("Inscrito: " + ie.fechaInscripcion + " · Por: " + usr);

            FotoUtils.cargar(b.ivLogo, ie.logotipoEquipo, 80);

            boolean puede = checker != null ? checker.puedeCancelar(ie) : puedeCancelar;
            b.btnCancelarInscripcion.setVisibility(puede ? View.VISIBLE : View.GONE);
            b.btnCancelarInscripcion.setOnClickListener(v -> listener.alCancelar(ie));
        }
    }
}
