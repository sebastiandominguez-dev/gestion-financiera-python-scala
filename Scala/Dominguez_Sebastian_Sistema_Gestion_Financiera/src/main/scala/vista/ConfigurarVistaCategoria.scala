package vista

import java.awt._
import javax.swing._
import javax.swing.WindowConstants
import javax.imageio.ImageIO
import java.io.File

object ConfigurarVistaCategoria {

  def mostrar(vista: VistaCategoria): JDialog = {
    val ventana = new JDialog()
    ventana.setTitle("Agregar Categoría")
    ventana.setModal(true)
    ventana.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE)
    ventana.setContentPane(vista.rootPanel)

    vista.aceptarButton.setIcon(escalar("iconos/imgAceptar.png", 24, 24))
    vista.cancelarButton.setIcon(escalar("iconos/imgCancelar.png", 24, 24))

    ventana.setSize(400, 200)
    ventana.setLocationRelativeTo(null)
    ventana.setIconImage(new ImageIcon("iconos/imgAgregarCategoria.png").getImage)
    ventana
  }

  def escalar(ruta: String, ancho: Int, alto: Int): ImageIcon = {
    val original = new ImageIcon(ruta)
    val img = original.getImage.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH)
    new ImageIcon(img)
  }
}