# Ejercicio 5. Uso de ViewBinding, ViewModel y LiveData

El ejercicio muestra la información de un alumno a partir de una lista y tiene dos botones: uno para mostrar
el siguiente alumno y otro para mostrar el alumno previo. En el proyecto se configura **ViewBinding** para que
Gradle genere la clase `ActivityMainBinding`, con la que se accede a las vistas sin usar `findViewById`.
Se crea la clase `AlumnoViewModel`, donde se guarda el alumno que se muestra en la vista y que se registra como
observable con **LiveData**; por eso, al girar la pantalla la información se conserva.

El proyecto se organiza en tres paquetes: `model` (Alumno y AlumnoRepository), `view` (MainActivity) y
`viewmodel` (AlumnoViewModel).

La aplicación utiliza los controles: **TextView**, **Button**.
Se utilizaron los objetos **ViewBinding**, **ViewModel** y **LiveData**.
