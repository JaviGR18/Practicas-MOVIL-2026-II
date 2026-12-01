# Ejercicio 3. Lanzar otras aplicaciones con Intents implícitos

La Activity principal tiene botones que, mediante **Intents implícitos**, lanzan otras aplicaciones del
dispositivo: el navegador, el correo electrónico (con destinatario, asunto y texto), el marcador de teléfono
y un mapa. También se muestran las formas de compartir texto: abrir WhatsApp Web, abrir directamente la
aplicación de WhatsApp (se avisa si no está instalada), el Agente de Resolución de Intent (`ACTION_SEND`)
y **Android Sharesheet** (`Intent.createChooser`).

Si ninguna aplicación puede atender la acción, se captura `ActivityNotFoundException` y se avisa con un **Toast**.
En el Manifest se declara `<queries>` para que, desde Android 11, la aplicación pueda ver y lanzar otras aplicaciones.

La aplicación utiliza los controles: **ScrollView**, **LinearLayout**, **TextView**, **Button**, **Toast**.
Se utilizaron los objetos **Intent** (implícitos) y **Uri**.
