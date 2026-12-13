from PyQt6.QtWidgets import QAbstractItemView, QDialog, QMessageBox, QTableWidgetItem
from PyQt6.QtCore import QDate

from src.almacenamiento import guardar_json, leer_json, ruta_preferencias
from src.vista.VistaCategoria import Ui_VistaCategoria
from src.vista.VistaEliminarCategoria import Ui_VistaEliminarCategoria
from src.vista.VistaTransaccion import Ui_Transaccion
from src.modelo.Transaccion import Transaccion, GestorTransacciones
from src.modelo.Meta import GestorMetas

class ControladorTransaccion(QDialog):
    def __init__(self, usuario, principal=None):
        super().__init__()
        self.usuario = usuario
        self.principal = principal
        self.ui = Ui_Transaccion()
        self.ui.setupUi(self)
        self.ui.tabTransacciones.setEditTriggers(QAbstractItemView.EditTrigger.NoEditTriggers)

        self.gestor = GestorTransacciones()
        self.gestor_metas = GestorMetas()
        self.transaccion_en_edicion = None

        self.ui.dateEditFechaTransaccion.setDate(QDate.currentDate())
        self.cargar_metas()

        self.ui.btnAceptar.clicked.connect(self.registrar_o_actualizar)
        self.ui.btnCancelar.clicked.connect(self.close)
        self.ui.btnCancelar_2.clicked.connect(self.close)
        self.ui.btnEliminar.clicked.connect(self.eliminar_transaccion)
        self.ui.btnEditar.clicked.connect(self.preparar_edicion)

        self.archivo_categorias = ruta_preferencias("categorias", self.usuario.usuario)
        self.categorias = self.cargar_categorias()
        self.actualizar_combo_categoria()
        self.ui.btnAgregarCategoria.clicked.connect(self.abrir_ventana_categoria)
        self.ui.btnEliminarCategoria.clicked.connect(self.abrir_ventana_eliminar_categoria)



        self.mostrar_transacciones()
        self.ui.cbTipoTransaccion.currentTextChanged.connect(self.actualizar_visibilidad_meta)
        self.actualizar_visibilidad_meta()


    def cargar_metas(self):
        self.ui.cbMetas.clear()
        metas = self.gestor_metas.listar_por_usuario(self.usuario.usuario)
        self.ui.cbMetas.addItem("Ninguna")
        for meta in metas:
            self.ui.cbMetas.addItem(meta.nombre, meta.id_meta)

    def registrar_o_actualizar(self):
        try:
            monto = float(self.ui.txtMonto.text())
            tipo = self.ui.cbTipoTransaccion.currentText()
            categoria = self.ui.cbCategoria.currentText()
            fecha = self.ui.dateEditFechaTransaccion.date().toPyDate()
            descripcion = self.ui.textEditDescripcion.toPlainText()
            meta_id = self.ui.cbMetas.currentData() if tipo == "Gasto" else None
            meta = self.ui.cbMetas.currentText() if meta_id is not None else None

            nueva = Transaccion(
                id_transaccion=0,
                monto=monto,
                tipo=tipo,
                categoria=categoria,
                fecha=fecha,
                descripcion=descripcion,
                meta_asociada=meta,
                usuario_id=self.usuario.usuario,
                meta_id=meta_id
            )

            if not nueva.es_valida():
                raise ValueError("Datos inválidos")

            if self.transaccion_en_edicion:
                nueva.id_transaccion = self.transaccion_en_edicion.id_transaccion
                guardada = self.gestor.actualizar_transaccion(nueva)
                mensaje = "Transacción actualizada correctamente."
            else:
                guardada = self.gestor.agregar_transaccion(nueva)
                mensaje = "Transacción registrada."

            if not guardada:
                QMessageBox.warning(self, "Error", "No se pudo guardar la transacción.")
                return
            QMessageBox.information(self, "Transacciones", mensaje)
            if self.principal:
                self.principal.mostrar_monto_total_usuario()

            self.transaccion_en_edicion = None
            self.limpiar_formulario()
            self.mostrar_transacciones()

        except Exception as e:
            QMessageBox.critical(self, "Error", f"Error al registrar transacción:\n{e}")

    def mostrar_transacciones(self):
        transacciones = self.gestor.listar_por_usuario(self.usuario.usuario)
        tabla = self.ui.tabTransacciones
        tabla.setRowCount(0)
        tabla.setColumnCount(7)
        tabla.setHorizontalHeaderLabels([
            "ID", "Monto", "Tipo", "Categoría", "Fecha", "Descripción", "Meta Asociada"
        ])

        for fila, t in enumerate(transacciones):
            tabla.insertRow(fila)
            tabla.setItem(fila, 0, QTableWidgetItem(str(t.id_transaccion)))
            tabla.setItem(fila, 1, QTableWidgetItem(f"${t.monto:,.2f}"))
            tabla.setItem(fila, 2, QTableWidgetItem(t.tipo))
            tabla.setItem(fila, 3, QTableWidgetItem(t.categoria))
            tabla.setItem(fila, 4, QTableWidgetItem(str(t.fecha)))
            tabla.setItem(fila, 5, QTableWidgetItem(t.descripcion))
            meta = self.gestor_metas.obtener_meta_por_id(t.meta_id)
            nombre_meta = meta.nombre if meta and meta.usuario_id == t.usuario_id else t.meta_asociada
            tabla.setItem(fila, 6, QTableWidgetItem(nombre_meta or "Ninguna"))

    def preparar_edicion(self):
        fila = self.ui.tabTransacciones.currentRow()
        if fila == -1:
            QMessageBox.warning(self, "Editar", "Selecciona una transacción.")
            return

        id_transaccion = int(self.ui.tabTransacciones.item(fila, 0).text())
        transaccion = next((t for t in self.gestor.transacciones if t.id_transaccion == id_transaccion), None)

        if transaccion:
            self.transaccion_en_edicion = transaccion
            self.ui.tabWidget.setCurrentIndex(0)

            self.ui.txtMonto.setText(str(transaccion.monto))
            self.ui.cbTipoTransaccion.setCurrentText(transaccion.tipo)
            self.actualizar_combo_categoria()
            if self.ui.cbCategoria.findText(transaccion.categoria) == -1:
                self.ui.cbCategoria.addItem(transaccion.categoria)
            self.ui.cbCategoria.setCurrentText(transaccion.categoria)
            self.ui.dateEditFechaTransaccion.setDate(QDate(transaccion.fecha.year, transaccion.fecha.month, transaccion.fecha.day))
            self.ui.textEditDescripcion.setPlainText(transaccion.descripcion)
            self.cargar_metas()
            if transaccion.meta_id is not None:
                indice = self.ui.cbMetas.findData(transaccion.meta_id)
                if indice == -1:
                    self.ui.cbMetas.addItem(transaccion.meta_asociada, transaccion.meta_id)
                    indice = self.ui.cbMetas.count() - 1
                self.ui.cbMetas.setCurrentIndex(indice)
        else:
            QMessageBox.warning(self, "Error", "Transacción no encontrada.")

    def eliminar_transaccion(self):
        fila = self.ui.tabTransacciones.currentRow()
        if fila == -1:
            QMessageBox.warning(self, "Eliminar", "Seleccione una transacción.")
            return

        id_transaccion = int(self.ui.tabTransacciones.item(fila, 0).text())
        confirmado = QMessageBox.question(self, "Confirmar", "¿Eliminar esta transacción?",
                                          QMessageBox.StandardButton.Yes | QMessageBox.StandardButton.No)
        if confirmado == QMessageBox.StandardButton.Yes:
            try:
                eliminada = self.gestor.eliminar_por_id(id_transaccion)
            except OSError as error:
                QMessageBox.critical(self, "Error", f"No se pudo eliminar la transacción.\n{error}")
                return
            if not eliminada:
                return
            if self.transaccion_en_edicion and self.transaccion_en_edicion.id_transaccion == id_transaccion:
                self.transaccion_en_edicion = None
                self.limpiar_formulario()
            QMessageBox.information(self, "Eliminado", "Transacción eliminada.")
            self.mostrar_transacciones()
            if self.principal:
                self.principal.mostrar_monto_total_usuario()

    def limpiar_formulario(self):
        self.ui.txtMonto.clear()
        self.ui.cbTipoTransaccion.setCurrentIndex(0)
        self.actualizar_combo_categoria()
        self.ui.dateEditFechaTransaccion.setDate(QDate.currentDate())
        self.ui.textEditDescripcion.clear()
        self.cargar_metas()

    def cargar_categorias(self):
        return leer_json(self.archivo_categorias, ["Comida", "Transporte", "Salud", "Ocio", "Sueldo", "Otros"])

    def guardar_categorias(self, categorias):
        try:
            guardar_json(self.archivo_categorias, categorias)
        except OSError as error:
            QMessageBox.critical(self, "Error", f"No se pudieron guardar las categorías.\n{error}")
            return False
        self.categorias = categorias
        self.actualizar_combo_categoria()
        return True

    def actualizar_combo_categoria(self):
        self.ui.cbCategoria.clear()
        self.ui.cbCategoria.addItems(self.categorias)

    def abrir_ventana_categoria(self):
        dialog = QDialog(self)
        ui_categoria = Ui_VistaCategoria()
        ui_categoria.setupUi(dialog)

        def guardar_categoria():
            nueva = ui_categoria.txtCategoria.text().strip()
            if nueva and nueva not in self.categorias:
                if self.guardar_categorias([*self.categorias, nueva]):
                    QMessageBox.information(self, "Éxito", "Categoría agregada.")
                    dialog.accept()
            else:
                QMessageBox.warning(self, "Error", "Categoría inválida o ya existente.")

        ui_categoria.btnAceptar.clicked.connect(guardar_categoria)
        ui_categoria.btnCancelar.clicked.connect(dialog.reject)
        dialog.exec()

    def actualizar_visibilidad_meta(self):
        es_gasto = self.ui.cbTipoTransaccion.currentText() == "Gasto"
        self.ui.cbMetas.setVisible(es_gasto)
        self.ui.lblAsociarMeta.setVisible(es_gasto)

        if not es_gasto:
            self.ui.cbMetas.setCurrentIndex(0)

    def abrir_ventana_eliminar_categoria(self):
        dialog = QDialog(self)
        ui = Ui_VistaEliminarCategoria()
        ui.setupUi(dialog)

        ui.comboBox.addItems(self.categorias)

        def eliminar():
            categoria = ui.comboBox.currentText()
            if not categoria:
                QMessageBox.warning(self, "Advertencia", "Seleccione una categoría.")
                return

            confirm = QMessageBox.question(
                self,
                "Eliminar Categoría",
                f"¿Seguro que deseas eliminar la categoría '{categoria}'?\nLas transacciones que usen esta categoría conservarán su valor.",
                QMessageBox.StandardButton.Yes | QMessageBox.StandardButton.No
            )

            if confirm == QMessageBox.StandardButton.Yes:
                if self.guardar_categorias([c for c in self.categorias if c != categoria]):
                    QMessageBox.information(self, "Éxito", f"Categoría '{categoria}' eliminada.")
                    dialog.accept()

        ui.btnAceptar.clicked.connect(eliminar)
        ui.btnCancelar.clicked.connect(dialog.reject)
        dialog.exec()
