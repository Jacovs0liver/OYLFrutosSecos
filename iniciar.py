"""Arranca los cinco procesos de OYL. Ctrl+C detiene la demostración."""
import argparse
import subprocess
import time
from pathlib import Path
from urllib.error import HTTPError
from urllib.request import ProxyHandler, build_opener

RAIZ = Path(__file__).resolve().parent
SERVICIOS = ("registro", "usuarios", "productos", "catalogo", "gateway")
http = build_opener(ProxyHandler({}))

def iniciar(nombre, carpeta):
    jar = RAIZ / "ejecutar" / f"{nombre}-1.0.0.jar"
    if not jar.is_file():
        jar = RAIZ / "backend" / nombre / "target" / jar.name
    carpeta.mkdir(parents=True, exist_ok=True)
    (carpeta / "datos").mkdir(exist_ok=True)
    with (carpeta / f"{nombre}.log").open("ab") as log:
        return subprocess.Popen(["java", "-Xmx192m", "-XX:ActiveProcessorCount=2", "-jar", str(jar),
            "--eureka.client.registry-fetch-interval-seconds=4",
            "--eureka.instance.lease-renewal-interval-in-seconds=4",
            "--eureka.server.response-cache-update-interval-ms=3000",
            "--spring.cloud.loadbalancer.cache.enabled=false"], cwd=carpeta, stdout=log, stderr=subprocess.STDOUT)

def esperar(url, procesos, estado=200):
    fin = time.monotonic() + 150
    while time.monotonic() < fin:
        if any(p.poll() is not None for p in procesos):
            raise RuntimeError("Un servicio terminó. Consulta los archivos .log.")
        try:
            with http.open(url, timeout=3) as r:
                if r.status == estado:
                    return
        except HTTPError as e:
            if e.code == estado:
                return
        except OSError:
            pass
        time.sleep(1)
    raise TimeoutError(url)

def levantar(carpeta, procesos):
    for nombre in SERVICIOS:
        procesos[nombre] = iniciar(nombre, carpeta)
        if nombre == "registro":
            esperar("http://127.0.0.1:8761/eureka/apps", procesos.values())
    for ruta in ("catalogo/1", "productos/1", "puntos"):
        esperar("http://127.0.0.1:8080/api/" + ruta, procesos.values())
    esperar("http://127.0.0.1:8080/api/usuarios/me", procesos.values(), 400)

def detener(procesos):
    for p in reversed(list(procesos)):
        if p.poll() is None:
            p.terminate()
            try:
                p.wait(15)
            except subprocess.TimeoutExpired:
                p.kill()
                p.wait()

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--carpeta", type=Path, default=RAIZ / "demo")
    procesos = {}
    try:
        levantar(parser.parse_args().carpeta.resolve(), procesos)
        print("OYL en http://127.0.0.1:8080 · Eureka en http://127.0.0.1:8761", flush=True)
        while all(p.poll() is None for p in procesos.values()):
            time.sleep(1)
        raise RuntimeError("Un servicio terminó. Consulta los archivos .log.")
    except KeyboardInterrupt:
        pass
    finally:
        detener(procesos.values())
