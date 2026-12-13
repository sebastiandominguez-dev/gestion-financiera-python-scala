from pathlib import Path


def ruta_recurso(nombre):
    return str(Path(__file__).resolve().parent / nombre)
