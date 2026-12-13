from copy import copy
from datetime import timedelta, date
from math import isfinite

from PyQt6.QtCore import QDate
from PyQt6.QtWidgets import QAbstractItemView, QMessageBox, QDialog, QTableWidgetItem

from src.almacenamiento import guardar_json, leer_json, ruta_preferencias
from src.modelo.Meta import GestorMetas, Meta
from src.vista.VistaMeta import Ui_Meta
from src.vista.VistaTipoMeta import Ui_VistaTipoMeta
from src.vista.VistaTipoMetaEliminar import Ui_VistaTipoMetaEliminar


class ControladorMeta(QDialog):
    def __init__(self, usuario):
        super().__init__()
        try:
            self.usuario = usuario
            self.ui = Ui_Meta()
            self.ui.setupUi(self)
            self.ui.tabMetas.setEditTriggers(QAbstractItemView.EditTrigger.NoEditTriggers)
            self.ui.dateEditFechaLimite.setDate(QDate.currentDate())

            self.gestor_metas = GestorMetas()
            self.archivo_tipos = ruta_preferencias("tipos_meta", self.usuario.usuario)
            self.tipos_meta = self.cargar_tipos_meta()

            self.meta_en_edicion = None
            self.configurar_ui()
            self.cargar_metas()
        except Exception as e:
            print(f"[ERROR] Al iniciar ventana Meta: {e}")

    def configurar_ui(self):
        self.ui.btnAceptar.clicked.connect(self.registrar_o_actualizar_meta)
        self.ui.btnCancelar.clicked.connect(self.close)
        self.ui.btnAgregarTipoMeta.clicked.connect(self.abrir_ventana_tipo_meta)
        self.ui.btnEliminarTipoMeta.clicked.connect(self.abrir_ventana_eliminar_tipo_meta)

        self.ui.btnEliminar.clicked.connect(self.eliminar_meta)
        self.ui.btnEditar.clicked.connect(self.preparar_edicion_meta)
        self.ui.btnCancelar_2.clicked.connect(self.close)


        self.actualizar_combo_tipos()




    def cargar_tipos_meta(self):
        return leer_json(self.archivo_tipos, ["Ahorro", "Inversión", "Pago Deuda", "Compra Grande"])


    def guardar_tipos_meta(self, tipos):
        try:
            guardar_json(self.archivo_tipos, tipos)
        except OSError as error:
            QMessageBox.critical(self, "Error", f"No se pudieron guardar los tipos de meta.\n{error}")
            return False
        self.tipos_meta = tipos
        self.actualizar_combo_tipos()
        return True

    def registrar_o_actualizar_meta(self):
        try:
            nombre = self.ui.txtNombreMeta.text().strip()
            try:
                monto = float(self.ui.txtMontoObjetivo.text().strip())
            except ValueError:
                QMessageBox.warning(self, "Error", "Monto inválido.")
                return

            fecha = self.ui.dateEditFechaLimite.date().toPyDate()
            tipo = self.ui.cbTipoMeta.currentText()
            prioridad = self.ui.cbPrioridad.currentText()

            hoy = date.today()
            if (not self.meta_en_edicion or fecha != self.meta_en_edicion.fecha_limite) and fecha < hoy + timedelta(days=7):
                QMessageBox.warning(self, "Error", "La fecha límite debe ser al menos dentro de una semana.")
                return

            if not nombre or not tipo or not isfinite(monto) or monto <= 0:
                QMessageBox.warning(self, "Error", "Complete los campos correctamente.")
                return

            if self.meta_en_edicion:
                editada = copy(self.meta_en_edicion)
                editada.nombre = nombre
                editada.monto = monto
                editada.fecha_limite = fecha
                editada.tipo = tipo
                editada.prioridad = prioridad

                if not self.gestor_metas.actualizar_meta(editada):
                    QMessageBox.warning(self, "Error", "No se pudo actualizar la meta.")
                    return
                QMessageBox.information(self, "Éxito", "Meta actualizada.")
            else:
                nueva_meta = Meta(
                    id_meta=self.gestor_metas.generar_id(),
                    nombre=nombre,
                    monto=monto,
                    fecha_limite=fecha,
                    tipo=tipo,
                    prioridad=prioridad,
                    usuario_id=self.usuario.usuario
                )
                self.gestor_metas.agregar_meta(nueva_meta)
                QMessageBox.information(self, "Éxito", "Meta registrada.")

            self.meta_en_edicion = None
            self.limpiar_formulario()
            self.cargar_metas()

        except Exception as e:
            print(f"[ERROR] Al registrar meta: {e}")
            QMessageBox.critical(self, "Error crítico", f"Ocurrió un error inesperado:\n{e}")

    def abrir_ventana_tipo_meta(self):
        dialog = QDialog(self)
        ui_tipo_meta = Ui_VistaTipoMeta()
        ui_tipo_meta.setupUi(dialog)

        def guardar_tipo():
            nuevo_tipo = ui_tipo_meta.txtTipoMeta.text().strip()
            if nuevo_tipo and nuevo_tipo not in self.tipos_meta:
                if self.guardar_tipos_meta([*self.tipos_meta, nuevo_tipo]):
                    QMessageBox.information(self, "Éxito", "Tipo de meta agregado.")
                    dialog.accept()
            else:
                QMessageBox.warning(self, "Error", "Tipo inválido o ya existente.")

        ui_tipo_meta.btnAceptar.clicked.connect(guardar_tipo)
        ui_tipo_meta.btnCancelar.clicked.connect(dialog.reject)
        dialog.exec()

    def eliminar_meta(self):
        fila = self.ui.tabMetas.currentRow()
        if fila == -1:
            QMessageBox.warning(self, "Advertencia", "Seleccione una meta para eliminar.")
            return

        id_item = self.ui.tabMetas.item(fila, 0)
        if not id_item:
            QMessageBox.warning(self, "Error", "No se pudo obtener la meta seleccionada.")
            return

        id_meta = int(id_item.text())
        confirmado = QMessageBox.question(
            self,
            "Eliminar Meta",
            f"¿Está seguro de eliminar la meta con ID {id_meta}?",
            QMessageBox.StandardButton.Yes | QMessageBox.StandardButton.No
        )

        if confirmado == QMessageBox.StandardButton.Yes:
            if self.gestor_metas.eliminar_meta(id_meta):
                if self.meta_en_edicion and self.meta_en_edicion.id_meta == id_meta:
                    self.meta_en_edicion = None
                    self.limpiar_formulario()
                QMessageBox.information(self, "Éxito", "Meta eliminada.")
                self.cargar_metas()
            else:
                QMessageBox.warning(self, "Error", "No se pudo eliminar la meta.")


    def preparar_edicion_meta(self):
        fila = self.ui.tabMetas.currentRow()
        if fila == -1:
            QMessageBox.warning(self, "Advertencia", "Seleccione una meta para editar.")
            return

        id_item = self.ui.tabMetas.item(fila, 0)
        if not id_item:
            QMessageBox.warning(self, "Error", "No se pudo obtener la meta seleccionada.")
            return

        id_meta = int(id_item.text())
        meta = self.gestor_metas.obtener_meta_por_id(id_meta)
        if meta:
            self.meta_en_edicion = meta
            self.ui.tabWidget.setCurrentIndex(0)
            self.ui.txtNombreMeta.setText(meta.nombre)
            self.ui.txtMontoObjetivo.setText(str(meta.monto))
            self.ui.dateEditFechaLimite.setDate(QDate(meta.fecha_limite.year, meta.fecha_limite.month, meta.fecha_limite.day))
            self.actualizar_combo_tipos()
            if self.ui.cbTipoMeta.findText(meta.tipo) == -1:
                self.ui.cbTipoMeta.addItem(meta.tipo)
            self.ui.cbTipoMeta.setCurrentText(meta.tipo)
            self.ui.cbPrioridad.setCurrentText(meta.prioridad)

    def actualizar_combo_tipos(self):
        self.ui.cbTipoMeta.clear()
        self.ui.cbTipoMeta.addItems(self.tipos_meta)

    def cargar_metas(self):
        metas = self.gestor_metas.listar_metas_usuario(self.usuario.usuario)
        self.ui.tabMetas.setRowCount(0)
        self.ui.tabMetas.setColumnCount(6)
        self.ui.tabMetas.setHorizontalHeaderLabels([
            "ID", "Nombre", "Monto", "Fecha Límite", "Tipo", "Progreso (%)"
        ])
        for fila, meta in enumerate(metas):
            self.ui.tabMetas.insertRow(fila)
            self.ui.tabMetas.setItem(fila, 0, QTableWidgetItem(str(meta.id_meta)))
            self.ui.tabMetas.setItem(fila, 1, QTableWidgetItem(meta.nombre))
            self.ui.tabMetas.setItem(fila, 2, QTableWidgetItem(f"${meta.monto:,.2f}"))
            self.ui.tabMetas.setItem(fila, 3, QTableWidgetItem(str(meta.fecha_limite)))
            self.ui.tabMetas.setItem(fila, 4, QTableWidgetItem(meta.tipo))
            self.ui.tabMetas.setItem(fila, 5, QTableWidgetItem(f"{meta.progreso():.1f}%"))

    def limpiar_formulario(self):
        self.ui.txtNombreMeta.clear()
        self.ui.txtMontoObjetivo.clear()
        self.ui.dateEditFechaLimite.setDate(QDate.currentDate())
        self.actualizar_combo_tipos()
        self.ui.cbPrioridad.setCurrentIndex(0)

    def abrir_ventana_eliminar_tipo_meta(self):
        dialog = QDialog(self)
        ui_eliminar = Ui_VistaTipoMetaEliminar()
        ui_eliminar.setupUi(dialog)

        # Cargar tipos en el comboBox
        ui_eliminar.cmbTipoMeta.addItems(self.tipos_meta)

        def eliminar_tipo():
            tipo = ui_eliminar.cmbTipoMeta.currentText()
            if not tipo:
                QMessageBox.warning(self, "Advertencia", "Seleccione un tipo de meta.")
                return

            confirm = QMessageBox.question(
                self,
                "Eliminar Tipo de Meta",
                f"¿Estás seguro de eliminar el tipo de meta '{tipo}'?\nLas metas existentes conservarán su valor.",
                QMessageBox.StandardButton.Yes | QMessageBox.StandardButton.No
            )

            if confirm == QMessageBox.StandardButton.Yes:
                if self.guardar_tipos_meta([t for t in self.tipos_meta if t != tipo]):
                    QMessageBox.information(self, "Éxito", f"Tipo de meta '{tipo}' eliminado.")
                    dialog.accept()

        ui_eliminar.btnAceptar.clicked.connect(eliminar_tipo)
        ui_eliminar.btnCancelar.clicked.connect(dialog.reject)
        dialog.exec()
