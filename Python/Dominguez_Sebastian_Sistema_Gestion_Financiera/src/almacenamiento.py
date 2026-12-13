import hashlib
import json
import os
from pathlib import Path
from tempfile import NamedTemporaryFile


def ruta_datos(nombre):
    carpeta = os.environ.get("SGF_DATOS_DIR")
    if carpeta:
        return Path(carpeta).expanduser().resolve() / nombre

    local = Path(os.environ.get("LOCALAPPDATA") or (Path.home() / ".local" / "share"))
    return local / "SistemaGestionFinanciera" / "demo" / nombre


def ruta_preferencias(tipo, usuario):
    identificador = hashlib.sha256(usuario.encode("utf-8")).hexdigest()
    return ruta_datos(f"{tipo}_{identificador}.json")


def leer_json(archivo, predeterminado=None):
    try:
        with Path(archivo).open(encoding="utf-8") as entrada:
            return json.load(entrada)
    except FileNotFoundError:
        return [] if predeterminado is None else predeterminado


def guardar_json(archivo, registros):
    archivo = Path(archivo)
    archivo.parent.mkdir(parents=True, exist_ok=True)
    temporal = None
    try:
        with NamedTemporaryFile(
            mode="w", encoding="utf-8", dir=archivo.parent, delete=False
        ) as salida:
            temporal = Path(salida.name)
            json.dump(registros, salida, ensure_ascii=False, indent=2, allow_nan=False)
        temporal.replace(archivo)
    finally:
        if temporal is not None:
            temporal.unlink(missing_ok=True)
