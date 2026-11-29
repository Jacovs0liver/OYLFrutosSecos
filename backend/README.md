# Servicios de OYL Frutos Secos

Con JDK 17 o 21 y Maven 3.9, abrir PowerShell en esta carpeta y ejecutar:

```powershell
mvn clean package
```

Abrir dos terminales en esta misma carpeta y mantener un proceso en cada una:

```powershell
java -jar catalogo/target/catalogo-1.0.0.jar
```

```powershell
java -jar retiros/target/retiros-1.0.0.jar
```

Catálogo atiende en 127.0.0.1:8081 y retiros en 127.0.0.1:8082. Cada servicio crea su propia base H2 en la carpeta datos del directorio de ejecución. schema.sql crea la tabla y data.sql inserta únicamente las filas iniciales ausentes. Usar el mismo directorio en los siguientes arranques. Ctrl+C detiene el proceso.

| Método | Puerto | Ruta | Respuesta |
| --- | --- | --- | --- |
| GET | 8081 | /api/productos | Lista de fichas centrales |
| GET | 8081 | /api/productos/{id} | Ficha por ID o HTTP 404 |
| GET | 8082 | /api/puntos | Puntos de retiro ordenados |
| GET | 8082 | /api/puntos/{id} | Punto por ID o HTTP 404 |

Android usa el detalle de producto y la lista de puntos. Precios de venta, existencias, cuentas y pedidos se gestionan en el teléfono mediante Room. Los servicios se enlazan a la interfaz local del PC para la demostración por USB.
