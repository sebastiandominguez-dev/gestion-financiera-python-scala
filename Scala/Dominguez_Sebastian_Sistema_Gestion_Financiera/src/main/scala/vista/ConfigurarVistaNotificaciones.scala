package vista

import java.awt._
import javax.swing._
import javax.swing.WindowConstants

object ConfigurarVistaNotificaciones {

  def mostrar(vista: VistaNotificaciones): JDialog = {
    val ventana = new JDialog()
    ventana.setTitle("Notificaciones")
    ventana.setModal(true)
    ventana.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE)
    ventana.setContentPane(vista.rootPanel)

    vista.txtaNotificaciones.setEditable(false)
    vista.txtaNotificaciones.setFont(new Font("SansSerif", Font.PLAIN, 14))
    vista.txtaNotificaciones.setLineWrap(true)
    vista.txtaNotificaciones.setWrapStyleWord(true)

    ventana.setSize(500, 300)
    ventana.setLocationRelativeTo(null)
    ventana.setIconImage(new ImageIcon("iconos/imgNotificaciones.png").getImage) // Opcional
    ventana
  }
}
