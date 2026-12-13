package controlador

import modelo.{Usuario, GestorUsuarios}
import vista.{VistaInicioSesion, VistaRegistro, ConfigurarVistaInicioSesion, ConfigurarVistaRegistro}

import javax.swing._

class ControladorUsuario {

  private val gestor = new GestorUsuarios()
  var usuarioActual: Option[Usuario] = None

  private val vistaInicio = new VistaInicioSesion
  private val vistaRegistro = new VistaRegistro

  private var dialogoInicio: Option[JDialog] = None
  private var dialogoRegistro: Option[JDialog] = None

  def mostrar(): Boolean = {
    configurarInicioSesion()
    configurarRegistro()
    val dialogo = ConfigurarVistaInicioSesion.mostrar(vistaInicio)
    dialogoInicio = Some(dialogo)
    dialogo.setVisible(true)
    usuarioActual.isDefined
  }

  private def configurarInicioSesion(): Unit = {
    vistaInicio.aceptarButton.addActionListener(_ => verificarInicioSesion())
    vistaInicio.cancelarButton.addActionListener(_ => System.exit(0))
    vistaInicio.verButton.addActionListener(_ => togglePassword(vistaInicio.passwordField1))
    vistaInicio.registrarseButton.addActionListener(_ => mostrarVentanaRegistro())
  }

  private def verificarInicioSesion(): Unit = {
    val user = vistaInicio.txtUsuario.getText.trim
    val pass = new String(vistaInicio.passwordField1.getPassword)

    gestor.verificarCredenciales(user, pass) match {
      case Some(u) =>
        usuarioActual = Some(u)
        JOptionPane.showMessageDialog(null, s"Bienvenid@ ${u.nombre}!")
        dialogoInicio.foreach(_.dispose())
        val controladorPrincipal = new ControladorPrincipal(u)
        controladorPrincipal.mostrar()
      case None =>
        JOptionPane.showMessageDialog(null, "Usuario o contraseña incorrectos", "Error", JOptionPane.ERROR_MESSAGE)
    }
  }

  private def mostrarVentanaRegistro(): Unit = {
    limpiarCamposRegistro()
    val dialogo = ConfigurarVistaRegistro.mostrar(vistaRegistro)
    dialogoRegistro = Some(dialogo)
    dialogo.setVisible(true)
  }

  private def configurarRegistro(): Unit = {
    vistaRegistro.verButton.addActionListener(_ => togglePassword(vistaRegistro.txtContrasenia))
    vistaRegistro.cancelarButton.addActionListener(_ => {
      dialogoRegistro.foreach(_.dispose())
    })
    vistaRegistro.registrarseButton.addActionListener(_ => registrarUsuario())
  }

  private def registrarUsuario(): Unit = {
    val nombre = vistaRegistro.txtNombre.getText.trim
    val apellido = vistaRegistro.txtApellido.getText.trim
    val usuario = vistaRegistro.txtUsuario.getText.trim
    val contrasena = new String(vistaRegistro.txtContrasenia.getPassword)

    val nuevo = Usuario(nombre, apellido, usuario, contrasena)
    val (exito, mensaje) = gestor.agregarUsuario(nuevo)

    if (exito) {
      JOptionPane.showMessageDialog(null, mensaje)
      limpiarCamposRegistro()
      dialogoRegistro.foreach(_.dispose())
    } else {
      JOptionPane.showMessageDialog(null, mensaje, "Error", JOptionPane.ERROR_MESSAGE)
    }
  }

  private def limpiarCamposRegistro(): Unit = {
    vistaRegistro.txtNombre.setText("")
    vistaRegistro.txtApellido.setText("")
    vistaRegistro.txtUsuario.setText("")
    vistaRegistro.txtContrasenia.setText("")
  }

  private def togglePassword(passwordField: JPasswordField): Unit = {
    val visible = passwordField.getEchoChar == 0.toChar
    if (visible) {
      passwordField.setEchoChar('•')
    } else {
      passwordField.setEchoChar(0.toChar)
    }
  }
}
