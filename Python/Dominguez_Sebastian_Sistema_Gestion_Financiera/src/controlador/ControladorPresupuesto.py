from PyQt6.QtWidgets import QAbstractItemView, QDialog, QMessageBox, QTableWidgetItem
from src.vista.VistaPresupuesto import Ui_Presupuesto
from src.modelo.Presupuesto import Presupuesto, GestorPresupuestos


class ControladorPresupuesto(QDialog):
    def __init__(self, usuario):
        super().__init__()
        try:
            self.usuario = usuario
            self.ui = Ui_Presupuesto()
            self.ui.setupUi(self)
            self.ui.tabPresupuestos.setEditTriggers(QAbstractItemView.EditTrigger.NoEditTriggers)

            self.gestor = GestorPresupuestos()
            self.presupuesto_en_edicion = None

            self.ui.btnAceptar.clicked.connect(self.registrar_o_actualizar)
            self.ui.btnCancelar.clicked.connect(self.close)
            self.ui.btnEliminar.clicked.connect(self.eliminar_presupuesto)
            self.ui.btnEditar.clicked.connect(self.preparar_edicion)
            self.ui.btnCancelar_2.clicked.connect(self.close)

            self.ui.cmbPeriodicidad.setCurrentIndex(0)
            self.ui.lblDiferenciaResultado.setText("")

            self.mostrar_presupuestos()

        except Exception as e:
            print(f"[ERROR] : {e}")

    def registrar_o_actualizar(self):
        try:
            nombre = self.ui.txtNombrePresupuesto.text().strip()
            ingresos = float(self.ui.txtIngresosNetos.text())
            gastos_fijos = float(self.ui.txtGastosFijosObligatorios.text())
            gastos_variables = float(self.ui.txtGastosVariablesNecesarios.text())
            gastos_discrecionales = float(self.ui.txtGastosDiscrecionales.text())
            periodicidad = self.ui.cmbPeriodicidad.currentText()

            nuevo = Presupuesto(
                id_presupuesto=self.presupuesto_en_edicion.id_presupuesto if self.presupuesto_en_edicion else 0,
                nombre=nombre,
                ingresos_netos=ingresos,
                gastos_fijos=gastos_fijos,
                gastos_variables=gastos_variables,
                gastos_discrecionales=gastos_discrecionales,
                periodicidad=periodicidad,
                usuario_id=self.usuario.usuario
            )


            if not nuevo.es_valido():
                QMessageBox.warning(self, "Error", "Indique un nombre, ingresos positivos y gastos no negativos.")
                return
            if self.gestor.existe_presupuesto_periodicidad(self.usuario.usuario, periodicidad, nuevo.id_presupuesto):
                QMessageBox.warning(self, "Error", f"Ya existe un presupuesto '{periodicidad}' para este usuario.")
                return

            if self.presupuesto_en_edicion:
                guardado = self.gestor.actualizar_presupuesto(nuevo)
                mensaje = "Presupuesto actualizado."
            else:
                guardado = self.gestor.agregar_presupuesto(nuevo)
                mensaje = "Presupuesto registrado."

            if not guardado:
                QMessageBox.warning(self, "Error", "No se pudo guardar el presupuesto.")
                return
            QMessageBox.information(self, "Presupuesto", mensaje)
            self.presupuesto_en_edicion = None
            self.limpiar_formulario()
            self.mostrar_presupuestos()

        except Exception as e:
            QMessageBox.critical(self, "Error", f"Error: {e}")

    def mostrar_presupuestos(self):
        presupuestos = self.gestor.listar_por_usuario(self.usuario.usuario)
        tabla = self.ui.tabPresupuestos
        tabla.setRowCount(0)
        tabla.setColumnCount(6)
        tabla.setHorizontalHeaderLabels([
            "ID", "Nombre", "Ingresos", "Total Gastos", "Diferencia", "Periodicidad"
        ])

        for fila, p in enumerate(presupuestos):
            tabla.insertRow(fila)
            tabla.setItem(fila, 0, QTableWidgetItem(str(p.id_presupuesto)))
            tabla.setItem(fila, 1, QTableWidgetItem(p.nombre))
            tabla.setItem(fila, 2, QTableWidgetItem(f"${p.ingresos_netos:,.2f}"))
            total_gastos = p.gastos_fijos + p.gastos_variables + p.gastos_discrecionales
            diferencia = p.ingresos_netos - total_gastos
            tabla.setItem(fila, 3, QTableWidgetItem(f"${total_gastos:,.2f}"))
            tabla.setItem(fila, 4, QTableWidgetItem(f"${diferencia:,.2f}"))
            tabla.setItem(fila, 5, QTableWidgetItem(p.periodicidad))

    def preparar_edicion(self):
        fila = self.ui.tabPresupuestos.currentRow()
        if fila == -1:
            QMessageBox.warning(self, "Editar", "Selecciona un presupuesto.")
            return

        id_presupuesto = int(self.ui.tabPresupuestos.item(fila, 0).text())
        p = self.gestor.obtener_por_id(id_presupuesto)
        if not p:
            QMessageBox.warning(self, "Error", "Presupuesto no encontrado.")
            return

        self.presupuesto_en_edicion = p
        self.ui.tabWidget.setCurrentIndex(0)
        self.ui.txtNombrePresupuesto.setText(p.nombre)
        self.ui.txtIngresosNetos.setText(str(p.ingresos_netos))
        self.ui.txtGastosFijosObligatorios.setText(str(p.gastos_fijos))
        self.ui.txtGastosVariablesNecesarios.setText(str(p.gastos_variables))
        self.ui.txtGastosDiscrecionales.setText(str(p.gastos_discrecionales))
        self.ui.cmbPeriodicidad.setCurrentText(p.periodicidad)
        self.ui.lblDiferenciaResultado.setText(f"${p.diferencia():,.2f}")

    def eliminar_presupuesto(self):
        fila = self.ui.tabPresupuestos.currentRow()
        if fila == -1:
            QMessageBox.warning(self, "Eliminar", "Seleccione un presupuesto.")
            return

        id_presupuesto = int(self.ui.tabPresupuestos.item(fila, 0).text())
        confirmado = QMessageBox.question(self, "Eliminar", f"¿Eliminar presupuesto {id_presupuesto}?",
                                          QMessageBox.StandardButton.Yes | QMessageBox.StandardButton.No)
        if confirmado == QMessageBox.StandardButton.Yes:
            if self.gestor.eliminar_por_id(id_presupuesto):
                if self.presupuesto_en_edicion and self.presupuesto_en_edicion.id_presupuesto == id_presupuesto:
                    self.presupuesto_en_edicion = None
                    self.limpiar_formulario()
                QMessageBox.information(self, "Eliminado", "Presupuesto eliminado.")
                self.mostrar_presupuestos()

    def limpiar_formulario(self):
        self.ui.txtNombrePresupuesto.clear()
        self.ui.txtIngresosNetos.clear()
        self.ui.txtGastosFijosObligatorios.clear()
        self.ui.txtGastosVariablesNecesarios.clear()
        self.ui.txtGastosDiscrecionales.clear()
        self.ui.cmbPeriodicidad.setCurrentIndex(0)
        self.ui.lblDiferenciaResultado.setText("")
