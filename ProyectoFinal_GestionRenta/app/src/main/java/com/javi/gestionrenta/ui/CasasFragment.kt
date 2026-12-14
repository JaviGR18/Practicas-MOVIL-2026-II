package com.javi.gestionrenta.ui

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.javi.gestionrenta.data.Casa
import com.javi.gestionrenta.data.Departamento
import com.javi.gestionrenta.data.Usuario
import com.javi.gestionrenta.databinding.DialogCasaBinding
import com.javi.gestionrenta.databinding.DialogDeptoBinding
import com.javi.gestionrenta.databinding.FragmentListaBinding
import com.javi.gestionrenta.util.Formato
import com.javi.gestionrenta.util.toast
import com.javi.gestionrenta.viewmodel.CasasViewModel

/** Administrador: alta de casas (con ubicación GPS/mapa) y de departamentos (Flujos 4 y 6, parte A). */
class CasasFragment : Fragment() {
    private var _b: FragmentListaBinding? = null
    private val b get() = _b!!
    private val vm: CasasViewModel by activityViewModels()
    private val adapter = FilaAdapter()

    private var casas = listOf<Casa>()
    private var deptos = listOf<Departamento>()
    private var usuarios = listOf<Usuario>()

    private var lat: Double? = null
    private var lng: Double? = null
    private var tvUbicacion: TextView? = null

    private val mapaLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
            val datos = r.data
            if (r.resultCode == Activity.RESULT_OK && datos != null) {
                lat = datos.getDoubleExtra("lat", 0.0)
                lng = datos.getDoubleExtra("lng", 0.0)
                tvUbicacion?.text = "Ubicación: %.5f, %.5f".format(lat, lng)
            }
        }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentListaBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.rvLista.layoutManager = LinearLayoutManager(requireContext())
        b.rvLista.adapter = adapter
        b.fabAgregar.text = "Nueva casa"
        b.fabAgregar.setOnClickListener { dialogoCasa() }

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
        val ordenadas = casas.sortedBy { it.nombre }
        val filas = ordenadas.mapIndexed { idx, c ->
            val ds = deptos.filter { it.casaId == c.id }.sortedBy { it.numero }
            val encargado = usuarios.firstOrNull { it.uid == c.encargadoUid }?.nombre
            val lineas = if (ds.isEmpty()) "Sin departamentos" else ds.joinToString("\n") {
                "• Depto ${it.numero} · ${Formato.pesos(it.rentaMensual)} · paga el día ${it.diaPago} · ${it.inquilinoNombre ?: "libre"}"
            }
            Fila(
                titulo = c.nombre,
                subtitulo = c.direccion,
                detalle = "Encargado: ${encargado ?: "sin asignar"}\n$lineas",
                acciones = listOf(
                    Accion("Agregar depto") { dialogoDepto(c) },
                    Accion("Ver mapa") {
                        startActivity(MapaActivity.intentVer(requireContext(), ordenadas, idx))
                    }
                )
            )
        }
        adapter.submit(filas)
        b.tvVacio.text = "Aún no hay casas. Toca \"Nueva casa\" para registrar la primera."
        b.tvVacio.visibility = if (filas.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun dialogoCasa() {
        val d = DialogCasaBinding.inflate(layoutInflater)
        lat = null
        lng = null
        tvUbicacion = d.tvUbicacion
        d.btnUbicacion.setOnClickListener {
            mapaLauncher.launch(MapaActivity.intentElegir(requireContext()))
        }
        val dlg = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Nueva casa")
            .setView(d.root)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .show()
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val nombre = d.etNombre.text.toString().trim()
            val dir = d.etDireccion.text.toString().trim()
            val la = lat
            val lo = lng
            if (nombre.isEmpty() || dir.isEmpty()) {
                toast("Escribe el nombre y la dirección")
            } else if (la == null || lo == null) {
                toast("Elige la ubicación con GPS o en el mapa")
            } else {
                vm.guardarCasa(Casa(nombre = nombre, direccion = dir, latitud = la, longitud = lo))
                dlg.dismiss()
            }
        }
    }

    private fun dialogoDepto(casa: Casa) {
        val d = DialogDeptoBinding.inflate(layoutInflater)
        val dlg = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Nuevo depto en ${casa.nombre}")
            .setView(d.root)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .show()
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val numero = d.etNumero.text.toString().trim()
            val renta = d.etRenta.text.toString().toDoubleOrNull()
            val dia = d.etDiaPago.text.toString().toIntOrNull()
            if (numero.isEmpty() || renta == null || renta <= 0) {
                toast("Escribe el número y una renta válida")
            } else if (dia == null || dia !in 1..31) {
                toast("El día de pago debe estar entre 1 y 31")
            } else {
                vm.guardarDepto(Departamento(casaId = casa.id, numero = numero, rentaMensual = renta, diaPago = dia))
                dlg.dismiss()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        tvUbicacion = null
        _b = null
    }
}
