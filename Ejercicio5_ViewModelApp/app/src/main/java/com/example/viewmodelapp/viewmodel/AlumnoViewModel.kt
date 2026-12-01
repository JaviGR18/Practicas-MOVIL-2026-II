package com.example.viewmodelapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.viewmodelapp.model.Alumno
import com.example.viewmodelapp.model.AlumnoRepository

// El ViewModel guarda el alumno que se muestra y sobrevive a los cambios de configuración (rotación)
class AlumnoViewModel : ViewModel() {

    private val _alumno = MutableLiveData(AlumnoRepository.actual())
    val alumno: LiveData<Alumno> get() = _alumno

    fun siguienteAlumno() {
        _alumno.value = AlumnoRepository.siguiente()
    }

    fun previoAlumno() {
        _alumno.value = AlumnoRepository.previo()
    }
}
