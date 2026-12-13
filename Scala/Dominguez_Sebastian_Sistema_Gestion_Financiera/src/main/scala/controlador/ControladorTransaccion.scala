package controlador

import modelo._
import vista._
import javax.swing._
import javax.swing.table.DefaultTableModel
import java.time.LocalDate

class ControladorTransaccion(vista: VistaTransaccion, usuarioId: String) {

  private val gestor = new GestorTransacciones()
  private var dialogo: Option[JDialog] = None
  private var transaccionEnEdicion: Option[Transaccion] = None

  def mostrarTransaccionesVista(): Unit = {
    val dlg = ConfigurarVistaTransaccion.mostrar(vista)
    dialogo = Some(dlg)

    conectarEventos()

    vista.spnAnio.setModel(new SpinnerNumberModel(LocalDate.now().getYear, 2000, 2100, 1))
    vista.spnMes.setModel(new SpinnerNumberModel(LocalDate.now().getMonthValue, 1, 12, 1))
    vista.spnDia.setModel(new SpinnerNumberModel(LocalDate.now().getDayOfMonth, 1, 31, 1))

    vista.spnAnio.setValue(LocalDate.now().getYear)
    vista.spnMes.setValue(LocalDate.now().getMonthValue)
    vista.spnDia.setValue(LocalDate.now().getDayOfMonth)
    cargarCategorias()
    mostrarTransacciones()

    dlg.setVisible(true)
  }

  private def conectarEventos(): Unit = {
    vista.aceptarButton.addActionListener(_ => registrarOActualizar())
    vista.editarButton.addActionListener(_ => prepararEdicion())
    vista.eliminarButton.addActionListener(_ => eliminarTransaccion())

    vista.agregarCategoriaButton.addActionListener(_ => abrirVentanaAgregarCategoria())
    vista.eliminarCategoriaButton.addActionListener(_ => abrirVentanaEliminarCategoria())

    val cerrarVentana = () => {
      limpiar()
      SwingUtilities.getWindowAncestor(vista.panel1).dispose()
    }

    vista.cancelarButton.addActionListener(_ => cerrarVentana())
    vista.cancelarButton1.addActionListener(_ => cerrarVentana())
  }

  private def registrarOActualizar(): Unit = {
    val tipo = vista.cmbTipoTransaccion.getSelectedItem.toString
    val categoria = vista.cmbCategoria.getSelectedItem.toString
    val montoTexto = vista.txtMonto.getText.trim
    val monto = montoTexto.toDoubleOption.getOrElse({
      JOptionPane.showMessageDialog(null, "Ingrese un monto válido.")
      return
    })
    val descripcion = vista.txtDescripcion.getText
    val dia = vista.spnDia.getValue.toString.toInt
    val mes = vista.spnMes.getValue.toString.toInt
    val anio = vista.spnAnio.getValue.toString.toInt

    val transaccion = Transaccion(
      transaccionEnEdicion.map(_.id).getOrElse(0),
      tipo, categoria, monto, descripcion, dia, mes, anio, usuarioId
    )

    val exito = transaccionEnEdicion match {
      case Some(_) => gestor.editar(transaccion)
      case None    => gestor.agregar(transaccion)
    }

    if (exito) {
      val mensaje = transaccionEnEdicion match {
        case Some(_) => "Transacción editada correctamente."
        case None    => "Transacción registrada correctamente."
      }
      JOptionPane.showMessageDialog(null, mensaje)
      transaccionEnEdicion = None
      limpiar()
      mostrarTransacciones()
    }

  }

  private def prepararEdicion(): Unit = {
    val fila = vista.tabMostrarTransacciones.getSelectedRow
    if (fila == -1) {
      JOptionPane.showMessageDialog(null, "Seleccione una transacción para editar.")
      return
    }

    val id = vista.tabMostrarTransacciones.getValueAt(fila, 0).toString.toInt
    gestor.listarPorUsuario(usuarioId).find(_.id == id) match {
      case Some(t) =>
        transaccionEnEdicion = Some(t)
        vista.tabbedPane1.setSelectedIndex(0)
        vista.cmbTipoTransaccion.setSelectedItem(t.tipo)
        vista.cmbCategoria.setSelectedItem(t.categoria)
        vista.txtMonto.setText(t.monto.toString)
        vista.txtDescripcion.setText(t.descripcion)
        vista.spnDia.setValue(t.dia)
        vista.spnMes.setValue(t.mes)
        vista.spnAnio.setValue(t.anio)
      case None =>
        JOptionPane.showMessageDialog(null, "Transacción no encontrada.")
    }
  }

  private def eliminarTransaccion(): Unit = {
    val fila = vista.tabMostrarTransacciones.getSelectedRow
    if (fila == -1) {
      JOptionPane.showMessageDialog(null, "Seleccione una transacción para eliminar.")
      return
    }

    val confirmacion = JOptionPane.showConfirmDialog(
      null,
      "¿Está seguro que desea eliminar esta transacción?",
      "Confirmar eliminación",
      JOptionPane.YES_NO_OPTION
    )

    if (confirmacion != JOptionPane.YES_OPTION) return

    val id = vista.tabMostrarTransacciones.getValueAt(fila, 0).toString.toInt
    gestor.eliminar(id)
    JOptionPane.showMessageDialog(null, "Transacción eliminada correctamente.")
    mostrarTransacciones()
  }

  private def limpiar(): Unit = {
    vista.txtMonto.setText("")
    vista.txtDescripcion.setText("")
    vista.cmbTipoTransaccion.setSelectedIndex(0)
    vista.cmbCategoria.setSelectedIndex(0)
    transaccionEnEdicion = None
  }

  def mostrarTransacciones(): Unit = {
    val modelo = new DefaultTableModel()
    modelo.setColumnIdentifiers(Array[AnyRef]("ID", "Tipo", "Categoría", "Monto", "Descripción", "Fecha"))
    for (t <- gestor.listarPorUsuario(usuarioId)) {
      modelo.addRow(Array[AnyRef](
        t.id.toString,
        t.tipo,
        t.categoria,
        f"$$${t.monto}%.2f",
        t.descripcion,
        s"${t.dia}/${t.mes}/${t.anio}"
      ))
    }
    vista.tabMostrarTransacciones.setModel(modelo)
  }

  private def cargarCategorias(): Unit = {
    val modelo = new DefaultComboBoxModel[String]()
    modelo.addElement("Ninguna")
    gestor.obtenerCategorias(usuarioId).foreach(modelo.addElement)
    vista.cmbCategoria.setModel(modelo)
  }

  private def abrirVentanaAgregarCategoria(): Unit = {
    val vc = new VistaCategoria()
    val dlg = ConfigurarVistaCategoria.mostrar(vc)

    vc.aceptarButton.addActionListener(_ => {
      val nueva = vc.txtCategoria.getText.trim
      if (nueva.nonEmpty) {
        gestor.agregarCategoria(usuarioId, nueva)
        cargarCategorias()
        dlg.dispose()
      }
    })

    vc.cancelarButton.addActionListener(_ => dlg.dispose())
    dlg.setVisible(true)
  }


  private def abrirVentanaEliminarCategoria(): Unit = {
    val vc = new EliminarCategoria()
    val dlg = ConfigurarVistaEliminarCategoria.mostrar(vc)

    vc.cmbCategoria.removeAllItems()
    vc.cmbCategoria.addItem("Ninguna")
    gestor.obtenerCategorias(usuarioId).foreach(vc.cmbCategoria.addItem)

    vc.aceptarButton.addActionListener(_ => {
      val seleccionada = vc.cmbCategoria.getSelectedItem.asInstanceOf[String]
      gestor.eliminarCategoria(usuarioId, seleccionada)
      cargarCategorias()
      dlg.dispose()
    })

    vc.cancelarButton.addActionListener(_ => dlg.dispose())
    dlg.setVisible(true)
  }

}