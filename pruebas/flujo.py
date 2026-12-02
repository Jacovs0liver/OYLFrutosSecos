"""Prueba los cinco JAR con bases temporales. Requiere puertos de demo libres."""
import json
import sys
import tempfile
import uuid
from pathlib import Path
from urllib.request import Request
from urllib.error import HTTPError

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from iniciar import levantar, detener, http

def api(metodo, ruta, sesion="", datos=None):
    req = Request("http://127.0.0.1:8080/api/" + ruta, method=metodo,
                  headers={"Authorization": sesion, "Content-Type": "application/json"},
                  data=json.dumps(datos).encode() if datos is not None else None)
    with http.open(req, timeout=15) as r:
        cuerpo = r.read()
        return json.loads(cuerpo) if cuerpo else None

def registro():
    consulta = Request("http://127.0.0.1:8761/eureka/apps", headers={"Accept": "application/json"})
    with http.open(consulta, timeout=10) as r:
        apps = json.load(r)["applications"]["application"]
    arriba = {a["name"] for a in apps if any(i["status"] == "UP" for i in a["instance"])}
    assert {"GATEWAY", "PRODUCTOS", "USUARIOS", "CATALOGO"} <= arriba, arriba
    print("Eureka UP", sorted(arriba))

def probar(carpeta, procesos):
    levantar(carpeta, procesos)
    registro()
    admin = "Admin 123"
    cliente = "Bearer " + str(uuid.uuid4())
    api("PUT", "usuarios/me", cliente, {"nombre": "Cliente EFT"})
    ficha = dict(nombre="Nuez ensayo", categoria="Frutos secos", descripcion="Producto de ensayo EFT",
                 presentacion="250 g", precio=1400, stock=5, activo=True)
    id_producto = api("POST", "productos", admin, ficha)
    ficha["precio"] = 1500
    api("PUT", f"productos/{id_producto}", admin, ficha)

    def stock():
        return api("GET", f"catalogo/{id_producto}")["stock"]

    assert stock() == 5
    compra = dict(solicitud=str(uuid.uuid4()), modalidad="Retiro en tienda", contacto="Cliente de prueba",
                  items=[dict(productoId=id_producto, cantidad=2, precio=1500)])
    pedido = api("POST", "pedidos", cliente, compra)
    assert api("POST", "pedidos", cliente, compra) == pedido and stock() == 3
    api("PUT", f"pedidos/{pedido}/estado", admin, {"estado": "Pendiente de Validación"})

    def pedidos():
        return api("GET", "pedidos", cliente)

    assert pedidos()[0]["pedido"]["estado"] == "Confirmado"
    detener([procesos.pop("usuarios")])
    compra["solicitud"] = str(uuid.uuid4())
    try:
        api("POST", "pedidos", cliente, compra)
    except HTTPError as e:
        assert e.code == 503, e.code
    else:
        raise AssertionError("La compra debió fallar")
    assert stock() == 3 and len(pedidos()) == 1
    print("Caída de usuarios · HTTP 503, un pedido y stock 3.")
    detener(procesos.values())
    procesos.clear()
    levantar(carpeta, procesos)
    registro()
    assert stock() == 3 and pedidos()[0]["pedido"]["id"] == pedido
    assert api("GET", "usuarios/me", cliente)["nombre"] == "Cliente EFT"
    assert api("GET", "puntos")
    api("DELETE", f"productos/{id_producto}", admin)
    assert not api("GET", f"catalogo/{id_producto}")["activo"]
    print("CRUD, reintento, cambio de estado y reinicio total aprobados.")
    print("Bases", sorted(p.name for p in (carpeta / "datos").glob("*.mv.db")))

if __name__ == "__main__":
    with tempfile.TemporaryDirectory() as d:
        procesos = {}
        try:
            probar(Path(d), procesos)
        except Exception:
            for log in sorted(Path(d).glob("*.log")):
                print(log.name, "\n".join(log.read_text(errors="replace").splitlines()[-12:]))
            raise
        finally:
            detener(procesos.values())
