# Ejercicio 1. Login con dos Activities

La aplicación muestra una Activity de Login con los campos usuario y contraseña. Si alguno está vacío
aparece un mensaje temporal (**Toast**); si los datos son incorrectos también se avisa con un Toast.
Cuando son correctos, mediante un **Intent explícito** se abre la segunda Activity (enviándole el usuario)
con el mensaje "Haz ingresado a la aplicación". En la segunda Activity, un botón regresa a la Activity previa.

Credenciales de prueba (constantes en `MainActivity`): usuario `admin`, contraseña `1234`.

La aplicación utiliza los controles: **LinearLayout**, **TextView**, **EditText**, **Button**, **Toast**.
Se utilizaron los objetos **Intent** (explícito) y **companion object** para las constantes.
