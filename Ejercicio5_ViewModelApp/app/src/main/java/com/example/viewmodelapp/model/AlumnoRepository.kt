package com.example.viewmodelapp.model

// Fuente de datos: guarda la lista de alumnos y la posición del alumno actual
class AlumnoRepository {

    companion object {
        private var cursor = 0

        private val listaAlumnos = mutableListOf(
            Alumno(1, "Ana López", "2024001", "ana.lopez@ejemplo.com"),
            Alumno(2, "Carlos Ramírez", "2024002", "carlos.ramirez@ejemplo.com"),
            Alumno(3, "María Hernández", "2024003", "maria.hernandez@ejemplo.com"),
            Alumno(4, "Luis García", "2024004", "luis.garcia@ejemplo.com"),
            Alumno(5, "Sofía Martínez", "2024005", "sofia.martinez@ejemplo.com")
        )

        fun actual(): Alumno = listaAlumnos[cursor]

        fun siguiente(): Alumno {
            cursor = (cursor + 1) % listaAlumnos.size
            return listaAlumnos[cursor]
        }

        fun previo(): Alumno {
            cursor = (cursor - 1 + listaAlumnos.size) % listaAlumnos.size
            return listaAlumnos[cursor]
        }
    }
}
