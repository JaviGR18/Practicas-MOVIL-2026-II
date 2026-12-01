package com.example.datosapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CapturaActivity : AppCompatActivity() {

    lateinit var etNombre: EditText
    lateinit var etMatricula: EditText
    lateinit var etCorreo: EditText
    lateinit var btnAceptar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_captura)

        // Se conectan los objetos VIEW
        etNombre = findViewById(R.id.etNombre)
        etMatricula = findViewById(R.id.etMatricula)
        etCorreo = findViewById(R.id.etCorreo)
        btnAceptar = findViewById(R.id.btnAceptar)

        btnAceptar.setOnClickListener {
            // Se extraen los valores
            val nombre = etNombre.text.toString().trim()
            val matricula = etMatricula.text.toString().trim()
            val correo = etCorreo.text.toString().trim()

            if (nombre.isBlank() || matricula.isBlank() || correo.isBlank()) {
                Toast.makeText(this, R.string.error_campos, Toast.LENGTH_LONG).show()
            } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                etCorreo.error = getString(R.string.error_correo)
            } else {
                // Se regresan los datos a la Activity principal
                val resultado = Intent().apply {
                    putExtra(EXTRA_NOMBRE, nombre)
                    putExtra(EXTRA_MATRICULA, matricula)
                    putExtra(EXTRA_CORREO, correo)
                }
                setResult(RESULT_OK, resultado)
                finish()
            }
        }

        Log.d(TAG, "Se ejecutó la función: onCreate()")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Se ejecutó la función: onDestroy()")
    }

    companion object {
        const val TAG = "CAPTURA-ACTIVITY"

        // Llaves usadas para pasar los datos entre Activities
        const val EXTRA_NOMBRE = "nombre"
        const val EXTRA_MATRICULA = "matricula"
        const val EXTRA_CORREO = "correo"
    }
}
