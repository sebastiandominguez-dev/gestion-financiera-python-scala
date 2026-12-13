package vista

import java.awt._
import javax.swing._
import javax.swing.ImageIcon
import javax.swing.WindowConstants

object ConfigurarVistaInicioSesion {

  def escalarImagen(ruta: String, ancho: Int, alto: Int): ImageIcon = {
    val original = new ImageIcon(ruta)
    val imagen = original.getImage.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH)
    new ImageIcon(imagen)
  }

  def mostrar(vista: VistaInicioSesion): JDialog = {
    val ventana = new JDialog()
    ventana.setTitle("Inicio de Sesión")
    ventana.setModal(true)
    ventana.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE)

    ventana.setContentPane(vista.rootPanel)

    val imagenEscalada = escalarImagen("iconos/imgInicioSesion.png", 200, 200)
    vista.lblImagenInicioSesion.setIcon(imagenEscalada)
    vista.lblImagenInicioSesion.setText("")
    vista.verButton.setText("")

    vista.verButton.setIcon(escalarImagen("iconos/imgVer.png", 16, 16))
    vista.registrarseButton.setIcon(escalarImagen("iconos/imgRegistrarUsuario.png", 24, 24))
    vista.aceptarButton.setIcon(escalarImagen("iconos/imgAceptar.png", 24, 24))
    vista.cancelarButton.setIcon(escalarImagen("iconos/imgCancelar.png", 24, 24))

    ventana.pack()
    ventana.setSize(800, 400)
    ventana.setLocationRelativeTo(null)
    ventana.setIconImage(new ImageIcon("iconos/imgInicioSesion.png").getImage)
    ventana
  }
}
