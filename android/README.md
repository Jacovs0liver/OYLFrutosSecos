# OYL Frutos Secos

Desarrollo de Aplicaciones Móviles, DSY1105, sección 004D. Proyecto Dark Minimal con Kotlin, Compose, Material 3 y Room/SQLite. El alta de clientes, el pago simulado, el descuento de stock, el historial de pedidos, cámara, QR y mapas provienen de la aplicación base.

## Ejecutar en el HONOR

1. Descomprimir los dos proyectos en carpetas distintas. Abrir en Android Studio la carpeta que contiene settings.gradle.kts. Conservar el JDK integrado y el SDK 36. El wrapper fija Gradle 8.14.3.
2. Levantar los servicios de catálogo y retiros siguiendo el README del backend. Desde el navegador del PC comprobar http://127.0.0.1:8081/api/productos/1 y http://127.0.0.1:8082/api/puntos.
3. Conectar el HONOR por USB con depuración habilitada y aceptar la autorización del PC. En PowerShell, con un único dispositivo conectado:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l
& $adb reverse tcp:8081 tcp:8081
& $adb reverse tcp:8082 tcp:8082
& $adb reverse --list
```

Si Android Studio utiliza otro SDK, tomar su ruta de SDK Manager. Con varios dispositivos, añadir -s y el identificador del HONOR antes de reverse en cada comando. Repetir los túneles después de reconectar el cable.

4. Desde la carpeta Android, con los servidores activos:

```powershell
$env:OYL_PROBAR_SERVICIOS = "1"
.\gradlew.bat testDebugUnitTest assembleDebug assembleDebugAndroidTest
```

La variable activa la prueba de Retrofit con los dos servidores reales del PC. Sin ella, JUnit omite únicamente esa prueba.
5. Ejecutar app en el HONOR con Run. Para actualizar conservando los datos, usar la misma firma que la app ya instalada. Si Android informa INSTALL_FAILED_UPDATE_INCOMPATIBLE, detener la instalación; utilizar la llave original o realizar la prueba en un dispositivo alternativo.
6. Ejecutar las pruebas instrumentadas desde la misma terminal:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

## Recorrido

- Administrador de prueba: rol Administrador, alias admin, clave 123. Para una compra, registrar o usar un cliente.
- Abrir la ficha de Almendras naturales. Con servicio disponible aparece «Fuente: servicio OYL». Si la ficha central difiere en descripción o presentación, se muestran ambos datos. Los productos creados solo en el teléfono siguen disponibles.
- Abrir Tiendas y retiro. Comparar los nombres con el JSON del puerto 8082. Detener ese servicio y volver a abrir el mapa: aparece el aviso de conexión y se utilizan los puntos locales. Levantar el servicio y tocar Reintentar.
- Anotar stock y carrito antes de comprar. Rechazar el pago: revisar que el carrito y el stock conservan sus cantidades. Aceptar: revisar el pedido y el descuento por la cantidad comprada. Cerrar y reabrir para comprobar persistencia. Probar QR, cámara y permisos en el HONOR.

## Correspondencia con el material docente

Del 107 se adaptaron las interfaces Retrofit con @GET y @Path, el singleton RetrofitInstance y Gson. Del 108 proceden la inyección del servicio en el repositorio, StateFlow en el ViewModel, MockK/Kotest, tiempo de corrutinas controlado y Compose con API simulada. El modelo FichaProducto y las consultas de OYL sustituyen a Post. Los endpoints de lectura alimentan las dos pantallas existentes. Room conserva las operaciones de venta. Los dos servicios Spring Boot con JDBC y H2 son una implementación para OYL; el servidor entregado en el 107 utiliza Flask.

## Firma de entrega

En Android Studio abrir Build → Generate Signed App Bundle or APK → APK → app. Seleccionar la llave de release y su alias, elegir release y crear la APK. Guardar la llave fuera de ambos proyectos. Tomar la captura de configuración solicitada, ocultando claves y contraseñas. Verificar el archivo con apksigner verify --verbose --print-certs y probar la instalación en un dispositivo de firma compatible. La APK debug tiene una identidad de desarrollo.

También puedes firmar la release ya compilada desde PowerShell. Copia OYL-release-sin-firmar.apk al directorio actual y adapta la ruta del almacén y el alias. apksigner pedirá las contraseñas en la terminal.

```powershell
$firma = "$env:LOCALAPPDATA\Android\Sdk\build-tools\35.0.0\apksigner.bat"
& $firma sign --ks "C:\ruta\oyl.jks" --ks-key-alias "ALIAS_REAL" --out OYL-release-firmada.apk OYL-release-sin-firmar.apk
& $firma verify --verbose --print-certs OYL-release-firmada.apk
```

## Alcance del Control 3 en 004D

Las clases 043, 055 y 063 explican las funciones de la base Android, los formularios y la persistencia local. La 067 demuestra el consumo REST y la 070 distingue planificación y pruebas. En la 073 se muestra el proceso de firma. En el historial de GitHub se identificó la publicación Dark Minimal y la limpieza posterior del README y documentación interna. La copia local fue la base de esta entrega.

La clase 070 comenta Trello al hablar de guías y del examen transversal. El correo de Control 3 del 17 de noviembre (hora de Santiago) pide expresamente una foto del tablero con las tareas en README.docx. Falta incorporar la evidencia real del equipo. La pauta del Parcial 2 disponible corresponde a la etapa anterior; el texto original de la rúbrica genérica del Control 3 no pudo verificarse. El correo del 20 de noviembre precisa que el video individual debe mostrar frontend, backend y el resultado en funcionamiento. En AVA, los fuentes, la APK y el Word van en Parcial 4; el video, en Parcial 5.

## Verificación de esta revisión

Gradle 8.14.3 compiló debug, release y la APK de pruebas. Pasaron 11 pruebas JVM (6 de validación, 2 del repositorio, 2 del ViewModel y 1 con Retrofit contra los JAR activos). En este entorno MockK requirió precargar el agente Byte Buddy de su propia dependencia en la JVM de pruebas. En el emulador Android 9/API 28 pasaron las 7 instrumentadas: EstadoConsultaTest (1), PersistenciaTest (4) y ProductoQrTest (2). Las pruebas de QR validan el texto recibido; la lectura óptica requiere la cámara y Servicios de Google Play.

Los dos módulos Spring pasaron 6 pruebas HTTP en total. Los JAR se arrancaron dos veces en el mismo directorio: el listado y el detalle respondieron con HTTP 200 y un ID ausente con HTTP 404 en ambos servicios. Las semillas mantuvieron 9 fichas y 2 puntos al reiniciar.

En la APK debug instalada en el emulador se recorrieron Bienvenida → Catálogo → Almendras naturales y Bienvenida → Tiendas y retiro. Con adb reverse activo, ambas pantallas mostraron «Fuente: servicio OYL». El detalle mostró $3.490 y 25 unidades de la semilla local; el mapa mostró el punto Santiago Centro con su horario. Esta comprobación valida la consulta y el contenido mostrado. La ubicación GPS, las teselas en el HONOR y la captura óptica de QR se revisan en el teléfono.
