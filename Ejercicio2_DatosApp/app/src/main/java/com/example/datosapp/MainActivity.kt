package com.example.datosapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

const val KEY_RESULTADO = "RESULTADO"

class MainActivity : AppCompatActivity() {

    private lateinit var tvResultado: TextView
    private lateinit var btnCapturar: Button

    // Recibe el resultado que devuelve CapturaActivity
    private val capturaLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val data = result.data
            if (result.resultCode == RESULT_OK && data != null) {
                val nombre = data.getStringExtra(CapturaActivity.EXTRA_NOMBRE)
                val matricula = data.getStringExtra(CapturaActivity.EXTRA_MATRICULA)
                val correo = data.getStringExtra(CapturaActivity.EXTRA_CORREO)

                tvResultado.text = getString(R.string.resultado_formato, nombre, matricula, correo)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnCapturar = findViewById(R.id.btnCapturar)
        tvResultado = findViewById(R.id.tvResultado)

        btnCapturar.setOnClickListener {
            capturaLauncher.launch(Intent(this, CapturaActivity::class.java))
        }

        Log.d(MSG.TAG, "Se ejecutó la función: onCreate()")
    }

    override fun onStart() {
        super.onStart()
        Log.d(MSG.TAG, "Se ejecutó la función: onStart()")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(MSG.TAG, "Se ejecutó la función: onRestart()")
    }

    override fun onResume() {
        super.onResume()
        Log.d(MSG.TAG, "Se ejecutó la función: onResume()")
    }

    // Se recupera el estado guardado (por ejemplo, después de girar la pantalla)
    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)

        savedInstanceState.getString(KEY_RESULTADO)?.let { tvResultado.text = it }

        Log.d(MSG.TAG, "Se ejecutó la función: onRestoreInstanceState()")
    }

    override fun onPause() {
        super.onPause()
        Log.d(MSG.TAG, "Se ejecutó la función: onPause()")
    }

    // Se guarda el estado: el texto que muestra los datos capturados
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        outState.putString(KEY_RESULTADO, tvResultado.text.toString())

        Log.d(MSG.TAG, "Se ejecutó la función: onSaveInstanceState()")
    }

    override fun onStop() {
        super.onStop()
        Log.d(MSG.TAG, "Se ejecutó la función: onStop()")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(MSG.TAG, "Se ejecutó la función: onDestroy()")
    }

    companion object MSG {
        const val TAG = "MI-ACTIVITY"
    }
}
