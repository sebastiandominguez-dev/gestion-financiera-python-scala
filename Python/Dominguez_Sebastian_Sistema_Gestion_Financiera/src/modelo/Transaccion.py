from datetime import date
from math import isfinite

from src.almacenamiento import guardar_json, leer_json, ruta_datos


class Transaccion:
    def __init__(self, id_transaccion, monto, tipo, categoria, fecha, descripcion, meta_asociada, usuario_id, meta_id=None):
        self.id_transaccion = id_transaccion
        self.monto = monto
        self.tipo = tipo
        self.categoria = categoria
        self.fecha = fecha
        self.descripcion = descripcion
        self.meta_asociada = meta_asociada
        self.usuario_id = usuario_id
        self.meta_id = meta_id

    def es_valida(self):
        return (
                isfinite(self.monto) and self.monto > 0 and
                self.tipo in ["Ingreso", "Gasto"] and
                self.categoria.strip() != "" and
                isinstance(self.fecha, date)
        )

class GestorTransacciones:
    def __init__(self, archivo_datos=None):
        self.archivo_datos = archivo_datos or ruta_datos("transacciones.json")
        self.transacciones = self.cargar_datos()
        self.contador_id = self.obtener_ultimo_id()

    def obtener_ultimo_id(self):
        if self.transacciones:
            return max(t.id_transaccion for t in self.transacciones)
        return 0

    def generar_id(self):
        self.contador_id += 1
        return self.contador_id

    def agregar_transaccion(self, transaccion):
        if not transaccion.es_valida():
            return False
        transaccion.id_transaccion = self.generar_id()
        self.guardar_datos([*self.transacciones, transaccion])
        return True

    def eliminar_por_id(self, id_transaccion):
        restantes = [t for t in self.transacciones if t.id_transaccion != id_transaccion]
        if len(restantes) == len(self.transacciones):
            return False
        self.guardar_datos(restantes)
        return True

    def actualizar_transaccion(self, transaccion_editada):
        if not transaccion_editada.es_valida():
            return False
        for i, t in enumerate(self.transacciones):
            if t.id_transaccion == transaccion_editada.id_transaccion:
                transacciones = self.transacciones.copy()
                transacciones[i] = transaccion_editada
                self.guardar_datos(transacciones)
                return True
        return False

    def listar_por_usuario(self, usuario_id):
        return [t for t in self.transacciones if t.usuario_id == usuario_id]

    def cargar_datos(self):
        return [
            Transaccion(**{**registro, "fecha": date.fromisoformat(registro["fecha"])})
            for registro in leer_json(self.archivo_datos)
        ]

    def guardar_datos(self, transacciones):
        registros = [{**vars(t), "fecha": t.fecha.isoformat()} for t in transacciones]
        guardar_json(self.archivo_datos, registros)
        self.transacciones = transacciones
