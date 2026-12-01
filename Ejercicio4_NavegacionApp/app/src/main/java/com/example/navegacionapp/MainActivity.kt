package com.example.navegacionapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    // Guía: https://github.com/material-components/material-components-android/blob/master/docs/components/BottomNavigation.md
    private val homeFragment = HomeFragment()
    private val notificacionesFragment = NotificacionFragment()
    private val settingFragment = SettingFragment()

    private lateinit var bottomBar: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomBar = findViewById(R.id.bottomNav)

        // Al abrir la app se muestra el fragmento Home
        // (al girar la pantalla, el sistema restaura el fragmento y el badge)
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.fragmentContainer, homeFragment)
                .commit()

            // Agrega un pequeño número en el ícono de Notificaciones
            val badge = bottomBar.getOrCreateBadge(R.id.notificacion)
            badge.number = 9
            badge.setVisible(true)
        }

        // Al seleccionar una opción se muestra el fragmento correspondiente
        bottomBar.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.home -> {
                    supportFragmentManager
                        .beginTransaction()
                        .replace(R.id.fragmentContainer, homeFragment)
                        .commit()
                    true
                }
                R.id.notificacion -> {
                    // Al entrar a Notificaciones se quita el badge
                    if (bottomBar.getBadge(R.id.notificacion) != null) {
                        bottomBar.removeBadge(R.id.notificacion)
                    }
                    supportFragmentManager
                        .beginTransaction()
                        .replace(R.id.fragmentContainer, notificacionesFragment)
                        .commit()
                    true
                }
                R.id.configuracion -> {
                    supportFragmentManager
                        .beginTransaction()
                        .replace(R.id.fragmentContainer, settingFragment)
                        .commit()
                    true
                }
                else -> false
            }
        }

        // Si se toca la opción que ya está activa, no se vuelve a crear el fragmento
        bottomBar.setOnItemReselectedListener { }
    }
}
