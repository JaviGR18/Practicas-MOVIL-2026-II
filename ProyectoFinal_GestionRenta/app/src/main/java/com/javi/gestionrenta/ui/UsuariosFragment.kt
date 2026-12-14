package com.javi.gestionrenta.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.javi.gestionrenta.data.Casa
import com.javi.gestionrenta.data.Departamento
import com.javi.gestionrenta.data.Roles
import com.javi.gestionrenta.data.Usuario
import com.javi.gestionrenta.databinding.DialogUsuarioBinding
import com.javi.gestionrenta.databinding.FragmentListaBinding
import com.javi.gestionrenta.util.alSeleccionar
import com.javi.gestionrenta.util.llenar
import com.javi.gestionrenta.util.toast
import com.javi.gestionrenta.viewmodel.CasasViewModel

/** Administrador: alta y asignación de encargados e inquilinos (Flujo 6, parte B). */
class UsuariosFragment : Fragment() {
    private var _b: FragmentListaBinding? = null
    private val b get() = _b!!
    private val vm: CasasViewModel by activityViewModels()
    private val adapter = FilaAdapter()

    private var casas = listOf<Casa>()
    private var deptos = listOf<Departamento>()
    private var usuarios = listOf<Usuario>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentListaBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.rvLista.layoutManager = LinearLayoutManager(requireContext())
        b.rvLista.adapter = adapter
        b.fabAgregar.text = "Asignar usuario"
        b.fabAgregar.setOnClickListener { dialogoUsuario() }

        vm.casas.observe(viewLifecycleOwner) { casas = it; refrescar() }
        vm.deptos.observe(viewLifecycleOwner) { deptos = it; refrescar() }
        vm.usuarios.observe(viewLifecycleOwner) { usuarios = it; refrescar() }
        vm.mensaje.observe(viewLifecycleOwner) {
            if (it != null) {
                toast(it)
                vm.mensajeMostrado()
            }
        }
    }

    private fun refrescar() {
        val filas = usuarios.sortedBy { it.nombre }.map { u ->
            val lugar = when {
                u.rol == Roles.ADMIN -> "Administrador"
                u.deptoId != null -> Etiquetas.depto(u.deptoId!!, casas, deptos)
                u.casaId != null -> Etiquetas.casa(u.casaId!!, casas)
                else -> ""
            }
            Fila(
                titulo = "${u.nombre} (${u.rol.lowercase()})",
                subtitulo = u.correo,
                detalle = lugar
            )
        }
        adapter.submit(filas)
        b.tvVacio.text = "Sin usuarios"
        b.tvVacio.visibility = if (filas.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun dialogoUsuario() {
        if (casas.isEmpty()) {
            toast("Primero registra una casa")
            return
        }
        val d = DialogUsuarioBinding.inflate(layoutInflater)
        d.spRol.llenar(listOf("Encargado", "Inquilino"))
        val sel = SelectorCasaDepto(d.spCasa, d.spDepto, casas, deptos)
        d.spRol.alSeleccionar { pos ->
            val esInquilino = pos == 1
            d.tvDeptoLabel.visibility = if (esInquilino) View.VISIBLE else View.GONE
            d.spDepto.visibility = if (esInquilino) View.VISIBLE else View.GONE
        }
        val dlg = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Registrar usuario (cuenta de Google)")
            .setView(d.root)
            .setPositiveButton("Registrar", null)
            .setNegativeButton("Cancelar", null)
            .show()
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val nombre = d.etNombre.text.toString().trim()
            val correo = d.etCorreo.text.toString().trim()
            val esInquilino = d.spRol.selectedItemPosition == 1
            val casa = sel.casa
            val depto = sel.depto
            if (nombre.isEmpty() || correo.isEmpty()) {
                toast("Escribe nombre y correo")
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                toast("Escribe un correo de Google válido")
            } else if (casa == null) {
                toast("Elige una casa")
            } else if (esInquilino && depto == null) {
                toast("Elige el departamento del inquilino")
            } else {
                val rol = if (esInquilino) Roles.INQUILINO else Roles.ENCARGADO
                vm.asignarUsuario(nombre, correo, rol, casa.id, if (esInquilino) depto?.id else null)
                dlg.dismiss()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
