package com.javi.gestionrenta.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.javi.gestionrenta.GestionRentaApp
import com.javi.gestionrenta.data.Roles
import com.javi.gestionrenta.databinding.FragmentPerfilBinding

/** Perfil de cualquier rol: datos de la cuenta y cerrar sesión. */
class PerfilFragment : Fragment() {
    private var _b: FragmentPerfilBinding? = null
    private val b get() = _b!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentPerfilBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val u = (requireActivity().application as GestionRentaApp).repo.usuarioGuardado()
        b.tvNombre.text = u?.nombre.orEmpty().ifBlank { "—" }
        b.tvCorreo.text = u?.correo.orEmpty().ifBlank { u?.uid.orEmpty() }.ifBlank { "—" }
        b.tvRol.text = when (u?.rol) {
            Roles.ADMIN -> "Administrador"
            Roles.ENCARGADO -> "Encargado"
            Roles.INQUILINO -> "Inquilino"
            else -> "—"
        }
        b.btnCerrarSesion.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Cerrar sesión")
                .setMessage("¿Seguro que quieres salir?")
                .setPositiveButton("Salir") { _, _ -> (requireActivity() as MainActivity).cerrarSesion() }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
