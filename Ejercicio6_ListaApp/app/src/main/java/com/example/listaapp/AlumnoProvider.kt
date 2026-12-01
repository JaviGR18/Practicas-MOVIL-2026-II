package com.example.listaapp

import android.net.Uri

// Proveedor de datos: genera la lista inicial de alumnos
object AlumnoProvider {

    private val nombres = listOf(
        "Ana López", "Carlos Ramírez", "María Hernández", "Luis García",
        "Sofía Martínez", "Jorge Torres", "Valeria Flores", "Diego Sánchez",
        "Fernanda Cruz", "Miguel Ortiz", "Daniela Morales", "Andrés Vargas",
        "Paola Reyes", "Ricardo Mendoza", "Camila Castillo"
    )

    // Imagen con las iniciales del alumno; Glide la descarga a partir de esta URL
    fun urlAvatar(nombre: String): String =
        "https://api.dicebear.com/9.x/initials/png?size=128&seed=${Uri.encode(nombre)}"

    fun crearLista(): MutableList<Alumno> =
        nombres.mapIndexed { i, nombre ->
            Alumno(
                id = i + 1,
                nombre = nombre,
                matricula = (2024001 + i).toString(),
                url = urlAvatar(nombre)
            )
        }.toMutableList()
}
