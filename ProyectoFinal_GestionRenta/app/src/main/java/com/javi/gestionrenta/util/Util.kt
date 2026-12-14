package com.javi.gestionrenta.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Fechas {
    private val df = SimpleDateFormat("dd/MM/yyyy", Locale("es", "MX"))

    fun formato(ms: Long): String = df.format(Date(ms))

    fun periodoActual(): String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

    fun periodoValido(s: String): Boolean = Regex("\\d{4}-(0[1-9]|1[0-2])").matches(s)

    /** Último instante del día de pago dentro del periodo aaaa-mm. */
    fun limiteDe(periodo: String, diaPago: Int): Long {
        val p = periodo.split("-")
        val c = Calendar.getInstance()
        c.set(p[0].toInt(), p[1].toInt() - 1, 1, 23, 59, 59)
        val max = c.getActualMaximum(Calendar.DAY_OF_MONTH)
        c.set(Calendar.DAY_OF_MONTH, diaPago.coerceIn(1, max))
        return c.timeInMillis
    }
}

object Formato {
    fun pesos(v: Double): String = String.format(Locale("es", "MX"), "\$%,.2f", v)
}

object ImageUtils {
    private const val MAX = 1400            // lado mayor en píxeles
    private const val LIMITE_BYTES = 650_000 // en Base64 queda ~870 KB, bajo el límite de 1 MiB por documento

    /** Reduce a 1400 px y comprime a JPEG bajando la calidad solo si hace falta para no pasar el límite de Firestore. */
    fun bitmapABase64(b: Bitmap): String {
        val m = maxOf(b.width, b.height)
        val esc = if (m <= MAX) b else {
            val f = MAX.toFloat() / m
            Bitmap.createScaledBitmap(b, (b.width * f).toInt(), (b.height * f).toInt(), true)
        }
        var calidad = 80
        var bytes: ByteArray
        do {
            val out = ByteArrayOutputStream()
            esc.compress(Bitmap.CompressFormat.JPEG, calidad, out)
            bytes = out.toByteArray()
            calidad -= 15
        } while (bytes.size > LIMITE_BYTES && calidad >= 30)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun uriABase64(ctx: Context, uri: Uri): String? {
        return try {
            val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, limites) }
            var salto = 1
            while (maxOf(limites.outWidth, limites.outHeight) / salto > MAX * 2) salto *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = salto }
            val bmp = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                ?: return null
            val grados = ctx.contentResolver.openInputStream(uri)?.use { leerGrados(it) } ?: 0
            val derecha = if (grados == 0) bmp else {
                val mx = Matrix()
                mx.postRotate(grados.toFloat())
                Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, mx, true)
            }
            bitmapABase64(derecha)
        } catch (e: Exception) {
            null
        }
    }

    private fun leerGrados(input: InputStream): Int {
        val orientacion = ExifInterface(input).getAttributeInt(
            ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
        )
        return when (orientacion) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90
            ExifInterface.ORIENTATION_ROTATE_180 -> 180
            ExifInterface.ORIENTATION_ROTATE_270 -> 270
            else -> 0
        }
    }

    fun base64ABitmap(s: String): Bitmap? {
        return try {
            val bytes = Base64.decode(s, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (e: Exception) {
            null
        }
    }
}

fun Spinner.llenar(items: List<String>) {
    adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, items)
}

fun Spinner.alSeleccionar(accion: (Int) -> Unit) {
    onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
            accion(position)
        }

        override fun onNothingSelected(parent: AdapterView<*>?) {}
    }
}

fun Context.toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_LONG).show()

fun Fragment.toast(msg: String) = requireContext().toast(msg)
