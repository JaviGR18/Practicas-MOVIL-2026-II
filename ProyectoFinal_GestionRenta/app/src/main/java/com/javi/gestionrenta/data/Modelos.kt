package com.javi.gestionrenta.data

object Roles {
    const val ADMIN = "ADMIN"
    const val ENCARGADO = "ENCARGADO"
    const val INQUILINO = "INQUILINO"
}

object Estados {
    const val POR_VERIFICAR = "POR_VERIFICAR"
    const val PAGADO = "PAGADO"
    const val PENDIENTE = "PENDIENTE"
}

object Tipos {
    const val RENTA = "RENTA"
    const val LUZ = "LUZ"
    const val EFECTIVO = "EFECTIVO"
    const val TRANSFERENCIA = "TRANSFERENCIA"
}

// Todas las propiedades tienen valor por defecto para que Firestore pueda construirlas.

data class Usuario(
    var uid: String = "",
    var nombre: String = "",
    var correo: String = "",
    var rol: String = "",
    var casaId: String? = null,
    var deptoId: String? = null
)

data class Casa(
    var id: String = "",
    var nombre: String = "",
    var direccion: String = "",
    var latitud: Double = 0.0,
    var longitud: Double = 0.0,
    var encargadoUid: String? = null
)

data class Departamento(
    var id: String = "",
    var casaId: String = "",
    var numero: String = "",
    var rentaMensual: Double = 0.0,
    var diaPago: Int = 1,
    var inquilinoUid: String? = null,
    var inquilinoNombre: String? = null
)

data class Pago(
    var id: String = "",
    var casaId: String = "",
    var deptoId: String = "",
    var reciboId: String? = null,      // solo cuando tipo = LUZ: recibo que se está pagando
    var tipo: String = "",             // RENTA | LUZ
    var periodo: String = "",          // aaaa-mm
    var monto: Double = 0.0,
    var metodo: String = "",           // EFECTIVO | TRANSFERENCIA
    var estado: String = "",           // POR_VERIFICAR | PAGADO | PENDIENTE
    var fechaLimite: Long = 0,
    var fechaPago: Long? = null,
    var fotoBase64: String? = null
) {
    fun esAdeudo(hoy: Long): Boolean = estado != Estados.PAGADO && hoy > fechaLimite
}

data class ReciboLuz(
    var id: String = "",
    var casaId: String = "",
    var deptoId: String = "",
    var periodo: String = "",
    var monto: Double = 0.0,
    var fechaLimite: Long = 0,
    var estado: String = Estados.PENDIENTE,
    var fotoBase64: String = ""
) {
    fun esAdeudo(hoy: Long): Boolean = estado != Estados.PAGADO && hoy > fechaLimite
}

data class AvisoReporte(
    var id: String = "",
    var casaId: String = "",
    var deptoId: String? = null,
    var destinatarioRol: String = "",
    var tipo: String = "",
    var titulo: String = "",
    var mensaje: String = "",
    var fotoBase64: String? = null,
    var fecha: Long = 0
)
