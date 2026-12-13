from math import isfinite

from src.almacenamiento import guardar_json, leer_json, ruta_datos

class Presupuesto:
    def __init__(self, id_presupuesto, nombre, ingresos_netos, gastos_fijos, gastos_variables, gastos_discrecionales, periodicidad, usuario_id):
        self.id_presupuesto = id_presupuesto
        self.nombre = nombre
        self.ingresos_netos = ingresos_netos
        self.gastos_fijos = gastos_fijos
        self.gastos_variables = gastos_variables
        self.gastos_discrecionales = gastos_discrecionales
        self.periodicidad = periodicidad
        self.usuario_id = usuario_id

    def diferencia(self):
        return self.ingresos_netos - (self.gastos_fijos + self.gastos_variables + self.gastos_discrecionales)

    def es_valido(self):
        return (
                self.nombre.strip() != "" and
                isfinite(self.ingresos_netos) and self.ingresos_netos > 0 and
                all(isfinite(gasto) and gasto >= 0 for gasto in
                    (self.gastos_fijos, self.gastos_variables, self.gastos_discrecionales)) and
                self.periodicidad in ["Anual", "Mensual"]
        )

class GestorPresupuestos:
    def __init__(self, archivo_datos=None):
        self.archivo_datos = archivo_datos or ruta_datos("presupuestos.json")
        self.presupuestos = self.cargar_datos()
        self.contador_id = self.obtener_ultimo_id()

    def obtener_ultimo_id(self):
        if self.presupuestos:
            return max(p.id_presupuesto for p in self.presupuestos)
        return 0

    def generar_id(self):
        self.contador_id += 1
        return self.contador_id

    def agregar_presupuesto(self, presupuesto):
        if presupuesto.es_valido() and not self.existe_presupuesto_periodicidad(
            presupuesto.usuario_id, presupuesto.periodicidad
        ):
            presupuesto.id_presupuesto = self.generar_id()
            self.guardar_datos([*self.presupuestos, presupuesto])
            return True
        return False

    def actualizar_presupuesto(self, presupuesto_editado):
        if not presupuesto_editado.es_valido() or self.existe_presupuesto_periodicidad(
            presupuesto_editado.usuario_id, presupuesto_editado.periodicidad, presupuesto_editado.id_presupuesto
        ):
            return False
        for i, p in enumerate(self.presupuestos):
            if p.id_presupuesto == presupuesto_editado.id_presupuesto:
                presupuestos = self.presupuestos.copy()
                presupuestos[i] = presupuesto_editado
                self.guardar_datos(presupuestos)
                return True
        return False

    def eliminar_por_id(self, id_presupuesto):
        restantes = [p for p in self.presupuestos if p.id_presupuesto != id_presupuesto]
        if len(restantes) == len(self.presupuestos):
            return False
        self.guardar_datos(restantes)
        return True


    def listar_por_usuario(self, usuario_id):
        return [p for p in self.presupuestos if p.usuario_id == usuario_id]

    def existe_presupuesto_periodicidad(self, usuario_id, periodicidad, excluir_id=None):
        return any(
            p.usuario_id == usuario_id and p.periodicidad == periodicidad and p.id_presupuesto != excluir_id
            for p in self.presupuestos
        )

    def cargar_datos(self):
        return [Presupuesto(**registro) for registro in leer_json(self.archivo_datos)]

    def guardar_datos(self, presupuestos):
        guardar_json(self.archivo_datos, [vars(presupuesto) for presupuesto in presupuestos])
        self.presupuestos = presupuestos

    def obtener_por_id(self, id_presupuesto):
        for p in self.presupuestos:
            if p.id_presupuesto == id_presupuesto:
                return p
        return None
