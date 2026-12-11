package com.club.deportivo.ui.equipos;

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
import com.club.deportivo.data.EquipoDao;
import com.club.deportivo.data.PersonaDao;
import com.club.deportivo.databinding.FragmentFormularioEquipoBinding;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoEquipo;
import com.club.deportivo.model.FiltroPersonas;
import com.club.deportivo.model.Persona;
import com.club.deportivo.util.AppExecutors;

import java.util.ArrayList;
import java.util.List;

public class FormularioEquipoFragment extends Fragment {

    public static final String ARG_EQUIPO_ID = "idEquipo";

    private FragmentFormularioEquipoBinding b;
    private EquipoDao equipoDao;
    private PersonaDao personaDao;
    private com.club.deportivo.util.SessionManager sesion;
    private int idEquipo = 0;
    private Equipo original;
    private Persona delegadoSeleccionado;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentFormularioEquipoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        equipoDao = new EquipoDao(requireContext());
        personaDao = new PersonaDao(requireContext());
        sesion = new com.club.deportivo.util.SessionManager(requireContext());

        if (getArguments() != null) {
            idEquipo = getArguments().getInt(ARG_EQUIPO_ID, 0);
        }

        b.toolbar.setTitle(idEquipo == 0 ? R.string.equipo_nuevo : R.string.equipo_editar);
        b.toolbar.setNavigationOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        boolean esDelegadoSolo = sesion.esDelegado() && !sesion.esAdmin();
        if (esDelegadoSolo) {
            b.etDelegado.setEnabled(false);
            b.swEstadoEquipo.setEnabled(false);
        } else {
            b.etDelegado.setOnClickListener(v -> elegirDelegado());
        }
        b.btnGuardar.setOnClickListener(v -> guardar());

        if (idEquipo != 0) {
            cargar();
        } else if (esDelegadoSolo) {
            // Asignar automáticamente la persona del delegado en sesión
            AppExecutors.<Persona>ejecutar(this, () -> {
                com.club.deportivo.data.UsuarioDao uDao = new com.club.deportivo.data.UsuarioDao(requireContext());
                com.club.deportivo.model.Usuario u = uDao.obtener(sesion.getUsuarioId());
                if (u != null && u.personaId != null) {
                    return personaDao.obtener(u.personaId);
                }
                return null;
            }, p -> {
                if (p != null) {
                    delegadoSeleccionado = p;
                    b.etDelegado.setText(p.nombreCompleto() + " (" + p.dni + ")");
                }
            }, null);
        }
    }

    private void cargar() {
        boolean esDelegadoSolo = sesion.esDelegado() && !sesion.esAdmin();
        AppExecutors.<Equipo>ejecutar(this, () -> equipoDao.obtener(idEquipo), eq -> {
            if (eq == null) {
                Toast.makeText(requireContext(), R.string.error_no_encontrado, Toast.LENGTH_SHORT).show();
                NavHostFragment.findNavController(this).navigateUp();
                return;
            }
            original = eq;
            b.etNombre.setText(eq.nombre);
            b.etLogotipo.setText(eq.logotipoUrl);
            b.swEstadoEquipo.setChecked(eq.estado == EstadoEquipo.ACTIVO);

            if (eq.dniDelegado != null) {
                AppExecutors.<Persona>ejecutar(this, () -> {
                    FiltroPersonas f = new FiltroPersonas();
                    f.texto = eq.dniDelegado;
                    List<Persona> pList = personaDao.listar(f);
                    return pList.isEmpty() ? null : pList.get(0);
                }, p -> {
                    if (p != null) {
                        delegadoSeleccionado = p;
                        b.etDelegado.setText(p.nombreCompleto() + " (" + p.dni + ")");

                        // Verificar si un delegado está intentando editar un equipo que NO es suyo
                        if (esDelegadoSolo) {
                            com.club.deportivo.data.UsuarioDao uDao = new com.club.deportivo.data.UsuarioDao(requireContext());
                            com.club.deportivo.model.Usuario u = uDao.obtener(sesion.getUsuarioId());
                            if (u != null && u.personaId != null) {
                                Persona miPersona = personaDao.obtener(u.personaId);
                                if (miPersona == null || !eq.dniDelegado.equals(miPersona.dni)) {
                                    Toast.makeText(requireContext(), "Solo puedes editar tu propio equipo", Toast.LENGTH_LONG).show();
                                    NavHostFragment.findNavController(this).navigateUp();
                                }
                            }
                        }
                    }
                }, null);
            }
        }, e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void elegirDelegado() {
        AppExecutors.<List<Persona>>ejecutar(this, () -> {
            FiltroPersonas f = new FiltroPersonas();
            f.tipo = FiltroPersonas.TIPO_DELEGADOS;
            f.activos = true;
            f.inactivos = false;
            return personaDao.listar(f);
        }, delegados -> {
            if (delegados.isEmpty()) {
                Toast.makeText(requireContext(), "No hay delegados registrados en el club", Toast.LENGTH_LONG).show();
                return;
            }
            List<String> opciones = new ArrayList<>();
            for (Persona p : delegados) {
                opciones.add(p.nombreCompleto() + " (" + p.dni + ")");
            }
            String[] items = opciones.toArray(new String[0]);

            new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.lbl_delegado_equipo)
                    .setItems(items, (dialog, which) -> {
                        delegadoSeleccionado = delegados.get(which);
                        b.etDelegado.setText(delegadoSeleccionado.nombreCompleto() + " (" + delegadoSeleccionado.dni + ")");
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        }, e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void guardar() {
        String nombre = texto(b.etNombre.getText());
        String logo = texto(b.etLogotipo.getText());

        if (nombre.isEmpty()) {
            b.tilNombre.setError(getString(R.string.error_requerido));
            return;
        }
        if (delegadoSeleccionado == null) {
            Toast.makeText(requireContext(), R.string.error_delegado_requerido, Toast.LENGTH_SHORT).show();
            return;
        }

        boolean activo = b.swEstadoEquipo.isChecked();
        Equipo eq = original != null ? original : new Equipo();
        eq.nombre = nombre;
        eq.logotipoUrl = logo;
        eq.dniDelegado = delegadoSeleccionado.dni;
        eq.estado = activo ? EstadoEquipo.ACTIVO : EstadoEquipo.INACTIVO;

        b.btnGuardar.setEnabled(false);
        AppExecutors.<Integer>ejecutar(this, () -> {
            if (equipoDao.existeNombre(eq.nombre, eq.idEquipo)) {
                return 1; // Nombre duplicado
            }
            if (equipoDao.existeDelegado(eq.dniDelegado, eq.idEquipo)) {
                return 2; // Delegado ya tiene equipo
            }
            if (eq.idEquipo == 0) {
                eq.idEquipo = (int) equipoDao.insertar(eq);
            } else {
                equipoDao.actualizar(eq);
            }
            return 0; // Exito
        }, res -> {
            b.btnGuardar.setEnabled(true);
            if (res == 1) {
                b.tilNombre.setError(getString(R.string.error_equipo_existente));
            } else if (res == 2) {
                Toast.makeText(requireContext(), R.string.error_delegado_ocupado, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(requireContext(), R.string.guardado_ok, Toast.LENGTH_SHORT).show();
                NavHostFragment.findNavController(this).navigateUp();
            }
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
