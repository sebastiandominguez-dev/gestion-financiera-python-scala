from PyQt6.QtGui import QPixmap
from PyQt6.QtWidgets import QMainWindow, QMessageBox, QStyle

from src.controlador.ControladorNotificaciones import ControladorNotificaciones
from src.controlador.ControladorPresupuesto import ControladorPresupuesto
from src.controlador.ControladorReporte import ControladorReporte
from src.controlador.ControladorTransaccion import ControladorTransaccion
from src.modelo.Transaccion import GestorTransacciones
from src.vista.VistaPrincipal import Ui_Principal
from src.controlador.ControladorMeta import ControladorMeta

class ControladorPrincipal(QMainWindow):
    def __init__(self, usuario):
        super().__init__()
        self.usuario = usuario
        self.ui = Ui_Principal()
        self.ui.setupUi(self)
        self.configurar_interfaz()
        self.conectar_acciones()

        self.gestor_transacciones = GestorTransacciones()

        self.mostrar_monto_total_usuario()


    def mostrar_monto_total_usuario(self):
        self.gestor_transacciones.transacciones = self.gestor_transacciones.cargar_datos()

        transacciones = self.gestor_transacciones.listar_por_usuario(self.usuario.usuario)
        total_ingresos = sum(t.monto for t in transacciones if t.tipo == "Ingreso")
        total_gastos = sum(t.monto for t in transacciones if t.tipo == "Gasto")
        total = total_ingresos - total_gastos

        self.ui.lblMontoTotalUsuario.setText(
            f"<html><head/><body><p><span style=\" color:#008200;\">${total:,.2f}</span></p></body></html>"
        )

    def configurar_interfaz(self):
        nombre_completo = f"{self.usuario.nombre} {self.usuario.apellido}"
        self.ui.lblNombreUsuario.setText(f"Bienvenid@, {nombre_completo}")

        if self.ui.label.pixmap().isNull():
            fondo = QPixmap(1, 1)
            fondo.fill(self.palette().window().color())
            self.ui.label.setPixmap(fondo)

        iconos_alternativos = (
            (self.ui.actionicoMetaFinanciera, QStyle.StandardPixmap.SP_DialogApplyButton),
            (self.ui.actionicoPresupuesto, QStyle.StandardPixmap.SP_DirIcon),
            (self.ui.actionicoTransacciones, QStyle.StandardPixmap.SP_ArrowRight),
            (self.ui.actionicoReporte, QStyle.StandardPixmap.SP_FileIcon),
            (self.ui.actionicoNotificaciones, QStyle.StandardPixmap.SP_MessageBoxWarning),
            (self.ui.actionicoAcercaDe, QStyle.StandardPixmap.SP_MessageBoxInformation),
        )
        for accion, icono in iconos_alternativos:
            if accion.icon().isNull():
                accion.setIcon(self.style().standardIcon(icono))

    def conectar_acciones(self):
        self.ui.actionMeta_Financiera.triggered.connect(self.abrir_metas)
        self.ui.actionPresupuesto.triggered.connect(self.abrir_presupuesto)
        self.ui.actionTransacciones.triggered.connect(self.abrir_transacciones)
        self.ui.actionReporte.triggered.connect(self.abrir_reporte)
        self.ui.actionNotificaciones.triggered.connect(self.abrir_notificaciones)
        self.ui.actionSalir.triggered.connect(self.close)

        self.ui.actionicoMetaFinanciera.triggered.connect(self.abrir_metas)
        self.ui.actionicoPresupuesto.triggered.connect(self.abrir_presupuesto)
        self.ui.actionicoTransacciones.triggered.connect(self.abrir_transacciones)
        self.ui.actionicoReporte.triggered.connect(self.abrir_reporte)
        self.ui.actionicoNotificaciones.triggered.connect(self.abrir_notificaciones)
        self.ui.actionicoAcercaDe.triggered.connect(self.abrir_acerca_de)

        self.ui.actionAcerca_De.triggered.connect(self.abrir_acerca_de)

    def abrir_metas(self):
        dialogo_meta = ControladorMeta(self.usuario)
        dialogo_meta.exec()

    def abrir_presupuesto(self):
        try:
            ventana = ControladorPresupuesto(self.usuario)
            ventana.exec()
        except Exception as e:
            print(f"[ERROR] Al abrir la ventana de presupuesto: {e}")

    def abrir_transacciones(self):
        ventana = ControladorTransaccion(self.usuario, self)
        ventana.exec()
        self.mostrar_monto_total_usuario()

    def abrir_reporte(self):
        ventana = ControladorReporte(self.usuario)
        ventana.exec()

    def abrir_notificaciones(self):
        ventana = ControladorNotificaciones(self.usuario, self)

        if ventana.tiene_advertencias():
            QMessageBox.warning(
                self,
                "Advertencia",
                "Hay notificaciones importantes que requieren tu atención."
            )

        ventana.exec()

    def abrir_acerca_de(self):
        QMessageBox.information(self, "Acerca De", "Sistema de Gestión Financiera\nCreado por: Sebastián Domínguez G.")
