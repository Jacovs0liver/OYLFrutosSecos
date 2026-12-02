# OYL Frutos Secos · Corrección EFT

DSY1105, sección 004D. La rama local `correccion-eft` procede de `revision-control3` en `5e7d337`.

## Arranque en Windows

1. Descomprime el ZIP. Necesitas Java 17 en PATH, Python 3 y Android SDK Platform Tools.
2. En PowerShell, desde la carpeta del ZIP descomprimido, ejecuta `py -3 iniciar.py`. El lanzador abre los cinco JAR y espera a que respondan las rutas. Abre [Eureka](http://127.0.0.1:8761) y la [ficha de almendras](http://127.0.0.1:8080/api/catalogo/1).
3. Conecta el HONOR por USB y acepta la depuración. Desde la terminal de Android Studio o una segunda PowerShell ejecuta:

~~~powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l
& $adb reverse tcp:8080 tcp:8080
& $adb install -r .\OYL-EFT.apk
~~~

Agrega `-s SERIAL` después de `$adb` si hay más de un dispositivo. El APK conserva el identificador `cl.oyl.frutossecos.revision`. Si Android informa incompatibilidad de firma, conserva la instalación actual y utiliza un emulador o firma la EFT con la llave que se usó en ese HONOR.

Ctrl+C detiene los cinco procesos. Los archivos y registros quedan en `demo`. Relanza desde la misma carpeta. Para recuperar datos de Control 3, con los servicios detenidos copia el respaldo de los archivos H2 `catalogo.mv.db` y `retiros.mv.db` a `demo/datos`. Usa una copia de ensayo. El perfil remoto se crea al volver a entrar en Android con el cliente original. La compra conserva el identificador de sesión local anterior.

## Arquitectura

![Arquitectura EFT](evidencias/arquitectura.png)

| Componente | Puerto | Responsabilidad y persistencia |
|---|---:|---|
| Eureka | 8761 | Registra instancias y puertos. |
| Gateway | 8080 | Punto de entrada de Retrofit. Enruta por nombre de servicio mediante Eureka. |
| Usuarios | 8083 | Guarda el perfil comercial del cliente en `usuarios.mv.db`. El acceso local y los formularios siguen en Room. |
| Catálogo | 8082 | Consulta fichas en Productos utilizando su nombre de servicio. Guarda puntos de retiro en `retiros.mv.db`. |
| Productos | 8081 | CRUD, inventario, pedidos, estados y avisos. Guarda sus tablas en `catalogo.mv.db`, el nombre histórico del archivo. Consulta Usuarios antes de comprar. |

Antes, Android hablaba directamente con los puertos 8081 y 8082 y había dos servicios. Ahora Android usa 8080 para el backend OYL y las llamadas internas utilizan descubrimiento. La API pública de feriados Nager.Date conserva su URL. Los tres servicios de negocio abren archivos H2 distintos. Los servicios escuchan en loopback para la demostración por USB. La cuenta de administrador académica se conserva.

## Demostración de la compra

1. Muestra el listado de instancias UP y abre la ficha por el gateway. En Android Studio pulsa Shift dos veces y busca `RetrofitInstance`. Muestra la URL única.
2. Como administrador, crea y edita un producto. Desde cliente, anota su stock, agrega dos unidades y acepta la compra. Muestra el número de pedido y el descuento. En administración, cambia su estado y comprueba el stock. La baja lógica conserva el historial.
3. Abre `OylRepository.comprar`, `VentasController.comprar`, `ClientesRemotos.verificar` y `Comercio.comprar`. El perfil se verifica antes de tocar inventario. La transacción de Productos escribe el pedido, sus líneas, el descuento y los movimientos. El UUID de solicitud devuelve el mismo pedido cuando se reintenta.
4. Detén y vuelve a arrancar desde la misma carpeta. Muestra el producto y el pedido. `evidencias/integracion.txt` incluye la caída de Usuarios y el reinicio total sobre bases temporales.
5. Abre el detalle y la opción de retiro para mostrar el catálogo y la API de feriados. Las fuentes de Android conservan las pantallas, recursos, QR, cámara y mapa del proyecto anterior.

## Prueba Firebase en el HONOR

La APK incorpora la configuración cliente del `google-services.json` adjunto. La configuración se verificó en el APK y desde Android. Para regenerar, pon el archivo original en `android/app` (ignorado por Git) y compila `assembleRelease` con `OYL_ALMACEN` y `OYL_CLAVE_FIRMA` en tu terminal. La llave y su contraseña quedan en el respaldo privado de firma.

Antes de ejecutar el lanzador, configura en esa misma PowerShell el ID del proyecto y la ubicación local del archivo privado de la cuenta de servicio autorizada para FCM HTTP v1:

~~~powershell
$env:OYL_FIREBASE_PROJECT = "<ID de tu proyecto>"
$env:GOOGLE_APPLICATION_CREDENTIALS = "<ruta absoluta al archivo privado en tu PC>"
py -3 iniciar.py
~~~

Entra como cliente en el HONOR, activa los avisos del perfil y concede el permiso del sistema. Deja un pedido pendiente, pulsa Inicio y cambia el estado desde un segundo Android con sesión de administrador. Busca la notificación en la bandeja del HONOR antes de volver a abrir la aplicación. Cuando conectes un emulador y el HONOR al mismo PC, configura el túnel 8080 en ambos con su número de serie.

`demo/productos.log` registra si hay un dispositivo asociado y si Google aceptó o rechazó el mensaje. Para consultar Android utiliza `& $adb logcat -s OYL`. El aviso en la bandeja acredita recepción. La inicialización del SDK, el canal local y el estado de envío en servidor son comprobaciones distintas. La causa de los avisos anteriores no pudo establecerse con los registros disponibles.

## Pruebas e historial

- Backend desde `backend`: `mvn clean package`.
- Integración desde la raíz y con la demo detenida: `py -3 pruebas/flujo.py`.
- Android desde `android`: `.\gradlew.bat coberturaLogica` y `.\gradlew.bat connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.servidores=1`. Para las pruebas contra servicios reales inicia la demo, configura el túnel y define `OYL_PROBAR_SERVICIOS=1` y `OYL_PROBAR_CALENDARIO=1` en PowerShell.
- Informe de cobertura: `evidencias/cobertura/html/index.html`. La medición corresponde a líneas de datos, dominio y estado de presentación. El archivo `evidencias/resultados.txt` registra pruebas y SHA-256 del APK.
- Historial desde el ZIP: `git clone -b correccion-eft OYL-EFT.bundle OYL-Local`.
- [Tablero de Trello EFT](https://trello.com/b/GaPVv0hk/oyl-frutos-secos-eft).

## Fuentes del curso y decisiones técnicas

El feedback del 2 de diciembre establece Gateway, Eureka, tres servicios y bases separadas. La pauta EFT 077 pide microservicios funcionales con persistencia, la 074 establece las pruebas de lógica y la API externa y la clase 067 enseña Retrofit y CRUD. La clase menciona PostgreSQL y permite utilizar otra base. El ejemplo 107 aporta las interfaces y DTO del cliente. El correo «Horario y condiciones ET y solicitudes de VcM» pide llegar con frontend y backend preparados. En las fuentes accesibles no se identificó un POM docente de DSY1105 que fije las versiones exactas de Cloud ni un motor obligatorio. Se conservaron Java 17, Spring Boot 3.5.4, JdbcClient y H2 archivo. Spring Cloud 2025.0.0 se eligió por compatibilidad, con Eureka y Gateway WebFlux. El lanzador usa procesos Java locales.

## Resultados de esta compilación

17 pruebas JVM Android, 11 instrumentadas en API 28 y 11 de Spring Boot aprobadas. Cobertura de lógica 511/564 (90,60 %). La integración verificó el registro Eureka, CRUD por Gateway, compra, descuento, reintento, actualización del pedido y persistencia tras reiniciar los cinco JAR. Al detener Usuarios, una compra nueva devolvió HTTP 503 sin cambiar los pedidos ni el stock. El APK firmado abrió en el emulador. La prueba FCM en segundo plano queda pendiente en el HONOR con el servidor autorizado para enviar. La instalación en Windows queda pendiente de ensayo físico.
