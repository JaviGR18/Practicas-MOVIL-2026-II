package com.javi.gestionrenta.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.javi.gestionrenta.data.Casa
import com.javi.gestionrenta.databinding.ActivityMapaBinding
import com.javi.gestionrenta.util.toast
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import java.io.File

/**
 * Mapa con OpenStreetMap (osmdroid): gratis, sin API key y sin tarjeta.
 * Dos modos:
 *  - "elegir": el admin pone un pin tocando el mapa o con su GPS y devuelve lat/lng.
 *  - "ver": muestra el marcador de una o varias casas.
 */
class MapaActivity : AppCompatActivity() {

    companion object {
        fun intentElegir(ctx: Context): Intent =
            Intent(ctx, MapaActivity::class.java).putExtra("modo", "elegir")

        fun intentVer(ctx: Context, casas: List<Casa>, foco: Int): Intent =
            Intent(ctx, MapaActivity::class.java)
                .putExtra("modo", "ver")
                .putStringArrayListExtra("nombres", ArrayList(casas.map { it.nombre }))
                .putExtra("lats", casas.map { it.latitud }.toDoubleArray())
                .putExtra("lngs", casas.map { it.longitud }.toDoubleArray())
                .putExtra("foco", foco)
    }

    private lateinit var b: ActivityMapaBinding
    private var marcador: Marker? = null
    private var elegida: GeoPoint? = null
    private val modoElegir: Boolean get() = intent.getStringExtra("modo") == "elegir"

    private val pedirPermiso =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (concedido) obtenerGps() else toast("Sin permiso de ubicación no se puede usar el GPS; puedes tocar el mapa")
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configuración de osmdroid: identificarse y guardar el caché dentro de la app (sin permisos de almacenamiento)
        Configuration.getInstance().apply {
            userAgentValue = "GestionRentaApp/1.0 (Android; proyecto escolar)"
            osmdroidBasePath = File(cacheDir, "osmdroid")
            osmdroidTileCache = File(cacheDir, "osmdroid/tiles")
            tileDownloadThreads = 2   // OpenStreetMap pide no abusar de conexiones
            tileFileSystemThreads = 2
        }

        b = ActivityMapaBinding.inflate(layoutInflater)
        setContentView(b.root)
        title = if (modoElegir) "Elegir ubicación" else "Ubicación"

        // Mapa de OpenStreetMap. Se limita el zoom a 16 porque en los niveles más cercanos el servidor lo bloquea
        b.map.setTileSource(TileSourceFactory.MAPNIK)
        b.map.overlays.add(CopyrightOverlay(this))
        b.map.setMultiTouchControls(true)
        b.map.minZoomLevel = 5.0
        b.map.maxZoomLevel = 16.0

        if (modoElegir) {
            b.panel.visibility = View.VISIBLE
            b.map.controller.setZoom(11.0)
            b.map.controller.setCenter(GeoPoint(19.4326, -99.1332))
            b.map.overlays.add(MapEventsOverlay(object : MapEventsReceiver {
                override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                    poner(p)
                    return true
                }

                override fun longPressHelper(p: GeoPoint): Boolean = false
            }))
            b.btnGps.setOnClickListener {
                val ok = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED
                if (ok) obtenerGps() else pedirPermiso.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
            b.btnGuardar.setOnClickListener {
                val p = elegida
                if (p == null) {
                    toast("Primero pon el pin en el mapa o usa tu GPS")
                } else {
                    setResult(RESULT_OK, Intent().putExtra("lat", p.latitude).putExtra("lng", p.longitude))
                    finish()
                }
            }
        } else {
            mostrarCasas()
        }
    }

    private fun mostrarCasas() {
        val nombres = intent.getStringArrayListExtra("nombres") ?: arrayListOf()
        val lats = intent.getDoubleArrayExtra("lats") ?: DoubleArray(0)
        val lngs = intent.getDoubleArrayExtra("lngs") ?: DoubleArray(0)
        val foco = intent.getIntExtra("foco", 0)
        if (nombres.isEmpty()) return

        val puntos = nombres.indices.map { GeoPoint(lats[it], lngs[it]) }
        puntos.forEachIndexed { i, p ->
            val mk = Marker(b.map).apply {
                position = p
                title = nombres[i]
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            b.map.overlays.add(mk)
            if (i == foco) mk.showInfoWindow()
        }

        if (puntos.size == 1) {
            b.map.controller.setZoom(16.0)
            b.map.controller.setCenter(puntos[0])
        } else {
            val f = puntos[foco.coerceIn(0, puntos.size - 1)]
            b.map.controller.setZoom(15.0)
            b.map.controller.setCenter(f)
            // Se ajusta el zoom para ver todas las casas, cuando el mapa ya tiene tamaño
            b.map.post {
                b.map.zoomToBoundingBox(BoundingBox.fromGeoPoints(puntos), false, 150)
            }
        }
    }

    private fun poner(p: GeoPoint) {
        elegida = p
        marcador?.let { b.map.overlays.remove(it) }
        marcador = Marker(b.map).apply {
            position = p
            title = "Casa"
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        }
        b.map.overlays.add(marcador)
        b.map.invalidate()
        b.tvCoords.text = "Ubicación: %.5f, %.5f".format(p.latitude, p.longitude)
    }

    @SuppressLint("MissingPermission")
    private fun obtenerGps() {
        LocationServices.getFusedLocationProviderClient(this)
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    val p = GeoPoint(loc.latitude, loc.longitude)
                    poner(p)
                    b.map.controller.setZoom(16.0)
                    b.map.controller.animateTo(p)
                } else {
                    toast("No se pudo obtener la ubicación. Enciende el GPS e inténtalo otra vez")
                }
            }
            .addOnFailureListener { toast("Error al obtener el GPS: ${it.message}") }
    }

    override fun onResume() {
        super.onResume()
        b.map.onResume()
    }

    override fun onPause() {
        b.map.onPause()
        super.onPause()
    }
}
