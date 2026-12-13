package vista

import java.awt._
import javax.swing._
import javax.imageio.ImageIO
import java.io.File
import java.awt.image.BufferedImage
import javax.swing.WindowConstants

object ConfigurarVistaMeta {

  def mostrar(vista: VistaMeta): JDialog = {
    val ventana = new JDialog(null.asInstanceOf[Frame], "Gestión de Metas", true)
    ventana.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE)
    ventana.setContentPane(vista.panel1)

    vista.lblImagenMeta.setIcon(escalar("iconos/imgMetas.png", 150, 150))
    vista.lblImagenMeta.setText("")

    vista.lblImagenMostrarMetas.setIcon(escalar("iconos/imgMostrarMetas.png", 150, 150))
    vista.lblImagenMostrarMetas.setText("")

    vista.aceptarButton.setIcon(escalar("iconos/imgAceptar.png", 24, 24))
    vista.cancelarButton.setIcon(escalar("iconos/imgCancelar.png", 24, 24))
    vista.agregarTipoMetaButton.setIcon(escalar("iconos/imgAgregarTipoMeta.png", 24, 24))
    vista.eliminarTipoMetaButton.setIcon(escalar("iconos/imgEliminarTipoMeta.png", 24, 24))
    vista.editarButton.setIcon(escalar("iconos/imgEditar.png", 24, 24))
    vista.eliminarButton.setIcon(escalar("iconos/imgEliminar.png", 24, 24))
    vista.cancelarButton1.setIcon(escalar("iconos/imgCancelar.png", 24, 24))

    ventana.setSize(900, 600)
    ventana.setLocationRelativeTo(null)
    ventana.setIconImage(new ImageIcon("iconos/imgMetas.png").getImage)

    ventana.setModalityType(Dialog.ModalityType.APPLICATION_MODAL)
    ventana.setAlwaysOnTop(true)
    ventana.setFocusable(true)

    ventana
  }


  def escalar(ruta: String, ancho: Int, alto: Int): ImageIcon = {
    val original = new ImageIcon(ruta)
    val imagen = original.getImage.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH)
    new ImageIcon(imagen)
  }
}
