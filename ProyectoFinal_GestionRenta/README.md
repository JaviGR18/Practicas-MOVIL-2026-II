# Gestión Renta (Android · Kotlin)

App de registro de rentas con 3 roles (administrador, encargado, inquilino): Fragments + ViewBinding +
ViewModel/LiveData + Repository, Firebase Auth (login con Google) y Firestore, cámara, GPS y mapa de OpenStreetMap (osmdroid, gratis y sin API key).
Las fotos se guardan en Base64 dentro de Firestore (sin Firebase Storage, todo en el plan gratuito Spark).

## Cómo funcionan los usuarios y roles
- Todos entran con **Iniciar sesión con Google**. No hay contraseñas.
- El **administrador** es el correo que pongas en `app/src/main/java/com/javi/gestionrenta/data/Config.kt`
  (`CORREO_ADMIN`). Ese correo siempre entra como administrador.
- El admin registra en **Usuarios** el correo de Google de cada encargado e inquilino, con su rol y su casa/depto.
  Cuando esa persona inicia sesión con ese correo, solo ve la parte de su rol.
- Un correo que no esté registrado no puede entrar.
- Internamente el id del usuario (`uid`) es su correo en minúsculas.

## Configuración (una sola vez)
1. Edita `Config.kt` y pon tu correo de Google en `CORREO_ADMIN`.
2. **Firebase → Authentication → Método de acceso → Google → Activar** (elige un correo de asistencia y guarda).
3. **Huella SHA-1 de tu Android Studio**: en la pestaña **Terminal** de Android Studio ejecuta
   `.\gradlew.bat signingReport` y copia el **SHA1** de la variante **debug**.
4. **Firebase → Configuración del proyecto → Tus apps →** tu app Android → **Agregar huella digital** → pega el SHA-1.
5. En esa misma pantalla **descarga `google-services.json`** y ponlo en la carpeta `app/`
   (debe traer un `oauth_client`; sin él el login con Google no funciona).
   **Este archivo no está en el repositorio** (está en `.gitignore`): cada quien usa el de su propio proyecto de Firebase.
6. Firestore en modo de prueba (reglas abiertas hasta la fecha que indique la consola).
7. El mapa usa OpenStreetMap (osmdroid): no necesita API key ni tarjeta, solo internet. El zoom máximo es 16.
8. Sync Project y Run, en un dispositivo/emulador con Google Play Services.

> El `applicationId` es `com.example.gestionrenta` (el mismo con el que registraste la app en Firebase).
> No lo cambies a menos que registres otra app en Firebase.

## Para probar los 3 roles
Necesitas 3 cuentas de Google en el celular (o emulador): una para el admin y dos más para un encargado y un inquilino.
1. Entra como admin → **Casas** → Nueva casa (GPS o mapa) → Agregar depto.
2. **Usuarios** → Registrar usuario: el correo del encargado (casa) y el del inquilino (casa + depto).
3. Ve a la pestaña **Perfil** → **Cerrar sesión**, y entra con la otra cuenta de Google.
4. Encargado → **Pagos** → Pago en efectivo (queda POR_VERIFICAR y llega aviso al admin). Admin → **Pagos** → Confirmar pago.
5. Admin → **Pagos** → Registrar → Nuevo recibo de luz / Pago por transferencia (con captura).
6. Encargado → **Reportes** (con foto) · Inquilino → **Avisos**, **Pagos** (pendientes y adeudos) y **Mi casa**.

## Cambios al modelo respecto a los diagramas
- `Pago.reciboId` (opcional): liga un pago de luz con su `ReciboLuz` para poder marcarlo PAGADO.
- `Usuario.uid` ahora es el correo en minúsculas (así el admin puede registrar a alguien antes de que entre por primera vez).

## Notas
- Cada rol tiene una pestaña **Perfil** con su nombre, correo y rol, y el botón para cerrar sesión.
- Fotos: la cámara toma la foto completa (FileProvider) y se reduce a 1400 px de lado mayor, JPEG a 80 %
  (baja la calidad solo si el archivo pasaría ~650 KB) para caber en el límite de 1 MiB por documento de Firestore.
