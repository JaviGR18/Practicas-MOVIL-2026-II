package com.javi.gestionrenta.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.javi.gestionrenta.GestionRentaApp
import com.javi.gestionrenta.data.*
import com.javi.gestionrenta.util.Fechas
import com.javi.gestionrenta.util.Formato
import kotlinx.coroutines.launch

/** Inicio de sesión con Google (Flujo 3). La Activity observa [usuario] y es ella quien navega. */
class AuthViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as GestionRentaApp).repo

    private val _usuario = MutableLiveData<Usuario?>()
    val usuario: LiveData<Usuario?> = _usuario
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    fun sesionGuardada(): Usuario? = repo.usuarioGuardado()
    fun errorMostrado() { _error.value = null }

    fun mostrarError(mensaje: String) { _error.value = mensaje }

    fun iniciarConGoogle(idToken: String) {
        viewModelScope.launch {
            _cargando.value = true
            try {
                _usuario.value = repo.iniciarConGoogle(idToken)
            } catch (e: Exception) {
                _error.value = e.message ?: "No se pudo iniciar sesión"
            }
            _cargando.value = false
        }
    }
}

abstract class BaseViewModel(app: Application) : AndroidViewModel(app) {
    protected val repo = (app as GestionRentaApp).repo
    val yo: Usuario = repo.usuarioGuardado() ?: Usuario()

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> = _mensaje
    fun mensajeMostrado() { _mensaje.value = null }

    protected fun ejecutar(exito: String, bloque: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                bloque()
                _mensaje.value = exito
            } catch (e: Exception) {
                _mensaje.value = "Error: ${e.message}"
            }
        }
    }
}

/** Casas, departamentos y usuarios (Flujos 4 y 6). */
class CasasViewModel(app: Application) : BaseViewModel(app) {
    val casas: LiveData<List<Casa>> = repo.casas(yo).asLiveData()
    val deptos: LiveData<List<Departamento>> = repo.departamentos(yo).asLiveData()
    val usuarios: LiveData<List<Usuario>> = repo.usuarios().asLiveData()

    fun guardarCasa(casa: Casa) {
        ejecutar("Casa registrada") { repo.guardarCasa(casa) }
    }

    fun guardarDepto(depto: Departamento) {
        ejecutar("Departamento creado") { repo.guardarDepto(depto) }
    }

    fun asignarUsuario(nombre: String, correo: String, rol: String, casaId: String, deptoId: String?) {
        ejecutar("Usuario registrado. Ya puede entrar con su cuenta de Google") {
            repo.asignarUsuario(nombre, correo, rol, casaId, deptoId)
        }
    }
}

/** Pagos y recibos de luz (Flujos 1 y 2). */
class PagosViewModel(app: Application) : BaseViewModel(app) {
    val pagos: LiveData<List<Pago>> = repo.pagos(yo).asLiveData()
    val recibos: LiveData<List<ReciboLuz>> = repo.recibos(yo).asLiveData()

    fun registrarPago(p: Pago, etiqueta: String) {
        val resumen = "$etiqueta: ${p.tipo} ${p.periodo} por ${Formato.pesos(p.monto)}"
        val ahora = System.currentTimeMillis()
        val aviso = if (p.metodo == Tipos.EFECTIVO) {
            AvisoReporte(
                casaId = p.casaId, deptoId = p.deptoId, destinatarioRol = Roles.ADMIN,
                tipo = "PAGO_POR_VERIFICAR", titulo = "Pago en efectivo por verificar",
                mensaje = resumen, fecha = ahora
            )
        } else {
            AvisoReporte(
                casaId = p.casaId, deptoId = p.deptoId, destinatarioRol = Roles.INQUILINO,
                tipo = "PAGO", titulo = "Pago registrado",
                mensaje = "Se registró tu pago por transferencia. $resumen", fecha = ahora
            )
        }
        val ok = if (p.estado == Estados.PAGADO) "Pago registrado y notificado al inquilino"
        else "Pago enviado al administrador para verificar"
        ejecutar(ok) { repo.guardarPago(p, listOf(aviso)) }
    }

    fun verificarPago(p: Pago, etiqueta: String) {
        val aviso = AvisoReporte(
            casaId = p.casaId, deptoId = p.deptoId, destinatarioRol = Roles.INQUILINO,
            tipo = "PAGO", titulo = "Pago confirmado",
            mensaje = "Tu pago fue confirmado. $etiqueta: ${p.tipo} ${p.periodo} por ${Formato.pesos(p.monto)}",
            fecha = System.currentTimeMillis()
        )
        ejecutar("Pago confirmado") { repo.verificarPago(p, aviso) }
    }

    fun guardarRecibo(r: ReciboLuz) {
        val aviso = AvisoReporte(
            casaId = r.casaId, deptoId = r.deptoId, destinatarioRol = Roles.INQUILINO,
            tipo = "RECIBO_LUZ", titulo = "Nuevo recibo de luz",
            mensaje = "Periodo ${r.periodo}: ${Formato.pesos(r.monto)}. Vence el ${Fechas.formato(r.fechaLimite)}",
            fecha = System.currentTimeMillis()
        )
        ejecutar("Recibo de luz guardado y notificado") { repo.guardarRecibo(r, aviso) }
    }
}

/** Reportes extraordinarios y avisos (Flujo 5). */
class AvisosViewModel(app: Application) : BaseViewModel(app) {
    val avisos: LiveData<List<AvisoReporte>> = repo.avisos(yo).asLiveData()

    fun enviarReporte(casaId: String, titulo: String, mensaje: String, foto: String?) {
        val a = AvisoReporte(
            casaId = casaId, destinatarioRol = Roles.ADMIN, tipo = "REPORTE",
            titulo = titulo, mensaje = mensaje, fotoBase64 = foto, fecha = System.currentTimeMillis()
        )
        ejecutar("Reporte enviado al administrador") { repo.guardarAviso(a) }
    }

    fun crearAviso(casaId: String, deptoId: String?, titulo: String, mensaje: String) {
        val a = AvisoReporte(
            casaId = casaId, deptoId = deptoId, destinatarioRol = Roles.INQUILINO, tipo = "AVISO",
            titulo = titulo, mensaje = mensaje, fecha = System.currentTimeMillis()
        )
        ejecutar("Aviso enviado") { repo.guardarAviso(a) }
    }
}
