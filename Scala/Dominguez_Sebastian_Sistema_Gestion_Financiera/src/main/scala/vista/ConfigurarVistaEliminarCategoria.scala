package vista

import java.awt._
import javax.swing._
import javax.imageio.ImageIO
import java.io.File
import javax.swing.WindowConstants

object ConfigurarVistaEliminarCategoria {

  def mostrar(vista: EliminarCategoria): JDialog = {
    val ventana = new JDialog()
    ventana.setTitle("Eliminar Categoría")
    ventana.setModal(true)
    ventana.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE)
    ventana.setContentPane(vista.rootPanel)

    vista.aceptarButton.setIcon(escalar("iconos/imgAceptar.png", 24, 24))
    vista.cancelarButton.setIcon(escalar("iconos/imgCancelar.png", 24, 24))

    ventana.setSize(400, 200)
    ventana.setLocationRelativeTo(null)
    ventana.setIconImage(new ImageIcon("iconos/imgEliminarCategoria.png").getImage)
    ventana
  }

  def escalar(ruta: String, ancho: Int, alto: Int): ImageIcon = {
    val original = new ImageIcon(ruta)
    val imagen = original.getImage.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH)
    new ImageIcon(imagen)
  }
}