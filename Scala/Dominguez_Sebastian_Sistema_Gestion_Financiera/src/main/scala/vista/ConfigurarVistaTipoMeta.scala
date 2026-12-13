package vista

import java.awt._
import javax.swing._
import javax.swing.WindowConstants

object ConfigurarVistaTipoMeta {

  def mostrar(vista: VistaTipoMeta, owner: Window): JDialog = {
    val ventana = new JDialog(owner, "Agregar Tipo de Meta", Dialog.ModalityType.DOCUMENT_MODAL)
    ventana.setTitle("Registrar Tipo de Meta")
    ventana.setModal(true)
    ventana.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE)
    ventana.setContentPane(vista.rootPanel)

    ventana.setIconImage(new ImageIcon("iconos/imgAgregarTipoMeta.png").getImage)

    val fuente = new Font("SansSerif", Font.PLAIN, 14)
    vista.txtTipoMeta.setFont(fuente)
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
