package com.club.deportivo.ui.campeonatos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.club.deportivo.R;
import com.club.deportivo.data.CampeonatoDao;
import com.club.deportivo.databinding.FragmentListaCampeonatosBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;

import java.util.List;

public class ListaCampeonatosFragment extends Fragment {

    private FragmentListaCampeonatosBinding b;
    private CampeonatoDao dao;
    private CampeonatoAdapter adapter;
    private SessionManager sesion;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentListaCampeonatosBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        dao = new CampeonatoDao(requireContext());
        sesion = new SessionManager(requireContext());

        adapter = new CampeonatoAdapter(this::alTocarCampeonato);
        b.rvCampeonatos.setAdapter(adapter);

        // Permisos para crear campeonato: Admin y Delegado
        boolean puedeCrear = sesion.esAdmin() || sesion.esDelegado();
        b.fabNuevoCampeonato.setVisibility(puedeCrear ? View.VISIBLE : View.GONE);
        b.fabNuevoCampeonato.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).navigate(R.id.formularioCampeonatoFragment);
        });

        cargar();
    }

    private void cargar() {
        AppExecutors.<List<Campeonato>>ejecutar(this, () -> dao.listar(), lista -> {
            if (b == null) return;
            boolean vacio = lista.isEmpty();
            b.tvVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
            b.rvCampeonatos.setVisibility(vacio ? View.GONE : View.VISIBLE);
            adapter.setLista(lista);
        }, e -> {
            if (b != null) b.tvVacio.setVisibility(View.VISIBLE);
        });
    }

    private void alTocarCampeonato(Campeonato c) {
        Bundle args = new Bundle();
        args.putInt("idCampeonato", c.idCampeonato);
        NavHostFragment.findNavController(this).navigate(R.id.detalleCampeonatoFragment, args);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
