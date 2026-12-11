package com.club.deportivo.ui.campeonatos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.club.deportivo.R;
import com.club.deportivo.data.CampeonatoDao;
import com.club.deportivo.databinding.FragmentFormularioCampeonatoBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.EstadoCampeonato;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.FechaUtils;
import com.google.android.material.datepicker.MaterialDatePicker;

public class FormularioCampeonatoFragment extends Fragment {

    public static final String ARG_CAMPEONATO_ID = "idCampeonato";

    private FragmentFormularioCampeonatoBinding b;
    private CampeonatoDao dao;
    private int idCampeonato = 0;
    private Campeonato original;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentFormularioCampeonatoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        com.club.deportivo.util.SessionManager sesion = new com.club.deportivo.util.SessionManager(requireContext());
        if (!sesion.esAdmin()) {
            Toast.makeText(requireContext(), "Solo el Administrador puede crear o editar campeonatos", Toast.LENGTH_SHORT).show();
            NavHostFragment.findNavController(this).navigateUp();
            return;
        }

        dao = new CampeonatoDao(requireContext());
        if (getArguments() != null) {
            idCampeonato = getArguments().getInt(ARG_CAMPEONATO_ID, 0);
        }

        b.toolbar.setTitle(idCampeonato == 0 ? R.string.campeonato_nuevo : R.string.campeonato_editar);
        b.toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        b.etFechaInicio.setOnClickListener(v -> elegirFecha(true));
        b.etFechaFin.setOnClickListener(v -> elegirFecha(false));
        b.btnGuardar.setOnClickListener(v -> guardar());

        if (idCampeonato != 0) {
            cargar();
        }
    }

    private void cargar() {
        AppExecutors.<Campeonato>ejecutar(this, () -> dao.obtener(idCampeonato), c -> {
            if (c == null) {
                Toast.makeText(requireContext(), R.string.error_no_encontrado, Toast.LENGTH_SHORT).show();
                NavHostFragment.findNavController(this).navigateUp();
                return;
            }
            original = c;
            b.etDenominacion.setText(c.denominacion);
            b.etTemporada.setText(c.temporada);
            b.etAnio.setText(String.valueOf(c.anio));
            b.etFechaInicio.setText(c.fechaInicio);
            b.etFechaFin.setText(c.fechaFin);
            b.etPuntosVictoria.setText(String.valueOf(c.puntosVictoria));
            b.etPuntosEmpate.setText(String.valueOf(c.puntosEmpate));

            if (c.estado != null) {
                switch (c.estado) {
                    case EN_CURSO: b.chipsEstadoCampeonato.check(R.id.chipEstadoEnCurso); break;
                    case FINALIZADO: b.chipsEstadoCampeonato.check(R.id.chipEstadoFinalizado); break;
                    case CANCELADO: b.chipsEstadoCampeonato.check(R.id.chipEstadoCancelado); break;
                    default: b.chipsEstadoCampeonato.check(R.id.chipEstadoProgramado); break;
                }
            }
        }, e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void elegirFecha(boolean esInicio) {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(esInicio ? "Fecha de Inicio" : "Fecha de Fin")
                .build();
        picker.addOnPositiveButtonClickListener(millis -> {
            if (millis != null && b != null) {
                String fechaIso = FechaUtils.desdeMillisUtc(millis);
                if (esInicio) b.etFechaInicio.setText(fechaIso);
                else b.etFechaFin.setText(fechaIso);
            }
        });
        picker.show(getChildFragmentManager(), "fecha_picker");
    }

    private void guardar() {
        String denom = texto(b.etDenominacion.getText());
        String temp = texto(b.etTemporada.getText());
        String anioStr = texto(b.etAnio.getText());
        String inicio = texto(b.etFechaInicio.getText());
        String fin = texto(b.etFechaFin.getText());
        String vicStr = texto(b.etPuntosVictoria.getText());
        String empStr = texto(b.etPuntosEmpate.getText());

        if (denom.isEmpty() || temp.isEmpty() || anioStr.isEmpty() || inicio.isEmpty() || fin.isEmpty()) {
            Toast.makeText(requireContext(), R.string.error_requerido, Toast.LENGTH_SHORT).show();
            return;
        }

        int anio = Integer.parseInt(anioStr);
        int vic = vicStr.isEmpty() ? 3 : Integer.parseInt(vicStr);
        int emp = empStr.isEmpty() ? 1 : Integer.parseInt(empStr);

        EstadoCampeonato estado = EstadoCampeonato.PROGRAMADO;
        int checkedChip = b.chipsEstadoCampeonato.getCheckedChipId();
        if (checkedChip == R.id.chipEstadoEnCurso) estado = EstadoCampeonato.EN_CURSO;
        else if (checkedChip == R.id.chipEstadoFinalizado) estado = EstadoCampeonato.FINALIZADO;
        else if (checkedChip == R.id.chipEstadoCancelado) estado = EstadoCampeonato.CANCELADO;

        Campeonato c = original != null ? original : new Campeonato();
        c.denominacion = denom;
        c.temporada = temp;
        c.anio = anio;
        c.fechaInicio = inicio;
        c.fechaFin = fin;
        c.puntosVictoria = vic;
        c.puntosEmpate = emp;
        c.estado = estado;

        b.btnGuardar.setEnabled(false);
        AppExecutors.ejecutar(this, () -> {
            if (c.idCampeonato == 0) {
                c.idCampeonato = (int) dao.insertar(c);
            } else {
                dao.actualizar(c);
            }
            return true;
        }, ok -> {
            Toast.makeText(requireContext(), R.string.guardado_ok, Toast.LENGTH_SHORT).show();
            NavHostFragment.findNavController(this).navigateUp();
        }, e -> {
            b.btnGuardar.setEnabled(true);
            Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show();
        });
    }

    private static String texto(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
