package com.javi.gestionrenta.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.javi.gestionrenta.data.Casa
import com.javi.gestionrenta.data.Departamento
import com.javi.gestionrenta.data.Roles
import com.javi.gestionrenta.databinding.FragmentMicasaBinding
import com.javi.gestionrenta.util.Formato
import com.javi.gestionrenta.viewmodel.CasasViewModel

/** Encargado e inquilino: ubicación de su casa (Flujo 4, parte B). */
class MiCasaFragment : Fragment() {
    private var _b: FragmentMicasaBinding? = null
    private val b get() = _b!!
    private val vm: CasasViewModel by activityViewModels()

    private var casa: Casa? = null
    private var deptos = listOf<Departamento>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentMicasaBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        vm.casas.observe(viewLifecycleOwner) { lista ->
            casa = lista.firstOrNull { it.id == vm.yo.casaId }
            pintar()
        }
        vm.deptos.observe(viewLifecycleOwner) { deptos = it; pintar() }
        b.btnMapa.setOnClickListener {
            casa?.let { startActivity(MapaActivity.intentVer(requireContext(), listOf(it), 0)) }
        }
    }

    private fun pintar() {
        val c = casa
        if (c == null) {
            b.tvCasa.text = "Sin casa asignada"
            b.tvDireccion.text = "Pide al administrador que te asigne una casa."
            b.tvDepto.text = ""
            b.btnMapa.isEnabled = false
            return
        }
        b.tvCasa.text = c.nombre
        b.tvDireccion.text = "${c.direccion}\nUbicación: %.5f, %.5f".format(c.latitud, c.longitud)
        b.btnMapa.isEnabled = true
        b.tvDepto.text = if (vm.yo.rol == Roles.INQUILINO) {
            val d = deptos.firstOrNull { it.id == vm.yo.deptoId }
            if (d == null) "" else "Tu depto: ${d.numero} · renta ${Formato.pesos(d.rentaMensual)} · paga el día ${d.diaPago}"
        } else {
            "Eres el encargado de esta casa"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
