# Ejercicio 4. Uso de BottomNavigationView con Fragments

Se creó una barra de navegación inferior (**BottomNavigationView**) con tres opciones: Home, Notificaciones y
Configuración. Cuando el usuario selecciona una de ellas, en la Activity principal se muestra el **Fragment**
correspondiente a la opción seleccionada.

La barra está vinculada a un archivo de recurso de menú (`bottom_nav_menu.xml`) donde se especifican los items con
su ícono y su leyenda. En la Activity principal está la lógica que maneja los eventos de la barra, además de agregar
y quitar un **Badge** (con el número 9) en la opción Notificaciones: desaparece al entrar a esa opción.

La aplicación utiliza los controles: **BottomNavigationView**, **BadgeDrawable**, **menu**, **Fragments**,
**FragmentContainerView**. Se utilizaron los objetos **supportFragmentManager** y **Badges**.
