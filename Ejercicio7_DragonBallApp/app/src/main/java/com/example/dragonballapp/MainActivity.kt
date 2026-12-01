package com.example.dragonballapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.dragonballapp.viewmodel.ErrorCarga
import com.example.dragonballapp.viewmodel.PersonajesViewModel

class MainActivity : AppCompatActivity() {

    private val viewModel: PersonajesViewModel by viewModels()   // ViewModel: guarda el estado

    private lateinit var layoutCarga: View
    private lateinit var layoutError: View
    private lateinit var tvError: TextView
    private lateinit var adapter: PersonajeAdapter
    private lateinit var layoutManager: LinearLayoutManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        title = getString(R.string.titulo_personajes)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        layoutCarga = findViewById(R.id.layoutCarga)
        layoutError = findViewById(R.id.layoutError)
        tvError = findViewById(R.id.tvError)
        val btnReintentar = findViewById<Button>(R.id.btnReintentar)

        layoutManager = LinearLayoutManager(this)
        recyclerView.layoutManager = layoutManager
        adapter = PersonajeAdapter()
        recyclerView.adapter = adapter

        // Al llegar casi al final de la lista, se pide la siguiente página
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val ultimoVisible = layoutManager.findLastVisibleItemPosition()
                if (ultimoVisible >= adapter.itemCount - 5) {
                    viewModel.cargarSiguientePagina()
                }
            }
        })

        btnReintentar.setOnClickListener { viewModel.cargarSiguientePagina() }

        observarViewModel()
    }

    // Cada vez que cambia un dato del ViewModel, se actualiza la pantalla
    private fun observarViewModel() {
        viewModel.personajes.observe(this) { lista ->
            adapter.actualizar(lista)
        }

        viewModel.cargando.observe(this) { cargando ->
            // El indicador de carga solo se ve mientras la lista está vacía
            layoutCarga.visibility =
                if (cargando && adapter.itemCount == 0) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { error ->
            mostrarError(error)
        }
    }

    // Si ya hay personajes en pantalla, solo avisa; si no, muestra el error completo
    private fun mostrarError(error: ErrorCarga?) {
        if (error == null) {
            layoutError.visibility = View.GONE
            return
        }

        val mensaje = if (error.codigoHttp != null) {
            getString(R.string.error_servidor_formato, error.codigoHttp)
        } else {
            getString(R.string.error_conexion_formato, error.detalle.orEmpty())
        }

        if (adapter.itemCount == 0) {
            tvError.text = mensaje
            layoutError.visibility = View.VISIBLE
        } else {
            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
            viewModel.errorAtendido()
        }
    }
}
