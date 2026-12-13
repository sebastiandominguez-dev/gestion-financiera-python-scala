package vista

import java.awt._
import javax.swing._
import javax.imageio.ImageIO
import java.io.File
import java.awt.image.BufferedImage
import javax.swing.WindowConstants

object ConfigurarVistaPrincipal {

  def mostrar(vista: VistaPrincipal): Unit = {
    val ventana = new JFrame("Sistema de Gestión Financiera")
    ventana.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE)
    ventana.setExtendedState(Frame.MAXIMIZED_BOTH)
    ventana.setContentPane(vista.rootPanel)

    val archivoFondo = new File("imagenes/imgFondo.png")
    if (archivoFondo.isFile) {
      val imagenFondo: BufferedImage = ImageIO.read(archivoFondo)
      val panelConFondo = new JPanel() {
        override def paintComponent(g: Graphics): Unit = {
          super.paintComponent(g)
          g.drawImage(imagenFondo, 0, 0, getWidth, getHeight, this)
        }
      }

      panelConFondo.setOpaque(false)
      panelConFondo.setLayout(null)
      panelConFondo.setBounds(0, 0, vista.panelImagenFondo.getWidth, vista.panelImagenFondo.getHeight)
      vista.panelImagenFondo.setLayout(new BorderLayout())
      vista.panelImagenFondo.add(panelConFondo, BorderLayout.CENTER)
    }

    val fuenteMenu = new Font("SansSerif", Font.PLAIN, 16)
    UIManager.put("Menu.font", fuenteMenu)
    UIManager.put("MenuItem.font", fuenteMenu)
    UIManager.put("MenuBar.font", fuenteMenu)

    val menuBar = new JMenuBar()

    val menuMenu = new JMenu("Menú")
    val itemMetas = new JMenuItem("Metas")
    val itemPresupuesto = new JMenuItem("Presupuesto")
    val itemTransacciones = new JMenuItem("Transacciones")
    val itemReporte = new JMenuItem("Reporte")
    val itemNotificaciones = new JMenuItem("Notificaciones")
    val itemSalir = new JMenuItem("Salir")

    vista.itemMetas = itemMetas
    vista.itemPresupuesto = itemPresupuesto
    vista.itemTransacciones = itemTransacciones
    vista.itemReporte = itemReporte
    vista.itemNotificaciones = itemNotificaciones
    vista.itemSalir = itemSalir


    menuMenu.add(itemMetas)
    menuMenu.add(itemPresupuesto)
    menuMenu.add(itemTransacciones)
    menuMenu.add(itemReporte)
    menuMenu.add(itemNotificaciones)
    menuMenu.addSeparator()
    menuMenu.add(itemSalir)

    val menuAyuda = new JMenu("Ayuda")
    val itemAcercaDe = new JMenuItem("Acerca De")

    vista.itemAcercaDe = itemAcercaDe

    menuAyuda.add(itemAcercaDe)

    menuBar.add(menuMenu)
    menuBar.add(menuAyuda)

    ventana.setJMenuBar(menuBar)

    vista.metasButton.setIcon(escalar("iconos/imgMetas.png", 24, 24))
    vista.presupuestoButton.setIcon(escalar("iconos/imgPresupuesto.png", 24, 24))
    vista.transaccionesButton.setIcon(escalar("iconos/imgTransaccion.png", 24, 24))
    vista.reporteButton.setIcon(escalar("iconos/imgReportes.png", 24, 24))
    vista.notificacionesbutton.setIcon(escalar("iconos/imgNotificaciones.png", 24, 24))
    vista.AcercaDeButton.setIcon(escalar("iconos/imgAcercaDe.png", 24, 24))

    ventana.pack()
    ventana.setSize(1200, 800)
    ventana.setLocationRelativeTo(null)
    ventana.setIconImage(new ImageIcon("iconos/imgApp.png").getImage)
    ventana.setVisible(true)
    ventana.setExtendedState(Frame.MAXIMIZED_BOTH)
  }

  def escalar(ruta: String, ancho: Int, alto: Int): ImageIcon = {
    val original = new ImageIcon(ruta)
    val img = original.getImage.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH)
    new ImageIcon(img)
  }
}
