package com.example.dragonballapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dragonballapp.model.Personaje
import com.example.dragonballapp.model.RespuestaDragonBall
import com.example.dragonballapp.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

// Describe un error al cargar: o el código HTTP del servidor, o el detalle de una falla de conexión
data class ErrorCarga(val codigoHttp: Int? = null, val detalle: String? = null)

// El ViewModel guarda la lista de personajes y el estado de la carga;
// sobrevive a los cambios de configuración (rotación), así que no se vuelve a pedir la API
class PersonajesViewModel : ViewModel() {

    private val lista = mutableListOf<Personaje>()
    private var paginaActual = 0    // última página cargada
    private var totalPaginas = 1    // total que informa la API

    private val _personajes = MutableLiveData<List<Personaje>>(emptyList())
    val personajes: LiveData<List<Personaje>> get() = _personajes

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> get() = _cargando

    private val _error = MutableLiveData<ErrorCarga?>(null)
    val error: LiveData<ErrorCarga?> get() = _error

    init {
        cargarSiguientePagina()
    }

    fun cargarSiguientePagina() {
        if (_cargando.value == true || paginaActual >= totalPaginas) return

        val pagina = paginaActual + 1
        _cargando.value = true
        _error.value = null

        // enqueue() hace la petición en segundo plano (asíncrona)
        RetrofitClient.apiService.obtenerPersonajes(pagina, TAMANO_PAGINA)
            .enqueue(object : Callback<RespuestaDragonBall> {

                override fun onResponse(
                    call: Call<RespuestaDragonBall>,
                    response: Response<RespuestaDragonBall>
                ) {
                    _cargando.value = false

                    val cuerpo = response.body()
                    val datos = cuerpo?.items
                    if (response.isSuccessful && datos != null) {
                        lista.addAll(datos)
                        _personajes.value = lista.toList()

                        paginaActual = pagina
                        cuerpo?.meta?.let { totalPaginas = it.totalPages }
                    } else {
                        _error.value = ErrorCarga(codigoHttp = response.code())
                    }
                }

                override fun onFailure(call: Call<RespuestaDragonBall>, t: Throwable) {
                    _cargando.value = false
                    _error.value = ErrorCarga(detalle = t.message)
                }
            })
    }

    // La Activity ya mostró el error (Toast); se limpia para que no se repita al girar la pantalla
    fun errorAtendido() {
        _error.value = null
    }

    companion object {
        private const val TAMANO_PAGINA = 20
    }
}
