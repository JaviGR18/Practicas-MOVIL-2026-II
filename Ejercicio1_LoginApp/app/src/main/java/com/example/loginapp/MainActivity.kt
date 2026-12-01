package com.example.loginapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etUsuario: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Se conectan los objetos VIEW
        etUsuario = findViewById(R.id.etUsuario)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val usuario = etUsuario.text.toString().trim()
            val password = etPassword.text.toString()

            if (usuario.isBlank()) {
                Toast.makeText(this, R.string.error_usuario_vacio, Toast.LENGTH_LONG).show()
            } else if (password.isBlank()) {
                Toast.makeText(this, R.string.error_password_vacio, Toast.LENGTH_LONG).show()
            } else if (usuario != USUARIO_CORRECTO || password != PASSWORD_CORRECTA) {
                Toast.makeText(this, R.string.error_credenciales, Toast.LENGTH_SHORT).show()
            } else {
                // Intent explícito: se abre la otra Activity y se le envía el usuario
                val intent = Intent(this, PrincipalActivity::class.java)
                intent.putExtra(KEY_USUARIO, usuario)
                startActivity(intent)
            }
        }
    }

    companion object {
        const val KEY_USUARIO = "KEY_USUARIO"

        // Credenciales válidas guardadas como constantes
        const val USUARIO_CORRECTO = "admin"
        const val PASSWORD_CORRECTA = "1234"
    }
}
