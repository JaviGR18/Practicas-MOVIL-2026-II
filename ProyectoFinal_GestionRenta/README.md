# Gestión Renta (Android · Kotlin)

App de registro de rentas con 3 roles (administrador, encargado, inquilino), basada en los diagramas
de la Etapa 1: Fragments + ViewBinding + ViewModel/LiveData + Repository, Firebase Auth y Firestore,
cámara, GPS y Google Maps. Las fotos se guardan en Base64 dentro de Firestore (sin Firebase Storage).

## Para probarla (una sola vez)

1. **Firebase**: en https://console.firebase.google.com crea un proyecto y agrega una app Android con el
   paquete `com.javi.gestionrenta`. Descarga `google-services.json` y ponlo en `app/`.
2. **Authentication** → Método de acceso → activa **Correo electrónico/contraseña**.
3. **Firestore Database** → Crear base de datos → **modo de prueba** (reglas abiertas por 30 días;
   solo para probar, no para producción).
4. **Google Maps**: en Google Cloud activa **Maps SDK for Android**, crea una API key y pégala en
   `app/src/main/res/values/strings.xml` (`google_maps_key`). Sin la key el mapa sale en blanco,
   pero el GPS y el resto de la app funcionan.
5. Abre la carpeta en Android Studio (Koala o más nuevo), espera el Gradle Sync y dale Run.
   Usa un dispositivo con Google Play Services (emulador "Google Play" o un celular).

## Primer recorrido

1. Pantalla de login: escribe correo y contraseña (6+ caracteres) y toca **Crear cuenta de administrador**.
2. Admin → **Casas** → Nueva casa (elige GPS o toca el mapa) → **Agregar depto**.
3. Admin → **Usuarios** → Asignar usuario: crea un encargado (casa) y un inquilino (casa + depto).
   Crear estas cuentas NO cierra la sesión del admin (se usa una segunda instancia de FirebaseApp).
4. Cierra sesión (arriba a la derecha) y entra con el encargado: **Pagos** → Pago en efectivo.
   Queda POR_VERIFICAR y le llega aviso al admin. El admin lo confirma en **Pagos** y al inquilino le llega aviso.
5. Admin → **Pagos** → Registrar → Nuevo recibo de luz / Pago por transferencia (con captura).
6. Encargado → **Reportes** (con foto) · Inquilino → **Avisos**, **Pagos** (pendientes y adeudos) y **Mi casa**.

## Cambios al modelo respecto a los diagramas
- `Pago.reciboId` (opcional): liga un pago de luz con su `ReciboLuz` para poder marcarlo PAGADO.
- Botón "Crear cuenta de administrador" en el login, para poder arrancar sin tener que sembrar la base.

## Notas
- Fotos: la cámara toma la foto a resolución completa (con FileProvider) y se reduce a 1400 px de lado mayor,
  JPEG a 80 % (baja la calidad solo si el archivo pasaría ~650 KB). Así queda legible y cabe en el límite de 1 MiB
  por documento de Firestore. Todo dentro del plan gratuito (Spark); no se usa Firebase Storage.
