from datetime import date

from src.almacenamiento import guardar_json, leer_json, ruta_datos
from src.modelo.Transaccion import GestorTransacciones


class Meta:
    def __init__(self, id_meta, nombre, monto, fecha_limite, tipo, prioridad, usuario_id, monto_actual=0):
        self.id_meta = id_meta
        self.nombre = nombre
        self.monto = monto
        self.fecha_limite = fecha_limite
        self.tipo = tipo
        self.prioridad = prioridad
        self.usuario_id = usuario_id
        self.monto_base = monto_actual
        self.aportes_registrados = 0

    @property
    def monto_actual(self):
        return self.monto_base + self.aportes_registrados

    def progreso(self):
        return min(100.0, (self.monto_actual / self.monto) * 100 if self.monto > 0 else 0)

    def agregar_aporte(self, monto):
        self.monto_base += monto

class GestorMetas:
    def __init__(self, archivo=None):
        self.archivo = archivo or ruta_datos("metas.json")
        self.metas = self.cargar_datos()
        transacciones = GestorTransacciones().transacciones
        aportes = {}
        ultimo_id_referenciado = 0
        for transaccion in transacciones:
            if transaccion.tipo == "Gasto" and transaccion.meta_id is not None:
                clave = (transaccion.usuario_id, transaccion.meta_id)
                aportes[clave] = aportes.get(clave, 0) + transaccion.monto
                ultimo_id_referenciado = max(ultimo_id_referenciado, transaccion.meta_id)
        for meta in self.metas:
            meta.aportes_registrados = aportes.get((meta.usuario_id, meta.id_meta), 0)
        self.contador_id = max(self.obtener_ultimo_id(), ultimo_id_referenciado)

    def obtener_ultimo_id(self):
        if self.metas:
            return max(meta.id_meta for meta in self.metas)
        return 0

    def generar_id(self):
        self.contador_id += 1
        return self.contador_id

    def agregar_meta(self, meta):
        self.guardar_datos([*self.metas, meta])
        return True

    def eliminar_meta(self, id_meta):
        restantes = [meta for meta in self.metas if meta.id_meta != id_meta]
        if len(restantes) == len(self.metas):
            return False
        self.guardar_datos(restantes)
        return True

    def actualizar_meta(self, meta_actualizada):
        for i, meta in enumerate(self.metas):
            if meta.id_meta == meta_actualizada.id_meta:
                metas = self.metas.copy()
                metas[i] = meta_actualizada
                self.guardar_datos(metas)
                return True
        return False

    def listar_metas_usuario(self, usuario_id):
        return [m for m in self.metas if m.usuario_id == usuario_id]

    def obtener_meta_por_id(self, id_meta):
        for meta in self.metas:
            if meta.id_meta == id_meta:
                return meta
        return None

    def guardar_datos(self, metas):
        registros = []
        for meta in metas:
            registro = vars(meta).copy()
            registro["monto_actual"] = registro.pop("monto_base")
            registro["fecha_limite"] = meta.fecha_limite.isoformat()
            del registro["aportes_registrados"]
            registros.append(registro)
        guardar_json(self.archivo, registros)
        self.metas = metas

    def cargar_datos(self):
        return [
            Meta(**{**registro, "fecha_limite": date.fromisoformat(registro["fecha_limite"])})
            for registro in leer_json(self.archivo)
        ]

    def listar_por_usuario(self, usuario_id):
        return [meta for meta in self.metas if meta.usuario_id == usuario_id]
