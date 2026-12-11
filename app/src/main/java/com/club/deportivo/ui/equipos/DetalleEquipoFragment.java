package com.club.deportivo.ui.equipos;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.club.deportivo.R;
import com.club.deportivo.data.EquipoDao;
import com.club.deportivo.data.PersonaDao;
import com.club.deportivo.databinding.FragmentDetalleEquipoBinding;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoEquipo;
import com.club.deportivo.model.Persona;
import com.club.deportivo.ui.personas.DetallePersonaFragment;
import com.club.deportivo.ui.personas.PersonaAdapter;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.FotoUtils;
import com.club.deportivo.util.SessionManager;

import java.util.List;

public class DetalleEquipoFragment extends Fragment {

    public static final String ARG_EQUIPO_ID = "idEquipo";

    private FragmentDetalleEquipoBinding b;
    private EquipoDao equipoDao;
    private PersonaDao personaDao;
    private SessionManager sesion;

    private int idEquipo;
    private Equipo equipo;
    private PersonaAdapter adapter;

    private static class Datos {
        Equipo equipo;
        List<Persona> jugadores;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentDetalleEquipoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        equipoDao = new EquipoDao(requireContext());
        personaDao = new PersonaDao(requireContext());
        sesion = new SessionManager(requireContext());

        idEquipo = requireArguments().getInt(ARG_EQUIPO_ID);

        b.toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        b.toolbar.setOnMenuItemClickListener(this::alElegirMenu);

        adapter = new PersonaAdapter(p -> {
            Bundle args = new Bundle();
            args.putLong(DetallePersonaFragment.ARG_PERSONA_ID, p.id);
            NavHostFragment.findNavController(this).navigate(R.id.detallePersonaFragment, args);
        });
        b.rvJugadores.setAdapter(adapter);

        // Opciones de menú según rol
        MenuItem editar = b.toolbar.getMenu().findItem(R.id.action_editar);
        MenuItem desactivar = b.toolbar.getMenu().findItem(R.id.action_desactivar);
        boolean puedeGestionar = sesion.esAdmin() || sesion.esDelegado();
        if (editar != null) editar.setVisible(puedeGestionar);
        if (desactivar != null) {
            desactivar.setVisible(sesion.esAdmin());
            desactivar.setTitle("Cambiar Estado");
        }

        cargar();
    }

    private void cargar() {
        AppExecutors.<Datos>ejecutar(this, () -> {
            Datos d = new Datos();
            d.equipo = equipoDao.obtener(idEquipo);
            d.jugadores = personaDao.listarJugadoresPorEquipo(idEquipo);
            return d;
        }, d -> {
            if (d.equipo == null) {
                Toast.makeText(requireContext(), R.string.error_no_encontrado, Toast.LENGTH_SHORT).show();
                NavHostFragment.findNavController(this).navigateUp();
                return;
            }
            equipo = d.equipo;
            mostrar(d.jugadores);
        }, e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void mostrar(List<Persona> jugadores) {
        b.tvNombreEquipo.setText(equipo.nombre);
        String del = equipo.nombreDelegado != null ? equipo.nombreDelegado : ("DNI: " + equipo.dniDelegado);
        b.tvDelegado.setText("Delegado: " + del);

        boolean activo = equipo.estado == EstadoEquipo.ACTIVO;
        b.chipEstado.setText(activo ? R.string.estado_activo : R.string.estado_inactivo);
        int colorBg = ContextCompat.getColor(requireContext(), activo ? R.color.rol_delegado_chip_bg : R.color.club_error_container);
        int colorTxt = ContextCompat.getColor(requireContext(), activo ? R.color.rol_delegado_primary : R.color.club_error);
        b.chipEstado.setChipBackgroundColor(ColorStateList.valueOf(colorBg));
        b.chipEstado.setTextColor(colorTxt);

        FotoUtils.cargar(b.ivLogo, equipo.logotipoUrl, 128);

        // Control estricto de edición: Admin o el Delegado dueño del equipo
        boolean esMiEquipo = esMiEquipo(equipo);
        MenuItem editar = b.toolbar.getMenu().findItem(R.id.action_editar);
        MenuItem desactivar = b.toolbar.getMenu().findItem(R.id.action_desactivar);
        if (editar != null) editar.setVisible(sesion.esAdmin() || esMiEquipo);
        if (desactivar != null) {
            desactivar.setVisible(sesion.esAdmin());
            desactivar.setTitle("Cambiar Estado");
        }

        boolean vacio = jugadores.isEmpty();
        b.tvVacioJugadores.setVisibility(vacio ? View.VISIBLE : View.GONE);
        b.rvJugadores.setVisibility(vacio ? View.GONE : View.VISIBLE);
        adapter.setLista(jugadores);
    }

    private boolean esMiEquipo(Equipo eq) {
        if (eq == null || eq.dniDelegado == null) return false;
        if (sesion.esAdmin()) return true;
        if (!sesion.esDelegado()) return false;
        com.club.deportivo.data.UsuarioDao usuarioDao = new com.club.deportivo.data.UsuarioDao(requireContext());
        com.club.deportivo.model.Usuario u = usuarioDao.obtener(sesion.getUsuarioId());
        if (u != null && u.personaId != null) {
            Persona p = personaDao.obtener(u.personaId);
            return p != null && eq.dniDelegado.equals(p.dni);
        }
        return false;
    }

    private boolean alElegirMenu(MenuItem item) {
        if (equipo == null) return false;
        if (item.getItemId() == R.id.action_editar) {
            Bundle args = new Bundle();
            args.putInt(FormularioEquipoFragment.ARG_EQUIPO_ID, idEquipo);
            NavHostFragment.findNavController(this).navigate(R.id.formularioEquipoFragment, args);
            return true;
        }
        if (item.getItemId() == R.id.action_desactivar) {
            EstadoEquipo nuevoEstado = equipo.estado == EstadoEquipo.ACTIVO ? EstadoEquipo.INACTIVO : EstadoEquipo.ACTIVO;
            equipo.estado = nuevoEstado;
            AppExecutors.ejecutar(this, () -> {
                equipoDao.actualizar(equipo);
                return true;
            }, ok -> cargar(), e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
            return true;
        }
        return false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
