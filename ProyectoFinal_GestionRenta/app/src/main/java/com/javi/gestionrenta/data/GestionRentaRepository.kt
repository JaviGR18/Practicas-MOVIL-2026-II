package com.javi.gestionrenta.data

import android.app.Application
import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GestionRentaRepository(private val app: Application) {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val prefs = app.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    // ---------- Sesión (SharedPreferences) ----------

    fun usuarioGuardado(): Usuario? {
        val uid = prefs.getString("uid", null) ?: return null
        if (auth.currentUser == null) return null
        return Usuario(
            uid = uid,
            nombre = prefs.getString("nombre", "") ?: "",
            correo = prefs.getString("correo", "") ?: "",
            rol = prefs.getString("rol", "") ?: "",
            casaId = prefs.getString("casaId", null),
            deptoId = prefs.getString("deptoId", null)
        )
    }

    private fun guardarSesion(u: Usuario) {
        prefs.edit()
            .putString("uid", u.uid)
            .putString("nombre", u.nombre)
            .putString("correo", u.correo)
            .putString("rol", u.rol)
            .putString("casaId", u.casaId)
            .putString("deptoId", u.deptoId)
            .apply()
    }

    fun cerrarSesion() {
        auth.signOut()
        prefs.edit().clear().apply()
    }

    // ---------- Autenticación con Google ----------

    /**
     * Inicia sesión con el token de Google. El perfil (rol, casa, depto) se busca por correo:
     *  - el correo de Config.CORREO_ADMIN entra siempre como administrador;
     *  - cualquier otro correo debe haber sido registrado antes por el administrador.
     * El id del usuario (uid) es su correo en minúsculas.
     */
    suspend fun iniciarConGoogle(idToken: String): Usuario {
        val credencial = GoogleAuthProvider.getCredential(idToken, null)
        val cuenta = auth.signInWithCredential(credencial).await().user
            ?: throw IllegalStateException("No se pudo iniciar sesión con Google")
        try {
            val u = obtenerPerfil((cuenta.email ?: "").trim().lowercase(), cuenta.displayName)
            guardarSesion(u)
            return u
        } catch (e: Exception) {
            auth.signOut()
            throw e
        }
    }

    private suspend fun obtenerPerfil(correo: String, nombreGoogle: String?): Usuario {
        if (correo.isEmpty()) throw IllegalStateException("Tu cuenta de Google no tiene correo")
        val ref = db.collection("usuarios").document(correo)
        val existente = ref.get().await().toObject(Usuario::class.java)
        val correoAdmin = Config.CORREO_ADMIN.trim().lowercase()
        if (correo == correoAdmin) {
            if (existente != null && existente.rol == Roles.ADMIN) return existente
            val admin = Usuario(uid = correo, nombre = nombreGoogle ?: correo, correo = correo, rol = Roles.ADMIN)
            ref.set(admin).await()
            return admin
        }
        if (existente == null) {
            if (correoAdmin.startsWith("pon_aqui")) {
                throw IllegalStateException("Falta poner tu correo de administrador en Config.kt")
            }
            throw IllegalStateException("El correo $correo no está registrado. Pide al administrador que te agregue.")
        }
        return existente
    }

    /** El administrador registra el correo de Google de un encargado o inquilino, con su rol y su casa/depto. */
    suspend fun asignarUsuario(nombre: String, correo: String, rol: String, casaId: String, deptoId: String?) {
        val id = correo.trim().lowercase()
        val ref = db.collection("usuarios").document(id)
        if (ref.get().await().exists()) throw IllegalStateException("Ese correo ya está registrado")
        val u = Usuario(
            uid = id, nombre = nombre, correo = id, rol = rol,
            casaId = casaId,
            deptoId = if (rol == Roles.INQUILINO) deptoId else null
        )
        ref.set(u).await()
        if (rol == Roles.ENCARGADO) {
            db.collection("casas").document(casaId).update("encargadoUid", id).await()
        } else if (deptoId != null) {
            db.collection("departamentos").document(deptoId)
                .update(mapOf("inquilinoUid" to id, "inquilinoNombre" to nombre)).await()
        }
    }

    // ---------- Lecturas en tiempo real (SnapshotListener) ----------

    private fun <T : Any> escuchar(consulta: Query, clase: Class<T>): Flow<List<T>> = callbackFlow {
        val registro = consulta.addSnapshotListener { snap, err ->
            if (err != null) {
                Log.e("Repo", "Error en snapshot", err)
                return@addSnapshotListener
            }
            trySend(snap?.toObjects(clase) ?: emptyList())
        }
        awaitClose { registro.remove() }
    }

    fun casas(u: Usuario): Flow<List<Casa>> {
        val c = db.collection("casas")
        return if (u.rol == Roles.ADMIN) escuchar(c, Casa::class.java)
        else escuchar(c.whereEqualTo("id", u.casaId ?: "-"), Casa::class.java)
    }

    fun departamentos(u: Usuario): Flow<List<Departamento>> {
        val c = db.collection("departamentos")
        return if (u.rol == Roles.ADMIN) escuchar(c, Departamento::class.java)
        else escuchar(c.whereEqualTo("casaId", u.casaId ?: "-"), Departamento::class.java)
    }

    fun usuarios(): Flow<List<Usuario>> = escuchar(db.collection("usuarios"), Usuario::class.java)

    private fun consultaPor(coleccion: String, u: Usuario): Query {
        val c = db.collection(coleccion)
        return when (u.rol) {
            Roles.ADMIN -> c
            Roles.ENCARGADO -> c.whereEqualTo("casaId", u.casaId ?: "-")
            else -> c.whereEqualTo("deptoId", u.deptoId ?: "-")
        }
    }

    fun pagos(u: Usuario): Flow<List<Pago>> = escuchar(consultaPor("pagos", u), Pago::class.java)

    fun recibos(u: Usuario): Flow<List<ReciboLuz>> = escuchar(consultaPor("recibos", u), ReciboLuz::class.java)

    fun avisos(u: Usuario): Flow<List<AvisoReporte>> {
        val c = db.collection("avisos")
        return when (u.rol) {
            Roles.ADMIN ->
                escuchar(c.whereEqualTo("destinatarioRol", Roles.ADMIN), AvisoReporte::class.java)
            Roles.ENCARGADO ->
                escuchar(
                    c.whereEqualTo("destinatarioRol", Roles.ADMIN).whereEqualTo("casaId", u.casaId ?: "-"),
                    AvisoReporte::class.java
                )
            else ->
                escuchar(
                    c.whereEqualTo("destinatarioRol", Roles.INQUILINO).whereEqualTo("casaId", u.casaId ?: "-"),
                    AvisoReporte::class.java
                ).map { lista -> lista.filter { it.deptoId == null || it.deptoId == u.deptoId } }
        }
    }

    // ---------- Escrituras ----------

    suspend fun guardarCasa(casa: Casa) {
        val ref = db.collection("casas").document()
        casa.id = ref.id
        ref.set(casa).await()
    }

    suspend fun guardarDepto(depto: Departamento) {
        val ref = db.collection("departamentos").document()
        depto.id = ref.id
        ref.set(depto).await()
    }

    /** Guarda el pago y sus avisos en una sola operación atómica. */
    suspend fun guardarPago(pago: Pago, avisos: List<AvisoReporte>) {
        val batch = db.batch()
        val ref = db.collection("pagos").document()
        pago.id = ref.id
        batch.set(ref, pago)
        for (a in avisos) {
            val r = db.collection("avisos").document()
            a.id = r.id
            batch.set(r, a)
        }
        val reciboId = pago.reciboId
        if (pago.estado == Estados.PAGADO && reciboId != null) {
            batch.update(db.collection("recibos").document(reciboId), "estado", Estados.PAGADO)
        }
        batch.commit().await()
    }

    suspend fun verificarPago(pago: Pago, aviso: AvisoReporte) {
        val batch = db.batch()
        batch.update(
            db.collection("pagos").document(pago.id),
            "estado", Estados.PAGADO,
            "fechaPago", System.currentTimeMillis()
        )
        val r = db.collection("avisos").document()
        aviso.id = r.id
        batch.set(r, aviso)
        val reciboId = pago.reciboId
        if (reciboId != null) {
            batch.update(db.collection("recibos").document(reciboId), "estado", Estados.PAGADO)
        }
        batch.commit().await()
    }

    suspend fun guardarRecibo(recibo: ReciboLuz, aviso: AvisoReporte) {
        val batch = db.batch()
        val ref = db.collection("recibos").document()
        recibo.id = ref.id
        batch.set(ref, recibo)
        val r = db.collection("avisos").document()
        aviso.id = r.id
        batch.set(r, aviso)
        batch.commit().await()
    }

    suspend fun guardarAviso(aviso: AvisoReporte) {
        val ref = db.collection("avisos").document()
        aviso.id = ref.id
        ref.set(aviso).await()
    }
}
