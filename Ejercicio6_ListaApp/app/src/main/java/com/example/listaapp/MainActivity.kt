package com.example.listaapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private companion object {
        const val KEY_NOMBRES = "nombres"
        const val KEY_MATRICULAS = "matriculas"
        const val KEY_CONTADOR = "contador"
    }

    private val alumnos = mutableListOf<Alumno>()
    private lateinit var adapter: AlumnoAdapter
    private var contador = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val fabAgregar = findViewById<FloatingActionButton>(R.id.fabAgregar)

        // Si la pantalla se giró, se recupera la lista (incluidos los alumnos agregados)
        if (savedInstanceState != null) {
            restaurarEstado(savedInstanceState)
        } else {
            alumnos.addAll(AlumnoProvider.crearLista())
        }

        // El LayoutManager define cómo se acomodan los elementos (lista vertical)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = AlumnoAdapter(alumnos) { alumno ->
            Snackbar.make(
                recyclerView,
                getString(R.string.seleccionaste_formato, alumno.nombre),
                Snackbar.LENGTH_LONG
            ).show()
        }
        recyclerView.adapter = adapter

        // Agregar un elemento nuevo a la lista
        fabAgregar.setOnClickListener {
            contador++
            val nombre = getString(R.string.alumno_nuevo_formato, contador)
            alumnos.add(
                Alumno(
                    id = alumnos.size + 1,
                    nombre = nombre,
                    matricula = "2024${900 + contador}",
                    url = AlumnoProvider.urlAvatar(nombre)
                )
            )
            adapter.notifyItemInserted(alumnos.size - 1)
            recyclerView.scrollToPosition(alumnos.size - 1)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList(KEY_NOMBRES, ArrayList(alumnos.map { it.nombre }))
        outState.putStringArrayList(KEY_MATRICULAS, ArrayList(alumnos.map { it.matricula }))
        outState.putInt(KEY_CONTADOR, contador)
    }

    private fun restaurarEstado(estado: Bundle) {
        val nombres = estado.getStringArrayList(KEY_NOMBRES) ?: arrayListOf()
        val matriculas = estado.getStringArrayList(KEY_MATRICULAS) ?: arrayListOf()
        nombres.zip(matriculas).forEachIndexed { i, (nombre, matricula) ->
            alumnos.add(
                Alumno(
                    id = i + 1,
                    nombre = nombre,
                    matricula = matricula,
                    url = AlumnoProvider.urlAvatar(nombre)
                )
            )
        }
        contador = estado.getInt(KEY_CONTADOR, 0)
    }
}
