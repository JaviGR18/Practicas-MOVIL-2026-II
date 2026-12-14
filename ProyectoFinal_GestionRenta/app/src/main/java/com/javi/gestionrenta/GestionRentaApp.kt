package com.javi.gestionrenta

import android.app.Application
import com.javi.gestionrenta.data.GestionRentaRepository

class GestionRentaApp : Application() {
    val repo: GestionRentaRepository by lazy { GestionRentaRepository(this) }
}
