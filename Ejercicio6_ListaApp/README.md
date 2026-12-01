# Ejercicio 6. Uso de RecyclerView, Glide y CollapsingToolbar

El ejercicio muestra el uso de **RecyclerView** para listar una serie de alumnos; cada alumno contiene un
identificador, su nombre, su matrícula y la dirección (URL) de su imagen. La imagen se recupera a partir de la
URL utilizando **Glide**, y mientras carga (o si falla) se muestra un ícono por defecto.

Cada elemento de la lista utiliza el componente *MaterialCardView* como contenedor, en donde se agregaron los
controles *ImageView* y *TextView*. También se agregó la barra de aplicación *CollapsingToolbar*, que se
reduce (colapsa) al moverse a lo largo de la lista de alumnos.

Se agregó un evento de clic que muestra un mensaje con el control **Snackbar** cada vez que se toca un alumno,
y un botón flotante (**FloatingActionButton**) para agregar alumnos nuevos a la lista. La lista se conserva
al girar la pantalla.

La aplicación utiliza los controles: **RecyclerView**, **MaterialCardView**, **CollapsingToolbarLayout**,
**ImageView**, **TextView**, **FloatingActionButton**, **Snackbar**.
Se utilizaron los objetos **Adapter**, **ViewHolder**, **LinearLayoutManager** y **Glide**.
