# Ejercicio 7. Consumo de un servicio API REST con Retrofit y Glide

El ejercicio consume el servicio REST de la **Dragon Ball API** (`https://dragonball-api.com/api/characters`)
con **Retrofit** y el convertidor **Gson**, que transforma el JSON en objetos Kotlin (`Personaje`, `Meta` y
`RespuestaDragonBall`). Los personajes se listan en un **RecyclerView** y la imagen de cada uno se recupera
a partir de su URL con **Glide**.

La petición se hace de forma asíncrona con `enqueue()`. Se muestra un indicador de carga, y si falla la conexión
aparece un mensaje de error con un botón para reintentar. La lista usa paginación: al llegar casi al final se
pide la siguiente página a la API (parámetros `page` y `limit`).

La lista de personajes y el estado de la carga (cargando, error, página actual) se guardan en un **ViewModel**
(`PersonajesViewModel`) y se exponen con **LiveData**; la Activity solo observa esos datos para actualizar la pantalla.
Por eso, al girar el celular no se vuelve a pedir la información a la API y la lista se conserva.

En el Manifest se declara el permiso de internet (`INTERNET`).

La aplicación utiliza los controles: **RecyclerView**, **MaterialCardView**, **ImageView**, **TextView**,
**ProgressBar**, **Button**, **Toast**.
Se utilizaron los objetos **Retrofit**, **Gson**, **OkHttpClient**, **Callback**, **Glide**, **ViewModel** y **LiveData**.
