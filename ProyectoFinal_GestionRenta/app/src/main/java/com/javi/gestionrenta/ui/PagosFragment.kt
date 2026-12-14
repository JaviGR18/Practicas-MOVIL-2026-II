package com.javi.gestionrenta.ui

import android.app.DatePickerDialog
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
import com.javi.gestionrenta.data.*
import com.javi.gestionrenta.databinding.DialogPagoBinding
import com.javi.gestionrenta.databinding.DialogReciboBinding
import com.javi.gestionrenta.databinding.FragmentListaBinding
import com.javi.gestionrenta.util.*
import com.javi.gestionrenta.viewmodel.CasasViewModel
import com.javi.gestionrenta.viewmodel.PagosViewModel
import java.util.Calendar

/**
 * Flujos 1 y 2.
 *  - Encargado: registra pagos en efectivo (quedan POR_VERIFICAR).
 *  - Administrador: confirma pagos en efectivo, registra transferencias y recibos de luz.
 *  - Inquilino: ve sus pagos, recibos, pendientes y adeudos.
 */
class PagosFragment : Fragment() {
    private var _b: FragmentListaBinding? = null
    private val b get() = _b!!
    private val vm: PagosViewModel by activityViewModels()
    private val casasVm: CasasViewModel by activityViewModels()
    private val adapter = FilaAdapter()

    private var pagos = listOf<Pago>()
    private var recibos = listOf<ReciboLuz>()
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
                b.fabAgregar.text = "Registrar"
                b.fabAgregar.setOnClickListener {
                    MaterialAlertDialogBuilder(requireContext())
                        .setItems(arrayOf("Pago por transferencia (renta o luz)", "Nuevo recibo de luz")) { _, which ->
                            if (which == 0) dialogoPago(Tipos.TRANSFERENCIA) else dialogoRecibo()
                        }
                        .show()
                }
            }
            Roles.ENCARGADO -> {
                b.fabAgregar.text = "Pago en efectivo"
                b.fabAgregar.setOnClickListener { dialogoPago(Tipos.EFECTIVO) }
            }
            else -> b.fabAgregar.visibility = View.GONE
        }

        vm.pagos.observe(viewLifecycleOwner) { pagos = it; refrescar() }
        vm.recibos.observe(viewLifecycleOwner) { recibos = it; refrescar() }
        casasVm.casas.observe(viewLifecycleOwner) { casas = it; refrescar() }
        casasVm.deptos.observe(viewLifecycleOwner) { deptos = it; refrescar() }
        vm.mensaje.observe(viewLifecycleOwner) {
            if (it != null) {
                toast(it)
                vm.mensajeMostrado()
            }
        }
    }

    private fun etiqueta(deptoId: String) = Etiquetas.depto(deptoId, casas, deptos)

    private fun refrescar() {
        val yo = vm.yo
        val hoy = System.currentTimeMillis()
        val periodo = Fechas.periodoActual()
        val filas = mutableListOf<Fila>()

        // 1) Rentas del mes que aún no se pagan: pendientes o adeudos
        deptos
            .filter { it.inquilinoUid != null && (yo.rol != Roles.INQUILINO || it.id == yo.deptoId) }
            .sortedBy { it.numero }
            .forEach { d ->
                val registrada = pagos.any {
                    it.deptoId == d.id && it.tipo == Tipos.RENTA && it.periodo == periodo &&
                        (it.estado == Estados.PAGADO || it.estado == Estados.POR_VERIFICAR)
                }
                if (!registrada) {
                    val virtual = Pago(
                        casaId = d.casaId, deptoId = d.id, tipo = Tipos.RENTA, periodo = periodo,
                        monto = d.rentaMensual, estado = Estados.PENDIENTE,
                        fechaLimite = Fechas.limiteDe(periodo, d.diaPago)
                    )
                    val adeudo = virtual.esAdeudo(hoy)
                    filas += Fila(
                        titulo = "Renta $periodo · ${Formato.pesos(d.rentaMensual)}",
                        subtitulo = etiqueta(d.id) + (d.inquilinoNombre?.let { " · $it" } ?: ""),
                        detalle = (if (adeudo) "ADEUDO" else "PENDIENTE") + " · vence ${Fechas.formato(virtual.fechaLimite)}",
                        resaltar = adeudo
                    )
                }
            }

        // 2) Recibos de luz
        recibos.sortedByDescending { it.fechaLimite }.forEach { r ->
            val adeudo = r.esAdeudo(hoy)
            filas += Fila(
                titulo = "Recibo de luz ${r.periodo} · ${Formato.pesos(r.monto)}",
                subtitulo = etiqueta(r.deptoId),
                detalle = r.estado + (if (adeudo) " · ADEUDO" else "") + " · vence ${Fechas.formato(r.fechaLimite)}",
                foto = r.fotoBase64,
                resaltar = adeudo
            )
        }

        // 3) Pagos registrados
        pagos.sortedByDescending { it.fechaPago ?: it.fechaLimite }.forEach { p ->
            val acciones = if (yo.rol == Roles.ADMIN && p.estado == Estados.POR_VERIFICAR) {
                listOf(Accion("Confirmar pago") { vm.verificarPago(p, etiqueta(p.deptoId)) })
            } else {
                emptyList()
            }
            filas += Fila(
                titulo = "${p.tipo} ${p.periodo} · ${Formato.pesos(p.monto)}",
                subtitulo = etiqueta(p.deptoId),
                detalle = "${p.metodo} · ${p.estado}" + (p.fechaPago?.let { " · ${Fechas.formato(it)}" } ?: ""),
                foto = p.fotoBase64,
                acciones = acciones
            )
        }

        adapter.submit(filas)
        b.tvVacio.text = "Sin pagos ni recibos todavía"
        b.tvVacio.visibility = if (filas.isEmpty()) View.VISIBLE else View.GONE
    }

    /** Efectivo (encargado, queda por verificar) o transferencia (administrador, queda pagado). */
    private fun dialogoPago(metodo: String) {
        val yo = vm.yo
        val casasDisp = if (yo.rol == Roles.ADMIN) casas else casas.filter { it.id == yo.casaId }
        if (casasDisp.isEmpty() || deptos.isEmpty()) {
            toast("Primero deben existir una casa y un departamento")
            return
        }
        val d = DialogPagoBinding.inflate(layoutInflater)
        foto = null
        preview = d.ivPreview
        d.spTipo.llenar(listOf(Tipos.RENTA, Tipos.LUZ))
        var pendientes = listOf<ReciboLuz>()

        lateinit var sel: SelectorCasaDepto

        fun actualizarCampos() {
            val depto = sel.depto
            val esLuz = d.spTipo.selectedItemPosition == 1
            d.tvReciboLabel.visibility = if (esLuz) View.VISIBLE else View.GONE
            d.spRecibo.visibility = if (esLuz) View.VISIBLE else View.GONE
            if (depto == null) return
            if (esLuz) {
                pendientes = recibos.filter { it.deptoId == depto.id && it.estado != Estados.PAGADO }
                d.spRecibo.llenar(
                    if (pendientes.isEmpty()) listOf("Sin recibos pendientes")
                    else pendientes.map { "${it.periodo} · ${Formato.pesos(it.monto)}" }
                )
                val r = pendientes.firstOrNull()
                d.etMonto.setText(r?.monto?.toString() ?: "")
                d.etPeriodo.setText(r?.periodo ?: "")
            } else {
                d.etMonto.setText(depto.rentaMensual.toString())
                d.etPeriodo.setText(Fechas.periodoActual())
            }
        }

        sel = SelectorCasaDepto(d.spCasa, d.spDepto, casasDisp, deptos, alCambiar = { actualizarCampos() })
        d.spTipo.alSeleccionar { actualizarCampos() }
        d.spRecibo.alSeleccionar { pos ->
            val r = pendientes.getOrNull(pos)
            if (r != null) {
                d.etMonto.setText(r.monto.toString())
                d.etPeriodo.setText(r.periodo)
            }
        }
        if (yo.rol != Roles.ADMIN) d.spCasa.isEnabled = false
        actualizarCampos()
        d.tvFotoLabel.text = if (metodo == Tipos.EFECTIVO) "Foto de la entrega (opcional)" else "Captura de la transferencia (obligatoria)"
        d.btnFoto.setOnClickListener { picker.tomarFoto() }
        d.btnGaleria.setOnClickListener { picker.elegirGaleria() }

        val dlg = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (metodo == Tipos.EFECTIVO) "Pago en efectivo" else "Pago por transferencia")
            .setView(d.root)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .show()
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val casa = sel.casa
            val depto = sel.depto
            val esLuz = d.spTipo.selectedItemPosition == 1
            val recibo = if (esLuz) pendientes.getOrNull(d.spRecibo.selectedItemPosition) else null
            val monto = d.etMonto.text.toString().toDoubleOrNull()
            val periodo = d.etPeriodo.text.toString().trim()
            if (casa == null || depto == null) {
                toast("Elige casa y departamento")
            } else if (esLuz && recibo == null) {
                toast("Ese departamento no tiene recibos de luz pendientes")
            } else if (monto == null || monto <= 0) {
                toast("Escribe un monto válido")
            } else if (!Fechas.periodoValido(periodo)) {
                toast("El periodo debe verse así: 2026-12")
            } else if (metodo == Tipos.TRANSFERENCIA && foto == null) {
                toast("Adjunta la captura de la transferencia")
            } else {
                val limite = recibo?.fechaLimite ?: Fechas.limiteDe(periodo, depto.diaPago)
                val pago = Pago(
                    casaId = casa.id, deptoId = depto.id, reciboId = recibo?.id,
                    tipo = if (esLuz) Tipos.LUZ else Tipos.RENTA, periodo = periodo, monto = monto,
                    metodo = metodo,
                    estado = if (metodo == Tipos.EFECTIVO) Estados.POR_VERIFICAR else Estados.PAGADO,
                    fechaLimite = limite, fechaPago = System.currentTimeMillis(), fotoBase64 = foto
                )
                vm.registrarPago(pago, etiqueta(depto.id))
                dlg.dismiss()
            }
        }
    }

    /** Administrador: nuevo recibo de luz (CFE) con foto, monto y fecha límite. */
    private fun dialogoRecibo() {
        if (casas.isEmpty() || deptos.isEmpty()) {
            toast("Primero deben existir una casa y un departamento")
            return
        }
        val d = DialogReciboBinding.inflate(layoutInflater)
        foto = null
        preview = d.ivPreview
        val sel = SelectorCasaDepto(d.spCasa, d.spDepto, casas, deptos)
        d.etPeriodo.setText(Fechas.periodoActual())
        var limite: Long? = null
        d.etFecha.setOnClickListener {
            val hoy = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, y, m, dia ->
                val c = Calendar.getInstance()
                c.set(y, m, dia, 23, 59, 59)
                limite = c.timeInMillis
                d.etFecha.setText(Fechas.formato(c.timeInMillis))
            }, hoy.get(Calendar.YEAR), hoy.get(Calendar.MONTH), hoy.get(Calendar.DAY_OF_MONTH)).show()
        }
        d.btnFoto.setOnClickListener { picker.tomarFoto() }
        d.btnGaleria.setOnClickListener { picker.elegirGaleria() }

        val dlg = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Nuevo recibo de luz")
            .setView(d.root)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .show()
        dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val casa = sel.casa
            val depto = sel.depto
            val monto = d.etMonto.text.toString().toDoubleOrNull()
            val periodo = d.etPeriodo.text.toString().trim()
            val fl = limite
            val f = foto
            if (casa == null || depto == null) {
                toast("Elige casa y departamento")
            } else if (monto == null || monto <= 0) {
                toast("Escribe el monto del recibo")
            } else if (!Fechas.periodoValido(periodo)) {
                toast("El periodo debe verse así: 2026-12")
            } else if (fl == null) {
                toast("Elige la fecha límite de pago")
            } else if (f == null) {
                toast("Agrega la foto del recibo")
            } else {
                vm.guardarRecibo(
                    ReciboLuz(
                        casaId = casa.id, deptoId = depto.id, periodo = periodo, monto = monto,
                        fechaLimite = fl, estado = Estados.PENDIENTE, fotoBase64 = f
                    )
                )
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
