from PyQt6 import QtCore, QtWidgets
from PyQt6.QtWidgets import QDialog, QMessageBox
from src.modelo.Usuario import Usuario, GestorUsuarios
from src.vista.VistaInicioSesion import Ui_IniciarSesion
from src.vista.VistaRegistro import Ui_Registrar

class ControladorUsuario:
    def __init__(self):
        self.gestor_usuarios = GestorUsuarios()
        self.usuario_actual = None

        self.ventana_inicio = QDialog()
        self.ui_inicio = Ui_IniciarSesion()
        self.ui_inicio.setupUi(self.ventana_inicio)
        self.configurar_inicio_sesion()

        self.ventana_registro = QDialog()
        self.ui_registro = Ui_Registrar()
        self.ui_registro.setupUi(self.ventana_registro)
        self.configurar_registro()

        for ui in (self.ui_inicio, self.ui_registro):
            if ui.lblImagen.pixmap().isNull():
                icono = ui.lblImagen.style().standardIcon(QtWidgets.QStyle.StandardPixmap.SP_ComputerIcon)
                ui.lblImagen.setScaledContents(False)
                ui.lblImagen.setAlignment(QtCore.Qt.AlignmentFlag.AlignCenter)
                ui.lblImagen.setPixmap(icono.pixmap(48, 48))
            if ui.btMostrarContrasenia.icon().isNull():
                ui.btMostrarContrasenia.setText("Ver")

    def mostrar(self):
        return self.ventana_inicio.exec() == QDialog.DialogCode.Accepted

    def configurar_inicio_sesion(self):
        self.ui_inicio.btnAceptar.clicked.connect(self.verificar_inicio_sesion)
        self.ui_inicio.btnCancelar.clicked.connect(self.ventana_inicio.close)
        self.ui_inicio.btnRegistrarse.clicked.connect(self.mostrar_ventana_registro)
        self.ui_inicio.btMostrarContrasenia.clicked.connect(self.toggle_contrasenia_inicio)

        self.ui_inicio.txtContrasenia.setEchoMode(QtWidgets.QLineEdit.EchoMode.Password)

    def verificar_inicio_sesion(self):
        usuario = self.ui_inicio.txtUsuario.text().strip()
        contrasena = self.ui_inicio.txtContrasenia.text().strip()

        encontrado = self.gestor_usuarios.verificar_credenciales(usuario, contrasena)
        if encontrado:
            self.usuario_actual = encontrado
            self.ui_inicio.txtContrasenia.clear()
            QMessageBox.information(self.ventana_inicio, "Bienvenido", f"Inicio de sesión exitoso, {encontrado.nombre}")
            self.ventana_inicio.accept()
        else:
            QMessageBox.warning(self.ventana_inicio, "Error", "Usuario o contraseña incorrectos")

    def mostrar_ventana_registro(self):
        self.limpiar_campos_registro()
        self.ventana_registro.exec()

    def toggle_contrasenia_inicio(self):
        modo_actual = self.ui_inicio.txtContrasenia.echoMode()
        nuevo_modo = QtWidgets.QLineEdit.EchoMode.Normal if modo_actual == QtWidgets.QLineEdit.EchoMode.Password else QtWidgets.QLineEdit.EchoMode.Password
        self.ui_inicio.txtContrasenia.setEchoMode(nuevo_modo)

    def configurar_registro(self):
        self.ui_registro.btnRegistrarse.clicked.connect(self.registrar_usuario)
        self.ui_registro.btnCancelar.clicked.connect(self.ventana_registro.reject)
        self.ui_registro.btMostrarContrasenia.clicked.connect(self.toggle_contrasenia_registro)

        self.ui_registro.txtContrasenia.setEchoMode(QtWidgets.QLineEdit.EchoMode.Password)

    def registrar_usuario(self):
        nombre = self.ui_registro.txtNombre.text().strip()
        apellido = self.ui_registro.txtApellido.text().strip()
        usuario = self.ui_registro.txtUsuario.text().strip()
        contrasena = self.ui_registro.txtContrasenia.text().strip()

        nuevo_usuario = Usuario(nombre, apellido, usuario, contrasena)
        try:
            exito, mensaje = self.gestor_usuarios.agregar_usuario(nuevo_usuario)
        except OSError as error:
            QMessageBox.critical(self.ventana_registro, "Error", f"No se pudo guardar el usuario.\n{error}")
            return

        if exito:
            self.ui_registro.txtContrasenia.clear()
            QMessageBox.information(self.ventana_registro, "Éxito", mensaje)
            self.ventana_registro.accept()
        else:
            QMessageBox.warning(self.ventana_registro, "Error", mensaje)

    def toggle_contrasenia_registro(self):
        modo_actual = self.ui_registro.txtContrasenia.echoMode()
        nuevo_modo = QtWidgets.QLineEdit.EchoMode.Normal if modo_actual == QtWidgets.QLineEdit.EchoMode.Password else QtWidgets.QLineEdit.EchoMode.Password
        self.ui_registro.txtContrasenia.setEchoMode(nuevo_modo)

    def limpiar_campos_registro(self):
        self.ui_registro.txtNombre.clear()
        self.ui_registro.txtApellido.clear()
        self.ui_registro.txtUsuario.clear()
        self.ui_registro.txtContrasenia.clear()
