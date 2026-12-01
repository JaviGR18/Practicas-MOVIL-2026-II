package com.example.viewmodelapp.view

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.example.viewmodelapp.R
import com.example.viewmodelapp.databinding.ActivityMainBinding
import com.example.viewmodelapp.model.Alumno
import com.example.viewmodelapp.viewmodel.AlumnoViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding               // ViewBinding: acceso a las vistas
    private val viewModel: AlumnoViewModel by viewModels()          // ViewModel: guarda el estado

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Se infla el layout con ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Observador: cada vez que cambia el alumno, se actualizan las vistas
        val alumnoObserver = Observer<Alumno> { alumno ->
            binding.tvId.text = getString(R.string.id_formato, alumno.id)
            binding.tvNombre.text = getString(R.string.nombre_formato, alumno.nombre)
            binding.tvMatricula.text = getString(R.string.matricula_formato, alumno.matricula)
            binding.tvCorreo.text = getString(R.string.correo_formato, alumno.correo)
        }
        viewModel.alumno.observe(this, alumnoObserver)

        binding.btnSiguiente.setOnClickListener { viewModel.siguienteAlumno() }
        binding.btnPrevio.setOnClickListener { viewModel.previoAlumno() }
    }
}
