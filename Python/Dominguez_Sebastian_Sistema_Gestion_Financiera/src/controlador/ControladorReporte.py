from PyQt6 import QtWidgets, QtCore, QtGui
from PyQt6.QtCore import Qt, QDate
from PyQt6.QtWidgets import QDialog
from PyQt6.QtGui import QPainter
from PyQt6.QtCharts import QChart, QPieSeries

from src.modelo.Meta import GestorMetas
from src.modelo.Presupuesto import GestorPresupuestos
from src.vista.VistaReporte import Ui_Reporte
from src.modelo.Transaccion import GestorTransacciones

class ControladorReporte(QDialog):
    def __init__(self, usuario):
        super().__init__()
        try:
            self.usuario = usuario
            self.ui = Ui_Reporte()
            self.ui.setupUi(self)

            self.gestor_transacciones = GestorTransacciones()
            self.gestor_metas = GestorMetas()
            self.gestor_presupuestos = GestorPresupuestos()
            self.presupuestos_usuario = self.gestor_presupuestos.listar_por_usuario(self.usuario.usuario)

            self.actualizar_reporte_transacciones()
            self.cargar_reporte_presupuesto()
            self.cargar_reporte_metas()
            self.cargar_reporte_recomendaciones()

        except Exception as e:
            print(f"[ERROR] Al abrir la ventana de reporte: {e}")


    def actualizar_reporte_transacciones(self):
        ingresos = {}
        egresos = {}
        total_ingresos = 0
        total_egresos = 0

        transacciones = self.gestor_transacciones.listar_por_usuario(self.usuario.usuario)
        for t in transacciones:
            cat = t.categoria
            if t.tipo == "Ingreso":
                ingresos[cat] = ingresos.get(cat, 0) + t.monto
                total_ingresos += t.monto
            elif t.tipo == "Gasto":
                egresos[cat] = egresos.get(cat, 0) + t.monto
                total_egresos += t.monto

        self.ui.lblTotalIngresos.setText(f"${total_ingresos:,.2f}")
        self.ui.lblTotalEgresos.setText(f"${total_egresos:,.2f}")

        self.mostrar_pie_chart(self.ui.gvGrafico1Transacciones, ingresos, "Ingresos por Categoría")
        self.mostrar_pie_chart(self.ui.gvGrafico2Transacciones, egresos, "Egresos por Categoría")

    def mostrar_pie_chart(self, graphics_view, data_dict, titulo):
        series = QPieSeries()
        for categoria, valor in data_dict.items():
            series.append(f"{categoria}: ${valor:,.2f}", valor)

        chart = QChart()
        chart.addSeries(series)
        chart.setTitle(titulo)
        chart.legend().setVisible(True)
        chart.legend().setAlignment(QtCore.Qt.AlignmentFlag.AlignBottom)

        self.mostrar_grafico(graphics_view, chart)

    def mostrar_grafico(self, vista, grafico):
        anterior = vista.chart()
        vista.setChart(grafico)
        vista.setRenderHint(QPainter.RenderHint.Antialiasing)
        anterior.deleteLater()

    def actualizar_reporte_presupuesto(self):
        categoria = self.ui.cbCategoriaPresupuesto.currentText()
        total_asignado = 0
        total_gastado = 0

        for presupuesto in self.presupuestos_usuario:
            if categoria == "Ingresos netos":
                total_asignado += presupuesto.ingresos_netos
                total_gastado += presupuesto.gastos_fijos + presupuesto.gastos_variables + presupuesto.gastos_discrecionales
            elif categoria == "Gastos Fijos Obligatorios":
                total_asignado += presupuesto.gastos_fijos
                total_gastado += presupuesto.gastos_fijos
            elif categoria == "Gastos Variables Necesarios":
                total_asignado += presupuesto.gastos_variables
                total_gastado += presupuesto.gastos_variables
            elif categoria == "Gastos Discrecionales":
                total_asignado += presupuesto.gastos_discrecionales
                total_gastado += presupuesto.gastos_discrecionales

        cumplimiento = (total_gastado / total_asignado * 100) if total_asignado > 0 else 0
        self.ui.lblPorcentajeCumplimiento.setText(f"{cumplimiento:.2f}%")

        if cumplimiento < 70:
            self.ui.lblPorcentajeCumplimiento.setStyleSheet("color: red;")
        elif cumplimiento < 100:
            self.ui.lblPorcentajeCumplimiento.setStyleSheet("color: orange;")
        else:
            self.ui.lblPorcentajeCumplimiento.setStyleSheet("color: green;")

        self.dibujar_grafico(self.ui.gvGraficoMontoAsignadoPresupuesto, "Monto Asignado", total_asignado, total_asignado)
        self.dibujar_grafico(self.ui.gvGraficoMontoGastadoPresupuesto, "Monto Gastado", total_gastado, total_asignado)


    def dibujar_grafico(self, grafico_view, titulo, usado, total):
        restante = max(0, total - usado)

        series = QPieSeries()
        slice_usado = series.append(f"Usado: ${usado:,.2f}", usado)
        slice_restante = series.append(f"Restante: ${restante:,.2f}", restante)

        slice_usado.setBrush(QtGui.QColor("#008000"))
        slice_restante.setBrush(QtGui.QColor("#CCCCCC"))

        slice_usado.setLabelVisible(True)
        slice_restante.setLabelVisible(True)
        slice_usado.setExploded(True)
        slice_usado.setExplodeDistanceFactor(0.1)

        chart = QChart()
        chart.addSeries(series)
        chart.setTitle(titulo)
        chart.legend().setVisible(True)
        chart.legend().setAlignment(Qt.AlignmentFlag.AlignBottom)
        self.mostrar_grafico(grafico_view, chart)

    def cargar_reporte_presupuesto(self):
        try:
            self.presupuestos_usuario = self.gestor_presupuestos.listar_por_usuario(self.usuario.usuario)
            self.ui.cbCategoriaPresupuesto.currentIndexChanged.connect(self.actualizar_reporte_presupuesto)
            self.actualizar_reporte_presupuesto()
        except Exception as e:
            print(f"[ERROR] Al cargar reporte de presupuesto: {e}")

    def cargar_reporte_metas(self):
        try:
            self.metas_usuario = self.gestor_metas.listar_por_usuario(self.usuario.usuario)
            self.ui.cbMetas.clear()
            for meta in self.metas_usuario:
                self.ui.cbMetas.addItem(meta.nombre)

            self.ui.cbMetas.currentIndexChanged.connect(self.actualizar_reporte_metas)
            if self.metas_usuario:
                self.actualizar_reporte_metas()
        except Exception as e:
            print(f"[ERROR] Al cargar metas: {e}")


    def actualizar_reporte_metas(self):
        try:
            index = self.ui.cbMetas.currentIndex()
            if index < 0 or index >= len(self.metas_usuario):
                return

            meta = self.metas_usuario[index]

            alcanzado = meta.monto_actual
            restante = max(0, meta.monto - alcanzado)
            progreso = meta.progreso()

            self.ui.lblTotalMeta.setText(f"${meta.monto:,.2f}")
            self.ui.lblMontoRestante.setText(f"${restante:,.2f}")
            self.ui.lblEstadoMeta.setText("Completada" if progreso >= 100 else "En progreso")

            self.ui.dateEditFechaLimite.setDate(
                QDate(meta.fecha_limite.year, meta.fecha_limite.month, meta.fecha_limite.day)
            )

            self.dibujar_grafico_metas(self.ui.gvGrafico1Metas, alcanzado, restante)

            self.ui.pbProgresoMeta.setValue(int(progreso))
            self.ui.lblProgresoPorcentaje.setText(f"{progreso:.1f}%")

        except Exception as e:
            print(f"[ERROR] Al actualizar metas: {e}")




    def dibujar_grafico_metas(self, view, alcanzado, restante):
        series = QPieSeries()
        series.append("Alcanzado", alcanzado)
        series.append("Restante", restante)

        chart = QChart()
        chart.addSeries(series)
        chart.setTitle("Progreso de la Meta")
        chart.legend().setVisible(True)
        chart.legend().setAlignment(QtCore.Qt.AlignmentFlag.AlignBottom)

        self.mostrar_grafico(view, chart)

    def cargar_reporte_recomendaciones(self):
        try:
            self.transacciones_usuario = self.gestor_transacciones.listar_por_usuario(self.usuario.usuario)
            self.actualizar_reporte_recomendaciones()
        except Exception as e:
            print(f"[ERROR] Al cargar recomendaciones: {e}")

    def actualizar_reporte_recomendaciones(self):
        try:
            gastos = [t for t in self.transacciones_usuario if t.tipo == "Gasto"]
            if not gastos:
                self.ui.listWidgetSugerencia.addItem("No se registran gastos aún.")
                return

            gastos_por_categoria = {}
            for t in gastos:
                gastos_por_categoria.setdefault(t.categoria, []).append(t.monto)

            umbral_general = sum(t.monto for t in gastos) / len(gastos) * 1.8
            self.ui.tabGastosInusuales.setColumnCount(3)
            self.ui.tabGastosInusuales.setHorizontalHeaderLabels(["Categoría", "Monto", "Fecha"])
            self.ui.tabGastosInusuales.setRowCount(0)

            for t in gastos:
                if t.monto > umbral_general:
                    row = self.ui.tabGastosInusuales.rowCount()
                    self.ui.tabGastosInusuales.insertRow(row)
                    self.ui.tabGastosInusuales.setItem(row, 0, QtWidgets.QTableWidgetItem(t.categoria))
                    self.ui.tabGastosInusuales.setItem(row, 1, QtWidgets.QTableWidgetItem(f"${t.monto:,.2f}"))
                    self.ui.tabGastosInusuales.setItem(row, 2, QtWidgets.QTableWidgetItem(str(t.fecha)))

            self.ui.listWidgetSugerencia.clear()

            for cat, montos in gastos_por_categoria.items():
                if sum(montos) > 0.3 * sum(t.monto for t in gastos):
                    self.ui.listWidgetSugerencia.addItem(f"Gastas mucho en '{cat}'. Evalúa reducirlo si es posible.")

            gastos_pequenos = [t for t in gastos if t.monto < 10]
            if len(gastos_pequenos) > 5:
                self.ui.listWidgetSugerencia.addItem("Tienes muchos gastos pequeños. Evalúa si son necesarios.")

            if any(t.monto > 500 for t in gastos):
                self.ui.listWidgetSugerencia.addItem("Evita gastos únicos altos. Considera dividir pagos o planificar mejor.")

            if not self.presupuestos_usuario:
                self.ui.listWidgetSugerencia.addItem("Aún no has creado un presupuesto. ¡Hazlo para tener más control!")

            if not hasattr(self, "metas_usuario") or not self.metas_usuario:
                self.ui.listWidgetSugerencia.addItem("No tienes metas financieras registradas. Crear una te ayudará a ahorrar con propósito.")

            if self.ui.listWidgetSugerencia.count() == 0:
                self.ui.listWidgetSugerencia.addItem("¡Buen trabajo! Tu manejo financiero parece estar en orden.")

        except Exception as e:
            print(f"[ERROR] Al actualizar recomendaciones: {e}")
