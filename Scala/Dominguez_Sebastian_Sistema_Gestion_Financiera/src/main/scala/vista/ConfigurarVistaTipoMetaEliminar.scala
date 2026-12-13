package vista

import java.awt._
import javax.swing._
import javax.swing.WindowConstants

object ConfigurarVistaTipoMetaEliminar {

  def mostrar(vista: VistaTipoMetaEliminar, owner: Window): JDialog = {
    val ventana = new JDialog(owner, "Eliminar Tipo de Meta", Dialog.ModalityType.DOCUMENT_MODAL)
    ventana.setTitle("Eliminar Tipo de Meta")
    ventana.setModal(true)
    ventana.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE)
    ventana.setContentPane(vista.rootPanel)

    ventana.setIconImage(new ImageIcon("iconos/imgEliminarTipoMeta.png").getImage)

    val fuente = new Font("SansSerif", Font.PLAIN, 14)
    vista.cmbTipoMeta.setFont(fuente)
    vista.aceptarButton.setFont(fuente)
    vista.cancelarButton.setFont(fuente)

    vista.aceptarButton.setIcon(escalar("iconos/imgAceptar.png", 20, 20))
    vista.cancelarButton.setIcon(escalar("iconos/imgCancelar.png", 20, 20))

    ventana.setSize(400, 200)
    ventana.setLocationRelativeTo(null)
    ventana
  }

  def escalar(ruta: String, ancho: Int, alto: Int): ImageIcon = {
    val original = new ImageIcon(ruta)
    val img = original.getImage.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH)
    new ImageIcon(img)
  }
}