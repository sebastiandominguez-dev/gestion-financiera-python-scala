package vista

import java.awt._
import javax.swing._
import javax.swing.ImageIcon
import javax.swing.WindowConstants

object ConfigurarVistaRegistro {

  def escalarImagen(ruta: String, ancho: Int, alto: Int): ImageIcon = {
    val original = new ImageIcon(ruta)
    val imagen = original.getImage.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH)
    new ImageIcon(imagen)
  }

  def mostrar(vista: VistaRegistro): JDialog = {
    val ventana = new JDialog()
    ventana.setTitle("Registro de Usuario")
    ventana.setModal(true)
    ventana.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE)

    val icono = new ImageIcon("iconos/imgRegistrarUsuario.png")
    ventana.setIconImage(icono.getImage)

    ventana.setContentPane(vista.rootPanel)

    val imagenEscalada = escalarImagen("iconos/imgRegistrarUsuario.png", 200, 200)
    vista.lblImagenRegistroUsuario.setIcon(imagenEscalada)
    vista.lblImagenRegistroUsuario.setText("") // Quitar texto

    vista.verButton.setText("")
    vista.verButton.setIcon(escalarImagen("iconos/imgVer.png", 16, 16))
    vista.cancelarButton.setIcon(escalarImagen("iconos/imgCancelar.png", 24, 24))
    vista.registrarseButton.setIcon(escalarImagen("iconos/imgAceptar.png", 24, 24))

    ventana.pack()
    ventana.setSize(800, 400)
    ventana.setLocationRelativeTo(null)
    ventana
  }
}
