from datetime import datetime
from PyQt6.QtWidgets import QDialog, QListWidgetItem
from PyQt6.QtGui import QIcon, QColor, QBrush
from PyQt6.QtCore import Qt

from src.vista.VistaNotificaciones import Ui_VistaNotificaciones
from src.rutas import ruta_recurso
from src.modelo.Transaccion import GestorTransacciones
from src.modelo.Meta import GestorMetas
from src.modelo.Presupuesto import GestorPresupuestos

class ControladorNotificaciones(QDialog):
    def __init__(self, usuario, parent=None):
        super().__init__(parent)
        self.usuario = usuario
        self.ui = Ui_VistaNotificaciones()
        self.ui.setupUi(self)

        self.gestor_metas = GestorMetas()
        self.gestor_presupuestos = GestorPresupuestos()
        self.gestor_transacciones = GestorTransacciones()

        self.notificaciones = []
        self.generar_notificaciones()
        self.mostrar_notificaciones()

    def agregar_notificacion(self, mensaje: str, tipo: str = "info"):
        item = QListWidgetItem(mensaje)

        if tipo == "advertencia":
            item.setForeground(QBrush(QColor("red")))
            item.setIcon(QIcon(ruta_recurso("iconos/Error-80_icon-icons.com_57326.png")))
        elif tipo == "recomendacion":
            item.setForeground(QBrush(QColor("orange")))
            item.setIcon(QIcon(ruta_recurso("iconos/Inspection-80_icon-icons.com_57310.png")))
        else:
            item.setForeground(QBrush(QColor("blue")))
            item.setIcon(QIcon(ruta_recurso("iconos/User_Manual-80_icon-icons.com_57245.png")))

        self.ui.listWidgetNotificaciones.addItem(item)

    def generar_notificaciones(self):
        transacciones = self.gestor_transacciones.listar_por_usuario(self.usuario.usuario)
        metas = self.gestor_metas.listar_por_usuario(self.usuario.usuario)
        presupuestos = self.gestor_presupuestos.listar_por_usuario(self.usuario.usuario)
        hoy = datetime.now().date()

        if not metas:
            self.agregar_notificacion("Aún no has creado metas financieras.", "recomendacion")
        else:
            for meta in metas:
                dias_restantes = (meta.fecha_limite - hoy).days
                progreso = meta.progreso()
                if progreso >= 100:
                    self.agregar_notificacion(f"¡Felicidades! Has cumplido la meta '{meta.nombre}'.", "info")
                elif progreso >= 75:
                    self.agregar_notificacion(f"Estás cerca de completar la meta '{meta.nombre}'.", "recomendacion")
                elif dias_restantes <= 7:
                    self.agregar_notificacion(f"Tu meta '{meta.nombre}' vence en {dias_restantes} días.", "advertencia")

        if not presupuestos:
            self.agregar_notificacion("No tienes presupuestos registrados. Considera definir uno.", "advertencia")

        ingresos = sum(t.monto for t in transacciones if t.tipo == "Ingreso")
        gastos = sum(t.monto for t in transacciones if t.tipo == "Gasto")

        if ingresos and gastos and gastos > ingresos:
            self.agregar_notificacion("Tus gastos superan tus ingresos. Revisa tu presupuesto.", "advertencia")

        if ingresos == 0:
            self.agregar_notificacion("No se han registrado ingresos.", "recomendacion")
        elif gastos == 0:
            self.agregar_notificacion("No se han registrado gastos. ¿Todo está al día?", "recomendacion")

        # Gasto elevado reciente
        gastos_recientes = [t for t in transacciones if t.tipo == "Gasto" and (hoy - t.fecha).days <= 30]
        if gastos_recientes:
            montos = [t.monto for t in gastos_recientes]
            promedio = sum(montos) / len(montos)
            umbral = promedio * 2
            for t in gastos_recientes:
                if t.monto > umbral:
                    self.agregar_notificacion(f"Gasto elevado en '{t.categoria}': ${t.monto:,.2f}", "advertencia")

    def mostrar_notificaciones(self):
        if self.ui.listWidgetNotificaciones.count() == 0:
            self.agregar_notificacion("No hay notificaciones por el momento.", "info")

    def tiene_advertencias(self) -> bool:
        for i in range(self.ui.listWidgetNotificaciones.count()):
            item = self.ui.listWidgetNotificaciones.item(i)
            if item.foreground().color() == QColor("red"):
                return True
        return False