package com.javi.gestionrenta.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.javi.gestionrenta.data.AvisoReporte
import com.javi.gestionrenta.data.Casa
import com.javi.gestionrenta.data.Departamento
import com.javi.gestionrenta.data.Roles
import com.javi.gestionrenta.databinding.DialogAvisoBinding
import com.javi.gestionrenta.databinding.FragmentListaBinding
import com.javi.gestionrenta.util.Fechas
import com.javi.gestionrenta.util.ImageUtils
import com.javi.gestionrenta.util.toast
import com.javi.gestionrenta.viewmodel.AvisosViewModel
import com.javi.gestionrenta.viewmodel.CasasViewModel

/**
 * Flujo 5.
 *  - Administrador: ve reportes y pagos por verificar; crea avisos para una casa o un depto.
 *  - Encargado: ve y envía reportes extraordinarios (con foto) al administrador.
 *  - Inquilino: ve los avisos que le llegan.
 */
class AvisosFragment : Fragment() {
    private var _b: FragmentListaBinding? = null
    private val b get() = _b!!
    private val vm: AvisosViewModel by activityViewModels()
    private val casasVm: CasasViewModel by activityViewModels()
    private val adapter = FilaAdapter()

    private var avisos = listOf<AvisoReporte>()
    private var casas = listOf<Casa>()
    private var deptos = listOf<Departamento>()

    private var foto: String? = null
    private var preview: ImageView? = null
    private val picker = FotoPicker(this) { f ->
        foto = f
        val bmp = f?.let { ImageUtils.base64ABitmap(it) }
        if (bmp != null) {
            preview?.setImageBitmap(bmp)
            preview?.visibility = View.VISIBLE
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentListaBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.rvLista.layoutManager = LinearLayoutManager(requireContext())
        b.rvLista.adapter = adapter

        when (vm.yo.rol) {
            Roles.ADMIN -> {
                b.fabAgregar.text = "Nuevo aviso"
                b.fabAgregar.setOnClickListener { dialogo(esReporte = false) }
            }
            Roles.ENCARGADO -> {
                b.fabAgregar.text = "Nuevo reporte"
                b.fabAgregar.setOnClickListener { dialogo(esReporte = true) }
            }
            else -> b.fabAgregar.visibility = View.GONE
        }

        vm.avisos.observe(viewLifecycleOwner) { avisos = it; refrescar() }
        casasVm.casas.observe(viewLifecycleOwner) { casas = it; refrescar() }
        casasVm.deptos.observe(viewLifecycleOwner) { deptos = it; refrescar() }
        vm.mensaje.observe(viewLifecycleOwner) {
            if (it != null) {
                toast(it)
                vm.mensajeMostrado()
            }
        }
    }

    private fun refrescar() {
        val filas = avisos.sortedByDescending { it.fecha }.map { a ->
            val lugar = if (a.deptoId != null) Etiquetas.depto(a.deptoId!!, casas, deptos) else Etiquetas.casa(a.casaId, casas)
            Fila(
                titulo = a.titulo,
                subtitulo = "${Fechas.formato(a.fecha)} · $lugar",
                detalle = a.mensaje,
                foto = a.fotoBase64
            )
        }
        adapter.submit(filas)
        b.tvVacio.text = "Sin avisos ni reportes"
        b.tvVacio.visibility = if (filas.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun dialogo(esReporte: Boolean) {
        val casasDisp = if (esReporte) casas.filter { it.id == vm.yo.casaId } else casas
        if (casasDisp.isEmpty()) {
            toast("No hay casas disponibles")
            return
        }
        val d = DialogAvisoBinding.inflate(layoutInflater)
        foto = null
        preview = d.ivPreview
        val sel = SelectorCasaDepto(d.spCasa, d.spDepto, casasDisp, deptos, opcionTodaLaCasa = true)
        if (esReporte) {
            d.llDestino.visibility = View.GONE
        } else {
            d.llFoto.visibility = View.GONE
        }
        d.btnFoto.setOnClickListener { picker.tomarFoto() }
        d.btnGaleria.setOnClickListener { picker.elegirGaleria() }

        val dlg = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (esReporte) "Reporte para el administrador" else "Aviso para inquilinos")
            .setView(d.root)
            .setPositiveButton("Enviar", null)
            .setNegativeButton("Cancelar", null)
            .show()
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val titulo = d.etTitulo.text.toString().trim()
            val mensaje = d.etMensaje.text.toString().trim()
            val casa = sel.casa
            if (titulo.isEmpty() || mensaje.isEmpty()) {
                toast("Escribe título y mensaje")
            } else if (casa == null) {
                toast("Elige una casa")
            } else {
                if (esReporte) vm.enviarReporte(casa.id, titulo, mensaje, foto)
                else vm.crearAviso(casa.id, sel.depto?.id, titulo, mensaje)
                dlg.dismiss()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        preview = null
        _b = null
    }
}
