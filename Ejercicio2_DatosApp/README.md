# Ejercicio 2. Captura de datos entre Activities

La Activity principal tiene un botón que abre una segunda Activity donde se capturan el nombre, la matrícula
y el correo electrónico. Al apretar **Aceptar** los datos regresan a la Activity principal (con
`registerForActivityResult`), que los muestra en pantalla. Si algún campo está vacío aparece un mensaje
temporal (**Toast**), y también se valida que el correo tenga un formato correcto.

Muestra el ciclo de vida de la Activity principal mediante los métodos *callback* `onCreate()`, `onStart()`,
`onRestart()`, `onResume()`, `onPause()`, `onStop()` y `onDestroy()`, con mensajes `Log.d()`.
El estado (los datos mostrados) se guarda y recupera en `onSaveInstanceState()` y `onRestoreInstanceState()`
mediante el objeto *Bundle*, así que se conserva al girar la pantalla.

La aplicación utiliza los controles: **LinearLayout**, **TextView**, **EditText**, **Button**, **Toast**.
Se utilizaron los objetos **Intent**, **ActivityResultContracts** y **Bundle**.
