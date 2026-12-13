import json
import os
import unittest
from contextlib import chdir
from pathlib import Path
from tempfile import TemporaryDirectory
from unittest.mock import patch

from PyQt6.QtCore import QDate
from PyQt6.QtWidgets import QApplication, QMessageBox

from src.almacenamiento import guardar_json, ruta_datos
from src.controlador.ControladorMeta import ControladorMeta
from src.controlador.ControladorNotificaciones import ControladorNotificaciones
from src.controlador.ControladorPresupuesto import ControladorPresupuesto
from src.controlador.ControladorPrincipal import ControladorPrincipal
from src.controlador.ControladorReporte import ControladorReporte
from src.controlador.ControladorTransaccion import ControladorTransaccion
from src.controlador.ControladorUsuario import ControladorUsuario
from src.modelo.Meta import GestorMetas
from src.modelo.Presupuesto import GestorPresupuestos
from src.modelo.Transaccion import GestorTransacciones
from src.modelo.Usuario import GestorUsuarios, Usuario


class PruebasDemostracion(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.app = QApplication.instance() or QApplication([])

    def setUp(self):
        temporal = self.enterContext(TemporaryDirectory(prefix="sgf-demostracion-"))
        self.enterContext(chdir(temporal))
        self.enterContext(patch.dict(os.environ, {"SGF_DATOS_DIR": str(Path(temporal) / "demo")}))
        self.informacion = self.enterContext(patch.object(QMessageBox, "information"))
        self.advertencia = self.enterContext(patch.object(QMessageBox, "warning"))
        self.error = self.enterContext(patch.object(QMessageBox, "critical"))
        self.enterContext(patch.object(QMessageBox, "question", return_value=QMessageBox.StandardButton.Yes))
        self.cuenta = Usuario("Cuenta", "Ficticia", "portfolio.demo")
        self.otra_cuenta = Usuario("Cuenta", "Alterna", "PORTFOLIO.DEMO")

    def tearDown(self):
        self.error.assert_not_called()

    def test_autenticacion_y_aislamiento_de_archivos_antiguos(self):
        marcador = Path("datos", "usuarios.dat")
        marcador.parent.mkdir()
        marcador.write_text("Marcador ficticio", encoding="utf-8")
        login = ControladorUsuario()
        self.assertEqual(login.gestor_usuarios.usuarios, [])
        clave = "ClaveFicticia-2026!"
        registro = login.ui_registro
        registro.txtNombre.setText(self.cuenta.nombre)
        registro.txtApellido.setText(self.cuenta.apellido)
        registro.txtUsuario.setText(self.cuenta.usuario)
        registro.txtContrasenia.setText("abc")
        registro.btnRegistrarse.click()
        self.advertencia.assert_called_once()
        self.assertFalse(ruta_datos("usuarios.json").exists())
        registro.txtContrasenia.setText(clave)
        registro.btnRegistrarse.click()
        self.assertEqual(registro.txtContrasenia.text(), "")

        gestor = GestorUsuarios()
        repetida = Usuario(self.cuenta.nombre, self.cuenta.apellido, self.cuenta.usuario, clave)
        alterna = Usuario(self.otra_cuenta.nombre, self.otra_cuenta.apellido, self.otra_cuenta.usuario, clave)
        self.assertFalse(gestor.agregar_usuario(repetida)[0])
        self.assertTrue(gestor.agregar_usuario(alterna)[0])
        contenido = ruta_datos("usuarios.json").read_text(encoding="utf-8")
        self.assertNotIn(clave, contenido)
        registros = json.loads(contenido)
        self.assertNotEqual(registros[0]["sal"], registros[1]["sal"])
        self.assertNotEqual(registros[0]["contrasena_hash"], registros[1]["contrasena_hash"])
        self.assertEqual(marcador.read_text(encoding="utf-8"), "Marcador ficticio")

        login = ControladorUsuario()
        login.ui_inicio.txtUsuario.setText(self.cuenta.usuario)
        login.ui_inicio.txtContrasenia.setText("ContraseñaFicticiaIncorrecta")
        login.ui_inicio.btnAceptar.click()
        self.assertIsNone(login.usuario_actual)
        login.ui_inicio.txtContrasenia.setText(clave)
        login.ui_inicio.btnAceptar.click()
        self.assertEqual(login.usuario_actual.usuario, self.cuenta.usuario)

    def test_persistencia_escritura_fallida_conserva_el_archivo(self):
        archivo = ruta_datos("ejemplo.json")
        guardar_json(archivo, ["Ensayo"])
        with patch.object(Path, "replace", side_effect=PermissionError("Fallo ficticio")):
            with self.assertRaises(PermissionError):
                guardar_json(archivo, ["Segundo ensayo"])
        self.assertEqual(json.loads(archivo.read_text(encoding="utf-8")), ["Ensayo"])
        self.assertEqual(list(archivo.parent.iterdir()), [archivo])

    def llenar_presupuesto(self, ventana, nombre, periodicidad, gastos_fijos="200"):
        ui = ventana.ui
        ui.txtNombrePresupuesto.setText(nombre)
        ui.txtIngresosNetos.setText("1000")
        ui.txtGastosFijosObligatorios.setText(gastos_fijos)
        ui.txtGastosVariablesNecesarios.setText("100")
        ui.txtGastosDiscrecionales.setText("50")
        ui.cmbPeriodicidad.setCurrentText(periodicidad)
        ui.btnAceptar.click()

    def test_presupuestos_altas_edicion_bajas_y_validaciones(self):
        ventana = ControladorPresupuesto(self.cuenta)
        ui = ventana.ui
        self.llenar_presupuesto(ventana, "Prueba mensual", "Mensual", "-1")
        self.assertEqual(ui.tabPresupuestos.rowCount(), 0)
        self.llenar_presupuesto(ventana, "Prueba mensual", "Mensual")
        self.llenar_presupuesto(ventana, "Duplicado", "Mensual")
        self.assertEqual(ui.tabPresupuestos.rowCount(), 1)
        self.llenar_presupuesto(ventana, "Prueba anual", "Anual")
        self.assertEqual(ui.tabPresupuestos.rowCount(), 2)
        ui.tabPresupuestos.selectRow(0)
        ui.btnEditar.click()
        self.llenar_presupuesto(ventana, "Duplicado anual", "Anual")
        self.llenar_presupuesto(ventana, "Edición inválida", "Mensual", "-5")
        gestor = GestorPresupuestos()
        self.assertEqual(gestor.presupuestos[0].nombre, "Prueba mensual")
        self.llenar_presupuesto(ventana, "Prueba revisada", "Mensual", "250")
        guardados = GestorPresupuestos()
        self.assertEqual(guardados.presupuestos[0].diferencia(), 600)
        self.assertEqual(guardados.listar_por_usuario(self.otra_cuenta.usuario), [])
        ui.tabPresupuestos.selectRow(1)
        ui.btnEliminar.click()
        self.assertEqual(len(GestorPresupuestos().presupuestos), 1)

    def crear_meta(self, ventana, nombre, monto):
        ventana.ui.txtNombreMeta.setText(nombre)
        ventana.ui.txtMontoObjetivo.setText(monto)
        ventana.ui.dateEditFechaLimite.setDate(QDate.currentDate().addDays(14))
        ventana.ui.btnAceptar.click()

    def registrar_transaccion(self, ventana, monto, tipo, categoria, meta_id=None):
        ui = ventana.ui
        ui.txtMonto.setText(monto)
        ui.cbTipoTransaccion.setCurrentText(tipo)
        ui.cbCategoria.setCurrentText(categoria)
        if meta_id is not None:
            ui.cbMetas.setCurrentIndex(ui.cbMetas.findData(meta_id))
        ui.btnAceptar.click()

    def test_metas_y_transacciones_con_aportes_por_id(self):
        metas = ControladorMeta(self.cuenta)
        self.crear_meta(metas, "Objetivo inválido", "nan")
        self.assertEqual(metas.ui.tabMetas.rowCount(), 0)
        self.crear_meta(metas, "Objetivo ficticio", "300")
        self.crear_meta(metas, "Objetivo ficticio", "200")
        primera, segunda = GestorMetas().metas

        transacciones = ControladorTransaccion(self.cuenta)
        self.registrar_transaccion(transacciones, "800", "Ingreso", "Sueldo")
        self.registrar_transaccion(transacciones, "30", "Gasto", "Otros", segunda.id_meta)
        self.assertEqual([m.monto_actual for m in GestorMetas().metas], [0, 30])
        self.assertEqual(len(GestorTransacciones().listar_por_usuario(self.otra_cuenta.usuario)), 0)

        ui = transacciones.ui
        ui.tabTransacciones.selectRow(1)
        ui.btnEditar.click()
        self.registrar_transaccion(transacciones, "80", "Gasto", "Otros", primera.id_meta)
        self.assertEqual([m.monto_actual for m in GestorMetas().metas], [80, 0])

        metas = ControladorMeta(self.cuenta)
        metas.ui.tabMetas.selectRow(0)
        metas.ui.btnEditar.click()
        metas.ui.txtNombreMeta.setText("Meta renombrada")
        metas.ui.btnAceptar.click()
        self.assertEqual(GestorMetas().metas[0].monto_actual, 80)
        transacciones = ControladorTransaccion(self.cuenta)
        ui = transacciones.ui
        self.assertEqual(ui.tabTransacciones.item(1, 6).text(), "Meta renombrada")

        ui.tabTransacciones.selectRow(1)
        ui.btnEditar.click()
        self.registrar_transaccion(transacciones, "80", "Ingreso", "Otros")
        self.assertIsNone(GestorTransacciones().transacciones[1].meta_id)
        self.assertEqual(GestorMetas().metas[0].monto_actual, 0)
        self.registrar_transaccion(transacciones, "60", "Gasto", "Otros", primera.id_meta)
        self.assertEqual(GestorMetas().metas[0].monto_actual, 60)
        ui.tabTransacciones.selectRow(2)
        ui.btnEliminar.click()
        self.assertEqual(GestorMetas().metas[0].monto_actual, 0)
        self.assertEqual(len(GestorTransacciones().transacciones), 2)

        transacciones = ControladorTransaccion(self.cuenta)
        self.registrar_transaccion(transacciones, "25", "Gasto", "Otros", segunda.id_meta)
        metas = ControladorMeta(self.cuenta)
        metas.ui.tabMetas.selectRow(1)
        metas.ui.btnEliminar.click()
        metas = ControladorMeta(self.cuenta)
        self.crear_meta(metas, "Meta nueva", "200")
        nuevas = GestorMetas().metas
        self.assertNotEqual(nuevas[-1].id_meta, segunda.id_meta)
        self.assertEqual(nuevas[-1].monto_actual, 0)
        self.assertEqual(GestorMetas().listar_por_usuario(self.otra_cuenta.usuario), [])

    def test_preferencias_por_usuario_y_categorias_historicas(self):
        metas = ControladorMeta(self.cuenta)
        self.assertTrue(metas.guardar_tipos_meta(["Ensayo"]))
        self.crear_meta(metas, "Fondo ficticio", "200")
        self.assertTrue(metas.guardar_tipos_meta(["Otro tipo"]))
        metas = ControladorMeta(self.cuenta)
        metas.ui.tabMetas.selectRow(0)
        metas.ui.btnEditar.click()
        self.assertEqual(metas.ui.cbTipoMeta.currentText(), "Ensayo")
        self.assertNotIn("Otro tipo", ControladorMeta(self.otra_cuenta).tipos_meta)

        ventana = ControladorTransaccion(self.cuenta)
        self.assertTrue(ventana.guardar_categorias(["Ensayo"]))
        self.registrar_transaccion(ventana, "9", "Gasto", "Ensayo")
        self.assertTrue(ventana.guardar_categorias(["Otra categoría"]))
        ventana = ControladorTransaccion(self.cuenta)
        ventana.ui.tabTransacciones.selectRow(0)
        ventana.ui.btnEditar.click()
        self.assertEqual(ventana.ui.cbCategoria.currentText(), "Ensayo")
        self.assertNotIn("Otra categoría", ControladorTransaccion(self.otra_cuenta).categorias)

    def test_reportes_graficos_notificaciones_y_pantalla_principal(self):
        inicial = ControladorReporte(self.otra_cuenta)
        self.assertEqual(inicial.ui.lblTotalIngresos.text(), "$0.00")
        self.assertEqual(inicial.ui.lblPorcentajeCumplimiento.text(), "0.00%")
        self.assertEqual(inicial.ui.cbMetas.count(), 0)
        self.assertGreater(inicial.ui.listWidgetSugerencia.count(), 0)
        self.assertTrue(ControladorNotificaciones(self.otra_cuenta).tiene_advertencias())

        self.llenar_presupuesto(ControladorPresupuesto(self.cuenta), "Demo mensual", "Mensual")
        metas = ControladorMeta(self.cuenta)
        self.crear_meta(metas, "Fondo ficticio", "200")
        meta = GestorMetas().metas[0]
        ventana = ControladorTransaccion(self.cuenta)
        self.registrar_transaccion(ventana, "1000", "Ingreso", "Sueldo")
        self.registrar_transaccion(ventana, "50", "Gasto", "Otros", meta.id_meta)
        self.registrar_transaccion(ventana, "5", "Gasto", "Comida")
        self.registrar_transaccion(ventana, "5", "Gasto", "Ocio")

        reporte = ControladorReporte(self.cuenta)
        ui = reporte.ui
        self.assertEqual(ui.lblTotalIngresos.text(), "$1,000.00")
        self.assertEqual(ui.lblTotalEgresos.text(), "$60.00")
        self.assertEqual(ui.lblPorcentajeCumplimiento.text(), "35.00%")
        self.assertEqual(ui.lblMontoRestante.text(), "$150.00")
        self.assertEqual(ui.pbProgresoMeta.value(), 25)
        self.assertEqual(ui.dateEditFechaLimite.date().toPyDate(), meta.fecha_limite)
        self.assertEqual(ui.tabGastosInusuales.rowCount(), 1)
        self.assertGreater(ui.listWidgetSugerencia.count(), 0)

        vistas = (ui.gvGraficoMontoAsignadoPresupuesto, ui.gvGraficoMontoGastadoPresupuesto)
        for indice in (1, 2, 3, 0):
            ui.cbCategoriaPresupuesto.setCurrentIndex(indice)
            self.app.processEvents()
            self.assertEqual([v.chart().title() for v in vistas], ["Monto Asignado", "Monto Gastado"])
            self.assertEqual([len(v.chart().series()) for v in vistas], [1, 1])
        self.assertEqual(ui.gvGrafico2Transacciones.chart().series()[0].count(), 3)
        self.assertEqual(ui.gvGrafico1Metas.chart().series()[0].count(), 2)

        reporte.show()
        ui.tabWidget.setCurrentWidget(ui.tab_mostrarMetas)
        self.app.processEvents()
        self.assertTrue(all(v.isVisible() and not v.grab().isNull() for v in vistas))
        reporte.close()

        principal = ControladorPrincipal(self.cuenta)
        self.assertIn("$940.00", principal.ui.lblMontoTotalUsuario.text())
        self.assertFalse(principal.ui.label.pixmap().isNull())
        self.assertFalse(principal.ui.actionicoReporte.icon().isNull())
        login = ControladorUsuario()
        self.assertFalse(login.ui_inicio.lblImagen.pixmap().isNull())
        self.assertFalse(login.ui_registro.lblImagen.pixmap().isNull())


if __name__ == "__main__":
    unittest.main()
