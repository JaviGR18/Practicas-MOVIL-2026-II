package com.javi.gestionrenta.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.javi.gestionrenta.databinding.ActivityLoginBinding
import com.javi.gestionrenta.util.toast
import com.javi.gestionrenta.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var b: ActivityLoginBinding
    private val vm: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (vm.sesionGuardada() != null) {
            irAMain()
            return
        }
        b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnGoogle.setOnClickListener { iniciarConGoogle() }

        // La Activity observa al ViewModel y es ella quien navega.
        vm.usuario.observe(this) { if (it != null) irAMain() }
        vm.error.observe(this) {
            if (it != null) {
                toast(it)
                vm.errorMostrado()
            }
        }
        vm.cargando.observe(this) {
            b.progress.visibility = if (it) View.VISIBLE else View.GONE
            b.btnGoogle.isEnabled = !it
        }
    }

    private fun iniciarConGoogle() {
        // default_web_client_id lo genera el plugin de Google Services cuando Google está
        // activado en Firebase y el google-services.json trae el cliente web.
        val idCliente = resources.getIdentifier("default_web_client_id", "string", packageName)
        if (idCliente == 0) {
            toast("Falta activar Google en Firebase, agregar el SHA-1 y volver a descargar google-services.json (mira el README)")
            return
        }
        val opcion = GetSignInWithGoogleOption.Builder(getString(idCliente)).build()
        val peticion = GetCredentialRequest.Builder().addCredentialOption(opcion).build()
        lifecycleScope.launch {
            try {
                val resultado = CredentialManager.create(this@LoginActivity)
                    .getCredential(this@LoginActivity, peticion)
                val cred = resultado.credential
                if (cred is CustomCredential &&
                    cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    vm.iniciarConGoogle(GoogleIdTokenCredential.createFrom(cred.data).idToken)
                } else {
                    vm.mostrarError("Tipo de credencial no soportado")
                }
            } catch (e: GetCredentialCancellationException) {
                // la persona cerró el selector de cuentas; no hacemos nada
            } catch (e: GetCredentialException) {
                vm.mostrarError("No se pudo abrir Google: ${e.message}")
            } catch (e: GoogleIdTokenParsingException) {
                vm.mostrarError("Respuesta de Google no válida: ${e.message}")
            }
        }
    }

    private fun irAMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
