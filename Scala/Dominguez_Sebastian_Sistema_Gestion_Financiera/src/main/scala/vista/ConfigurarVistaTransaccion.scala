package vista

import java.awt._
import javax.swing._
import javax.imageio.ImageIO
import java.io.File
import java.awt.image.BufferedImage
import javax.swing.WindowConstants

object ConfigurarVistaTransaccion {

  def mostrar(vista: VistaTransaccion): JDialog = {
    val ventana = new JDialog()
    ventana.setTitle("Gestión de Transacciones")
    ventana.setModal(true)
    ventana.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE)
    ventana.setContentPane(vista.panel1)

    ventana.setIconImage(new ImageIcon("iconos/imgTransaccion.png").getImage)

    vista.lblImagenTransaccion.setIcon(escalar("iconos/imgTransaccion.png", 180, 180))
    vista.lblImagenTransaccion.setText("")

    vista.lblImagenMostrarTransacciones.setIcon(escalar("iconos/imgMostrarTransacciones.png", 180, 180))
    vista.lblImagenMostrarTransacciones.setText("")

    vista.aceptarButton.setIcon(escalar("iconos/imgAceptar.png", 20, 20))
    vista.cancelarButton.setIcon(escalar("iconos/imgCancelar.png", 20, 20))
    vista.agregarCategoriaButton.setIcon(escalar("iconos/imgAgregarCategoria.png", 20, 20))
    vista.eliminarCategoriaButton.setIcon(escalar("iconos/imgEliminarCategoria.png", 20, 20))

    vista.editarButton.setIcon(escalar("iconos/imgEditar.png", 20, 20))
    vista.eliminarButton.setIcon(escalar("iconos/imgEliminar.png", 20, 20))
    vista.cancelarButton1.setIcon(escalar("iconos/imgCancelar.png", 20, 20))

    val fuente = new Font("SansSerif", Font.PLAIN, 14)
    vista.txtMonto.setFont(fuente)
    vista.txtDescripcion.setFont(fuente)
    vista.cmbCategoria.setFont(fuente)
    vista.cmbTipoTransaccion.setFont(fuente)

    ventana.setSize(900, 500)
    ventana.setLocationRelativeTo(null)
    ventana
  }

  def escalar(ruta: String, ancho: Int, alto: Int): ImageIcon = {
    val original = new ImageIcon(ruta)
    val img = original.getImage.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH)
    new ImageIcon(img)
  }
}