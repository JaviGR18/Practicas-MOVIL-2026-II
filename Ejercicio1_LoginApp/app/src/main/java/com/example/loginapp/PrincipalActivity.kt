package com.example.loginapp

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class PrincipalActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_principal)

        // Se reciben los datos del Intent
        val usuario = intent.getStringExtra(MainActivity.KEY_USUARIO).orEmpty()
        findViewById<TextView>(R.id.tvUsuario).text = getString(R.string.usuario_formato, usuario)

        // Se cierra la Activity y se regresa a la Activity previa en la pila (Login)
        findViewById<Button>(R.id.btnRegresar).setOnClickListener {
            finish()
        }
    }
}
