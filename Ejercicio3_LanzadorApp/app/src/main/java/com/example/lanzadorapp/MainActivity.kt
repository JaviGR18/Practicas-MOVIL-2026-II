package com.example.lanzadorapp

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ---------------------------------------------------------
        // Intents implícitos: se indica la acción y el sistema busca
        // la aplicación que puede atenderla
        // ---------------------------------------------------------

        // 1) Abrir el navegador
        findViewById<Button>(R.id.btnNavegador).setOnClickListener {
            lanzar(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")))
        }

        // 2) Enviar un correo electrónico
        findViewById<Button>(R.id.btnCorreo).setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:") // solo apps de correo
                putExtra(Intent.EXTRA_EMAIL, arrayOf("destinatario@ejemplo.com"))
                putExtra(Intent.EXTRA_SUBJECT, getString(R.string.correo_asunto))
                putExtra(Intent.EXTRA_TEXT, getString(R.string.correo_texto))
            }
            lanzar(intent)
        }

        // 3) Abrir el marcador de teléfono (no requiere permisos)
        findViewById<Button>(R.id.btnTelefono).setOnClickListener {
            lanzar(Intent(Intent.ACTION_DIAL, Uri.parse("tel:5551234567")))
        }

        // 4) Abrir un mapa
        findViewById<Button>(R.id.btnMapa).setOnClickListener {
            lanzar(Intent(Intent.ACTION_VIEW, Uri.parse("geo:19.4326,-99.1332?q=Ciudad+de+Mexico")))
        }

        // 5) Abrir la página web de WhatsApp para enviar o compartir texto
        findViewById<Button>(R.id.btnWhatsAppWeb).setOnClickListener {
            lanzar(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$NUMERO_WHATSAPP")))
        }

        // 6) Abrir directamente la aplicación de WhatsApp para enviar texto
        findViewById<Button>(R.id.btnWhatsApp).setOnClickListener {
            val sendIntent = crearIntentEnviarTexto().apply {
                setPackage("com.whatsapp")
            }
            lanzar(sendIntent, R.string.error_whatsapp)
        }

        // 7) Si varias aplicaciones coinciden con ACTION_SEND, el sistema
        //    muestra el Agente de Resolución de Intent para elegir una
        findViewById<Button>(R.id.btnEnviar).setOnClickListener {
            lanzar(crearIntentEnviarTexto())
        }

        // 8) Android Sharesheet: selector de aplicaciones con más funcionalidades
        findViewById<Button>(R.id.btnSharesheet).setOnClickListener {
            lanzar(Intent.createChooser(crearIntentEnviarTexto(), null))
        }
    }

    // Intent para enviar un texto plano a otra aplicación
    private fun crearIntentEnviarTexto(): Intent {
        return Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, getString(R.string.texto_compartir))
            type = "text/plain"
        }
    }

    // Lanza el Intent y avisa si no hay ninguna app que lo pueda atender
    private fun lanzar(intent: Intent, @StringRes mensajeError: Int = R.string.error_sin_app) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, mensajeError, Toast.LENGTH_LONG).show()
        }
    }

    companion object {
        // Número de WhatsApp de ejemplo (con lada del país); se puede cambiar por otro
        const val NUMERO_WHATSAPP = "5215512345678"
    }
}
