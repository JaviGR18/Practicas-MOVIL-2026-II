package com.javi.gestionrenta.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.javi.gestionrenta.GestionRentaApp
import com.javi.gestionrenta.R
import com.javi.gestionrenta.data.Roles
import com.javi.gestionrenta.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = (application as GestionRentaApp).repo
        val usuario = repo.usuarioGuardado()
        if (usuario == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        val rol = usuario.rol.lowercase().replaceFirstChar { it.uppercase() }
        b.toolbar.title = "${usuario.nombre} · $rol"

        val menu = when (usuario.rol) {
            Roles.ADMIN -> R.menu.menu_admin
            Roles.ENCARGADO -> R.menu.menu_encargado
            else -> R.menu.menu_inquilino
        }
        b.bottomNav.inflateMenu(menu)
        b.bottomNav.setOnItemSelectedListener { item ->
            mostrar(item.itemId)
            true
        }
        if (savedInstanceState == null) {
            b.bottomNav.selectedItemId = b.bottomNav.menu.getItem(0).itemId
        }
    }

    fun cerrarSesion() {
        lifecycleScope.launch {
            try {
                CredentialManager.create(this@MainActivity).clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                // si falla limpiar el estado de Google, igual cerramos la sesión de la app
            }
            (application as GestionRentaApp).repo.cerrarSesion()
            startActivity(Intent(this@MainActivity, LoginActivity::class.java))
            finish()
        }
    }

    private fun mostrar(itemId: Int) {
        val fragment: Fragment = when (itemId) {
            R.id.nav_casas -> CasasFragment()
            R.id.nav_pagos -> PagosFragment()
            R.id.nav_avisos -> AvisosFragment()
            R.id.nav_usuarios -> UsuariosFragment()
            R.id.nav_perfil -> PerfilFragment()
            else -> MiCasaFragment()
        }
        supportFragmentManager.beginTransaction().replace(R.id.container, fragment).commit()
    }
}
