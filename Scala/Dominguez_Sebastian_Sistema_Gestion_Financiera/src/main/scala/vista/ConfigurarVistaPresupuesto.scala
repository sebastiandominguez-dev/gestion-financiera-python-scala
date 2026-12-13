package vista

import java.awt._
import javax.swing._
import javax.imageio.ImageIO
import java.io.File

object ConfigurarVistaPresupuesto {

  def mostrar(vista: VistaPresupuesto): JDialog = {
    val ventana = new JDialog()
    ventana.setTitle("Gestión de Presupuesto")
    ventana.setModal(true)
    ventana.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE)
    ventana.setContentPane(vista.rootPanel)

    val iconoVentana = new ImageIcon("iconos/imgPresupuesto.png")
    ventana.setIconImage(iconoVentana.getImage)

    vista.lblImagenPresupuesto.setIcon(escalar("iconos/imgPresupuesto.png", 150, 150))
    vista.lblImagenPresupuesto.setText("")

    vista.lblImagenMostrarPresupuesto.setIcon(escalar("iconos/imgMostrarPresupuesto.png", 150, 150))
    vista.lblImagenMostrarPresupuesto.setText("")

    vista.aceptarButton.setIcon(escalar("iconos/imgAceptar.png", 24, 24))
    vista.cancelarButton.setIcon(escalar("iconos/imgCancelar.png", 24, 24))
    vista.editarButton.setIcon(escalar("iconos/imgEditar.png", 24, 24))
    vista.eliminarButton.setIcon(escalar("iconos/imgEliminar.png", 24, 24))
    vista.cancelarButton1.setIcon(escalar("iconos/imgCancelar.png", 24, 24))

    vista.lblDiferencia.setFont(new Font("SansSerif", Font.BOLD, 14))


    ventana.setSize(900, 500)
    ventana.setLocationRelativeTo(null)
    ventana
  }

  def escalar(ruta: String, ancho: Int, alto: Int): ImageIcon = {
    val original = new ImageIcon(ruta)
    val imagen = original.getImage.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH)
    new ImageIcon(imagen)
  }
}
