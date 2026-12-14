package com.javi.gestionrenta.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Spinner
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.javi.gestionrenta.data.Casa
import com.javi.gestionrenta.data.Departamento
import com.javi.gestionrenta.databinding.ItemFilaBinding
import com.javi.gestionrenta.util.ImageUtils
import com.javi.gestionrenta.util.alSeleccionar
import com.javi.gestionrenta.util.llenar
import java.io.File

/** Un botón de una tarjeta de la lista. */
class Accion(val texto: String, val onClick: () -> Unit)

/** Una tarjeta de la lista (sirve para pagos, recibos, avisos, casas y usuarios). */
data class Fila(
    val titulo: String,
    val subtitulo: String = "",
    val detalle: String = "",
    val foto: String? = null,
    val acciones: List<Accion> = emptyList(),
    val resaltar: Boolean = false
)

class FilaAdapter : RecyclerView.Adapter<FilaAdapter.VH>() {
    private var filas: List<Fila> = emptyList()

    fun submit(nuevas: List<Fila>) {
        filas = nuevas
        notifyDataSetChanged()
    }

    class VH(val b: ItemFilaBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemFilaBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount(): Int = filas.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val f = filas[position]
        val b = holder.b
        b.tvTitulo.text = f.titulo
        b.tvTitulo.setTextColor(Color.parseColor(if (f.resaltar) "#B3261E" else "#1C1B1F"))
        b.tvSubtitulo.text = f.subtitulo
        b.tvSubtitulo.visibility = if (f.subtitulo.isEmpty()) View.GONE else View.VISIBLE
        b.tvDetalle.text = f.detalle
        b.tvDetalle.visibility = if (f.detalle.isEmpty()) View.GONE else View.VISIBLE

        val bmp = f.foto?.takeIf { it.isNotEmpty() }?.let { ImageUtils.base64ABitmap(it) }
        if (bmp != null) {
            b.ivFoto.setImageBitmap(bmp)
            b.ivFoto.visibility = View.VISIBLE
            b.ivFoto.setOnClickListener { ampliar(it.context, bmp) }
        } else {
            b.ivFoto.visibility = View.GONE
        }

        val a1 = f.acciones.getOrNull(0)
        val a2 = f.acciones.getOrNull(1)
        b.llAcciones.visibility = if (a1 == null) View.GONE else View.VISIBLE
        configurar(b.btnAccion1, a1)
        configurar(b.btnAccion2, a2)
    }

    private fun configurar(boton: android.widget.Button, accion: Accion?) {
        if (accion == null) {
            boton.visibility = View.GONE
        } else {
            boton.visibility = View.VISIBLE
            boton.text = accion.texto
            boton.setOnClickListener { accion.onClick() }
        }
    }

    private fun ampliar(ctx: Context, bmp: Bitmap) {
        val iv = ImageView(ctx)
        iv.setImageBitmap(bmp)
        iv.adjustViewBounds = true
        MaterialAlertDialogBuilder(ctx).setView(iv).setPositiveButton("Cerrar", null).show()
    }
}

/**
 * Tomar foto con la cámara (resolución completa) o elegirla de la galería.
 * Entrega la imagen ya reducida y comprimida en Base64, lista para guardar en Firestore.
 */
class FotoPicker(private val fragment: Fragment, private val alRecibir: (String?) -> Unit) {
    private var uriCamara: Uri? = null

    private val camara = fragment.registerForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = uriCamara
        if (ok && uri != null) alRecibir(ImageUtils.uriABase64(fragment.requireContext(), uri))
        uriCamara = null
    }
    private val galeria = fragment.registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) alRecibir(ImageUtils.uriABase64(fragment.requireContext(), uri))
    }

    fun tomarFoto() {
        val ctx = fragment.requireContext()
        val carpeta = File(ctx.cacheDir, "fotos").apply { mkdirs() }
        val archivo = File.createTempFile("foto_", ".jpg", carpeta)
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".fileprovider", archivo)
        uriCamara = uri
        camara.launch(uri)
    }

    fun elegirGaleria() = galeria.launch("image/*")
}

/** Par de spinners Casa → Departamento. */
class SelectorCasaDepto(
    private val spCasa: Spinner,
    private val spDepto: Spinner,
    private val casas: List<Casa>,
    private val deptos: List<Departamento>,
    private val opcionTodaLaCasa: Boolean = false,
    private val alCambiar: () -> Unit = {}
) {
    private var deptosActuales: List<Departamento> = emptyList()

    val casa: Casa? get() = casas.getOrNull(spCasa.selectedItemPosition)

    val depto: Departamento?
        get() {
            val i = spDepto.selectedItemPosition - (if (opcionTodaLaCasa) 1 else 0)
            return deptosActuales.getOrNull(i)
        }

    init {
        spCasa.llenar(casas.map { it.nombre })
        cargarDeptos()
        spCasa.alSeleccionar {
            cargarDeptos()
            alCambiar()
        }
        spDepto.alSeleccionar { alCambiar() }
    }

    private fun cargarDeptos() {
        deptosActuales = deptos.filter { it.casaId == casa?.id }.sortedBy { it.numero }
        val items = deptosActuales.map { d ->
            "Depto ${d.numero}" + (d.inquilinoNombre?.let { n -> " · $n" } ?: "")
        }
        spDepto.llenar(if (opcionTodaLaCasa) listOf("Toda la casa") + items else items)
    }
}

object Etiquetas {
    fun casa(casaId: String, casas: List<Casa>): String =
        casas.firstOrNull { it.id == casaId }?.nombre ?: "Casa"

    fun depto(deptoId: String, casas: List<Casa>, deptos: List<Departamento>): String {
        val d = deptos.firstOrNull { it.id == deptoId } ?: return "Depto"
        return "${casa(d.casaId, casas)} · Depto ${d.numero}"
    }
}
