package vista

import java.awt._
import javax.swing._
import javax.imageio.ImageIO
import java.io.File

object ConfigurarVistaReporte {

  def mostrar(vista: VistaReporte): Unit = {
    val ventana = new JDialog()
    ventana.setTitle("Reporte Financiero")
    ventana.setModal(true)
    ventana.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE)
    ventana.setContentPane(vista.panel1)

    val icono = new ImageIcon("iconos/imgReportes.png")
    ventana.setIconImage(icono.getImage)

    val fuenteNegrita = new Font("SansSerif", Font.BOLD, 14)


    ventana.pack()
    ventana.setSize(1000, 600)
    ventana.setLocationRelativeTo(null)
    vista.splitPane.setResizeWeight(0.5)
    vista.splitPane1.setResizeWeight(0.7)
    vista.splitPane2.setResizeWeight(0.7)
    ventana.setVisible(true)

  }
}