# OYL Frutos Secos · Revisión Control 3

DSY1105 Desarrollo de Aplicaciones Móviles, sección 004D. Oliver Jacobs. Revisión posterior a la entrega. La carpeta android contiene el proyecto Android Studio y backend el proyecto Maven con catálogo y retiros. La aplicación de revisión se instala junto con la anterior en el teléfono. Mantiene el diseño, las fotos, los roles, el QR, el mapa y el pago simulado.

## Ejecutar desde Windows

1. Descomprime los ZIP de fuentes. Abre **Android Studio** en la carpeta que contiene settings.gradle.kts. Usa JDK 17, SDK 36 y el wrapper incluido. Los JAR ejecutables del paquete permiten iniciar Spring aunque no tengas Maven.
2. Crea una carpeta para la demostración en el PC. Copia allí catalogo-1.0.0.jar y retiros-1.0.0.jar. Abre **dos PowerShell en esa carpeta**. Ejecuta un comando en cada una.

~~~powershell
java -jar catalogo-1.0.0.jar
java -jar retiros-1.0.0.jar
~~~

3. Comprueba en el navegador http://127.0.0.1:8081/api/productos/1 y http://127.0.0.1:8082/api/puntos. Catálogo guarda productos, stock, pedidos, líneas, movimientos y avisos en datos/catalogo.mv.db. Retiros guarda los puntos en datos/retiros.mv.db. Los scripts schema.sql y data.sql se ejecutan al arrancar. Reinicia siempre en la misma carpeta para recuperar tus datos.
4. Enchufa el HONOR por USB, acepta la depuración y usa una tercera PowerShell.

~~~powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l
& $adb reverse tcp:8081 tcp:8081
& $adb reverse tcp:8082 tcp:8082
& $adb reverse --list
& $adb install -r .\OYL-Revision.apk
~~~

   Ajusta la ruta del APK o ejecuta desde la carpeta que lo contiene. Abre **OYL Frutos Secos · Revisión**. Con varios dispositivos, agrega `-s SERIAL` antes de cada operación. La variante debug de Android Studio y la release de revisión pueden tener claves diferentes. Usa el emulador para debug si el HONOR ya tiene la release.
5. Para compilar Spring desde las fuentes, ejecuta `mvn clean package` desde backend con Maven 3.9 y JDK 17. Cada carpeta target tendrá su JAR.

## Mostrar una compra en la defensa

1. Entra como administrador de demostración, alias **admin**, clave **123**. Anota el stock real de un producto activo en Inventario y en la URL del producto. Crea un producto de prueba, edítalo y usa **Retirar del catálogo** para demostrar el DELETE lógico. La baja conserva el historial y la edición de la ficha permite reactivarlo.
2. Registra un cliente académico en esta copia. Agrega dos unidades de un producto con existencia suficiente. En Confirmar pedido, la modalidad de retiro muestra el próximo feriado publicado para Chile. Requiere internet en el teléfono; si el calendario falla, el cliente puede continuar.
3. Pulsa Rechazar compra y verifica el carrito. Acepta después y anota el número de pedido. Actualiza la URL del producto en el PC: el stock debe bajar dos unidades. Cierra y vuelve a abrir la app. Revisa el pedido como cliente y después como administrador. Avanza el estado y comprueba que el stock se mantiene.
4. Para la demostración con dos equipos, conecta cada uno por USB y repite ambos túneles por número de serie. Con el administrador abierto en un dispositivo y un cliente en el otro, acepta el permiso de notificaciones si Android lo solicita. Comprueba el aviso de pedido nuevo, accede a la bandeja y cambia el estado. El cliente recibe su actualización.
5. Abre el historial Git de la rama revision-control3 y el tablero privado de revisión. Muestra el cambio correspondiente a cada tarjeta. El paquete Git permite trabajar localmente con el historial anterior sin escribir en el repositorio evaluado.

## Qué hace cada capa

La vista Pago llama a OylViewModel.comprar. OylRepository envía una Compra mediante VentasApi y conserva su clave de solicitud para los reintentos. VentasController delega en Comercio.comprar. Dentro de una transacción se verifican precio y existencia, se actualiza el stock y se insertan cabecera, líneas, movimientos y avisos. Una petición repetida conserva el número de pedido. El cliente borra su carrito al recibir confirmación. La lectura de precios, pedidos y stock para los demás dispositivos sale de Spring. Room conserva perfiles, sesión, carrito, fotos locales y caché del catálogo en oyl.db. El token de cada perfil de cliente identifica su historial en ese dispositivo. Es un entorno académico por USB con los servidores enlazados a 127.0.0.1.

| Servicio | Rutas |
|---|---|
| Catálogo, 8081 | GET /api/productos, GET /api/productos/{id}, POST /api/productos, PUT y DELETE /api/productos/{id} |
| Inventario, 8081 | POST /api/productos/{id}/movimientos, GET /api/movimientos |
| Pedidos, 8081 | POST y GET /api/pedidos, PUT /api/pedidos/{id}/estado |
| Avisos, 8081 | GET /api/avisos?desde=0&esperar=true, PUT /api/dispositivos |
| Retiros, 8082 | GET /api/puntos, GET /api/puntos/{id} |
| Calendario público | GET https://date.nager.at/api/v3/PublicHolidays/2026/CL (el año se calcula en horario de Santiago) |

En Android Studio, **Shift dos veces** busca clases. Abre VentasApi, OylRepository, OylViewModel, Comercio y VentasController. Ctrl+B abre la declaración. Para inspeccionar Room usa una instalación debug y App Inspection → Database Inspector → oyl.db. Para Spring, abre schema.sql y data.sql en cada módulo y muestra el GET antes y después de una operación.

## Notificaciones

La demo USB usa una solicitud HTTP en espera. Spring la despierta al confirmar la transacción y Android guarda el aviso y publica una notificación del sistema. Este modo funciona mientras la aplicación mantiene la escucha. Para avisos con la aplicación en segundo plano o sin proceso activo, la integración incluye Firebase Cloud Messaging y un servicio Android de recepción.

Para activar FCM, registra en un proyecto Firebase propio la app **cl.oyl.frutossecos.revision**, guarda su google-services.json en android/app y recompila la APK. En la terminal del catálogo define OYL_FIREBASE_PROJECT con el ID del proyecto y GOOGLE_APPLICATION_CREDENTIALS con la ruta al archivo privado de una cuenta con permiso de envío FCM. Reinicia Spring y permite las notificaciones en Android. No subir la clave de servicio al repositorio. Si se incorporan los parámetros de Firebase al APK, la app utiliza FCM para evitar avisos duplicados.

## Pruebas y firma

Desde android, con JDK 17 y los servicios ya iniciados:

~~~powershell
$env:OYL_PROBAR_SERVICIOS = "1"
$env:OYL_PROBAR_CALENDARIO = "1"
.\gradlew.bat testDebugUnitTest coberturaLogica
.\gradlew.bat connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.servidores=1
~~~

Para las instrumentadas utiliza el emulador o un dispositivo de prueba con los túneles activos. La prueba de venta remota crea un producto de prueba y al terminar lo retira. Usa una carpeta de datos de ensayo. La cobertura se mide en líneas de las capas de datos, dominio y estado/ViewModels. El informe HTML queda en app/build/reports/jacoco/coberturaLogica/html/index.html. Una prueba del servidor real se omite si OYL_PROBAR_SERVICIOS está desactivada.

Firma de esta copia: almacén académico dedicado, alias **oyl-revision**. Para regenerarla en Android Studio, Build → Generate Signed App Bundle or APK → APK → selecciona la llave y la variante release. Por Gradle define OYL_ALMACEN (ruta absoluta) y OYL_CLAVE_FIRMA, y ejecuta `.\gradlew.bat assembleRelease`. Verifica el certificado con apksigner verify --verbose --print-certs. Mantén el respaldo de la firma fuera de Git.

[Tablero de esta revisión](https://trello.com/b/ArkksPAF/oyl-frutos-secos-revisi%C3%B3n-control-3)

## Pantallas y navegación

Las 18 rutas están declaradas en `ui/OylViewModel.kt`. Bienvenida, Registro y Login dan acceso. Inicio, Mapa, Catálogo, Detalle y Escáner QR permiten buscar productos. Carrito, Confirmación, Pago, Pago exitoso y Pago fallido forman el recorrido de compra. Productos e Inventario corresponden al administrador. Pedidos, Avisos y Perfil dependen del usuario que inició sesión.

## Abrir el historial local

Descomprime el paquete y abre PowerShell en su carpeta. Ejecuta `git clone -b revision-control3 .\OYL-Historial.bundle OYL-Revision` y después `git -C OYL-Revision log --oneline --graph --all`. La carpeta creada contiene android y backend. El enlace de origen de esa copia apunta al archivo local. La revisión posterior a la entrega requiere autorización del profesor antes de publicar.

## Mostrar la persistencia en Spring

Consulta el mismo producto antes y después de comprar. Detén catálogo con Ctrl+C, vuelve a iniciarlo desde la misma carpeta y repite el GET. Comprueba también el pedido iniciando sesión con el mismo perfil de Android. Para consultar las tablas directamente, detén catálogo y ejecuta desde la carpeta de los JAR:

~~~powershell
java --% -Dloader.main=org.h2.tools.Shell -cp catalogo-1.0.0.jar org.springframework.boot.loader.launch.PropertiesLauncher -url "jdbc:h2:file:./datos/catalogo;IFEXISTS=TRUE" -user "" -password ""
~~~

En Windows PowerShell, `--%` conserva los argumentos vacíos para H2. La configuración entregada utiliza usuario y contraseña vacíos. En H2 consulta `SELECT id, nombre, stock FROM productos;` y `SELECT id, estado, total FROM pedidos ORDER BY id DESC;`. Sal con `quit` y reinicia catálogo.

## Evidencia para la evaluación

La revisión local incorpora la APK y la comprobación de su firma en `distribucion/`. El respaldo privado del almacén se entrega por separado. Trello.md enlaza las tarjetas de esta revisión. Para el video individual usa el guion de cinco minutos del paquete y muestra tu propio recorrido en la aplicación. El documento 076 incluido conserva las preguntas y respuestas oficiales.

## Resultados de esta revisión

Android JVM: 16 pruebas aprobadas. Spring Boot: 10 pruebas aprobadas. Emulador API 28: 10 pruebas instrumentadas aprobadas. JaCoCo: 504 de 556 líneas de lógica (90.65 %). La medición cubre datos, dominio y estado de presentación. Las pantallas Compose y la integración con Android se comprueban aparte. El informe navegable está en evidencias/cobertura/html/index.html.

El APK abrió en un emulador Android 9. El ensayo físico en el HONOR y la recepción FCM con la aplicación cerrada siguen pendientes. La copia usa un identificador y un certificado nuevos. Las cuentas y los datos privados de la instalación anterior permanecen en esa instalación.
