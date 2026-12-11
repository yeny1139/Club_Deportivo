package com.club.deportivo.ui.campeonatos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.club.deportivo.R;
import com.club.deportivo.data.CampeonatoDao;
import com.club.deportivo.data.EquipoDao;
import com.club.deportivo.data.InscripcionEquipoDao;
import com.club.deportivo.databinding.FragmentDetalleCampeonatoBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoCampeonato;
import com.club.deportivo.model.InscripcionEquipo;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class DetalleCampeonatoFragment extends Fragment {

    public static final String ARG_CAMPEONATO_ID = "idCampeonato";

    private FragmentDetalleCampeonatoBinding b;
    private CampeonatoDao campeonatoDao;
    private EquipoDao equipoDao;
    private InscripcionEquipoDao inscripcionDao;
    private SessionManager sesion;

    private int idCampeonato;
    private Campeonato campeonato;
    private InscripcionAdapter adapter;

    private static class Datos {
        Campeonato campeonato;
        List<InscripcionEquipo> inscripciones;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentDetalleCampeonatoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        campeonatoDao = new CampeonatoDao(requireContext());
        equipoDao = new EquipoDao(requireContext());
        inscripcionDao = new InscripcionEquipoDao(requireContext());
        sesion = new SessionManager(requireContext());

        idCampeonato = requireArguments().getInt(ARG_CAMPEONATO_ID);

        b.toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        b.toolbar.setOnMenuItemClickListener(this::alElegirMenu);

        adapter = new InscripcionAdapter(this::confirmarCancelarInscripcion);
        boolean puedeGestionar = sesion.esAdmin() || sesion.esDelegado();
        adapter.setPuedeCancelar(puedeGestionar);
        b.rvInscripciones.setAdapter(adapter);

        b.btnInscribirEquipo.setVisibility(puedeGestionar ? View.VISIBLE : View.GONE);
        b.btnInscribirEquipo.setOnClickListener(v -> mostrarDialogoInscribir());

        cargar();
    }

    private boolean alElegirMenu(MenuItem item) {
        if (campeonato == null) return false;
        if (item.getItemId() == R.id.action_editar) {
            Bundle args = new Bundle();
            args.putInt(FormularioCampeonatoFragment.ARG_CAMPEONATO_ID, idCampeonato);
            NavHostFragment.findNavController(this).navigate(R.id.formularioCampeonatoFragment, args);
            return true;
        }
        if (item.getItemId() == R.id.action_desactivar) {
            confirmarCambiarEstado();
            return true;
        }
        return false;
    }

    private void confirmarCambiarEstado() {
        String[] opciones = new String[]{"EN_CURSO", "FINALIZADO", "CANCELADO", "PROGRAMADO"};
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle("Cambiar Estado del Campeonato")
                .setItems(opciones, (dialog, which) -> {
                    EstadoCampeonato nuevoEstado = EstadoCampeonato.desdeBd(opciones[which]);
                    AppExecutors.ejecutar(this, () -> {
                        campeonatoDao.cambiarEstado(idCampeonato, nuevoEstado);
                        return true;
                    }, ok -> cargar(), e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void cargar() {
        AppExecutors.<Datos>ejecutar(this, () -> {
            Datos d = new Datos();
            d.campeonato = campeonatoDao.obtener(idCampeonato);
            d.inscripciones = inscripcionDao.listarPorCampeonato(idCampeonato);
            return d;
        }, d -> {
            if (d.campeonato == null) {
                Toast.makeText(requireContext(), R.string.error_no_encontrado, Toast.LENGTH_SHORT).show();
                NavHostFragment.findNavController(this).navigateUp();
                return;
            }
            campeonato = d.campeonato;
            mostrar(d.inscripciones);
        }, e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void mostrar(List<InscripcionEquipo> inscripciones) {
        b.tvDenominacion.setText(campeonato.denominacion);
        b.tvTemporadaAnio.setText(campeonato.temporada + " · " + campeonato.anio);
        b.tvFechas.setText("Del " + campeonato.fechaInicio + " al " + campeonato.fechaFin);
        b.chipEstado.setText(campeonato.estado != null ? campeonato.estado.name() : "PROGRAMADO");

        boolean vacio = inscripciones.isEmpty();
        b.tvVacioInscripciones.setVisibility(vacio ? View.VISIBLE : View.GONE);
        b.rvInscripciones.setVisibility(vacio ? View.GONE : View.VISIBLE);
        adapter.setLista(inscripciones);
    }

    private void mostrarDialogoInscribir() {
        AppExecutors.<List<Equipo>>ejecutar(this, () -> equipoDao.listarActivos(), equiposActivos -> {
            if (equiposActivos.isEmpty()) {
                Toast.makeText(requireContext(), "No hay equipos activos disponibles para inscribir", Toast.LENGTH_LONG).show();
                return;
            }
            List<String> nombres = new ArrayList<>();
            for (Equipo eq : equiposActivos) {
                nombres.add(eq.nombre);
            }
            String[] items = nombres.toArray(new String[0]);

            new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.btn_inscribir_equipo)
                    .setItems(items, (dialog, which) -> {
                        Equipo seleccionado = equiposActivos.get(which);
                        inscribirEquipo(seleccionado);
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        }, e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void inscribirEquipo(Equipo eq) {
        long usuarioId = sesion.getUsuarioId();
        AppExecutors.ejecutar(this, () -> {
            if (inscripcionDao.existeInscripcion(idCampeonato, eq.idEquipo)) {
                return false;
            }
            InscripcionEquipo ie = new InscripcionEquipo();
            ie.idCampeonato = idCampeonato;
            ie.idEquipo = eq.idEquipo;
            ie.fechaInscripcion = java.time.LocalDate.now().toString();
            ie.registradoPor = usuarioId;
            inscripcionDao.inscribir(ie);
            return true;
        }, ok -> {
            if (!ok) {
                Toast.makeText(requireContext(), R.string.error_ya_inscrito, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), R.string.guardado_ok, Toast.LENGTH_SHORT).show();
                cargar();
            }
        }, e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void confirmarCancelarInscripcion(InscripcionEquipo ie) {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle("Cancelar Inscripción")
                .setMessage(getString(R.string.confirmar_cancelar_inscripcion, ie.nombreEquipo))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    AppExecutors.ejecutar(this, () -> {
                        inscripcionDao.cancelarInscripcion(ie.idCampeonato, ie.idEquipo);
                        return true;
                    }, ok -> cargar(), e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
