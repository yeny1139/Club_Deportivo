package com.club.deportivo.ui.equipos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.club.deportivo.R;
import com.club.deportivo.data.EquipoDao;
import com.club.deportivo.databinding.FragmentListaEquiposBinding;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;

import java.util.List;

public class ListaEquiposFragment extends Fragment {

    private FragmentListaEquiposBinding b;
    private EquipoDao dao;
    private EquipoAdapter adapter;
    private SessionManager sesion;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentListaEquiposBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        dao = new EquipoDao(requireContext());
        sesion = new SessionManager(requireContext());

        adapter = new EquipoAdapter(this::alTocarEquipo);
        b.rvEquipos.setAdapter(adapter);

        boolean puedeCrear = sesion.esAdmin() || sesion.esDelegado();
        b.fabNuevoEquipo.setVisibility(puedeCrear ? View.VISIBLE : View.GONE);
        b.fabNuevoEquipo.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).navigate(R.id.formularioEquipoFragment);
        });

        cargar();
    }

    private void cargar() {
        AppExecutors.<List<Equipo>>ejecutar(this, () -> dao.listar(), lista -> {
            if (b == null) return;
            boolean vacio = lista.isEmpty();
            b.tvVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
            b.rvEquipos.setVisibility(vacio ? View.GONE : View.VISIBLE);
            adapter.setLista(lista);
        }, e -> {
            if (b != null) b.tvVacio.setVisibility(View.VISIBLE);
        });
    }

    private void alTocarEquipo(Equipo eq) {
        if (!sesion.esAdmin() && !sesion.esDelegado()) return;
        Bundle args = new Bundle();
        args.putInt("idEquipo", eq.idEquipo);
        NavHostFragment.findNavController(this).navigate(R.id.formularioEquipoFragment, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
