
import controlador.ControladorUsuario
import javax.swing.SwingUtilities

object Main {
  def main(args: Array[String]): Unit = {
    SwingUtilities.invokeLater(() => new ControladorUsuario().mostrar())
  }
}
