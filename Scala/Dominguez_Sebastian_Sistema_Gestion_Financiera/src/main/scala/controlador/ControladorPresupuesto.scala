package controlador

import modelo.{GestorPresupuestos, Presupuesto}
import vista.{ConfigurarVistaPresupuesto, VistaPresupuesto}

import java.awt.event.{ActionEvent, ActionListener}
import java.time.LocalDate
import javax.swing.{JDialog, JOptionPane, JTable, SwingUtilities, table}
import javax.swing.table.DefaultTableModel
import javax.swing.event.DocumentEvent
import javax.swing.event.DocumentListener

class ControladorPresupuesto(vista: VistaPresupuesto, usuario: String) {


  private val gestor = new GestorPresupuestos()
  private var presupuestoEnEdicion: Option[Presupuesto] = None
  private var dialogo: Option[JDialog] = None

  def mostrarPresupuesto(): Unit = {
    val dlg = ConfigurarVistaPresupuesto.mostrar(vista)
    dialogo = Some(dlg)
    conectarEventos()
    cargarTablaPresupuestos()
    dlg.setVisible(true)
  }

  private def cargarTablaPresupuestos(): Unit = {
    val modelo = new DefaultTableModel()
    modelo.setColumnIdentifiers(Array("ID", "Nombre", "Ingresos", "Gastos Totales", "Diferencia", "Año").asInstanceOf[Array[Object]])

    val presupuestos = gestor.listarPorUsuario(usuario)
    presupuestos.foreach { p =>
      val totalGastos = p.gastosFijos + p.gastosVariables + p.gastosDiscrecionales
      val diferencia = p.ingresosNetos - totalGastos
      modelo.addRow(Array[Object](
        p.id.toString,
        p.nombre,
        f"$$${p.ingresosNetos}%.2f",
        f"$$${totalGastos}%.2f",
        f"$$${diferencia}%.2f",
        p.anio.toString
      ))
    }

    vista.table1.setModel(modelo)
  }


  private def conectarEventos(): Unit = {
    vista.aceptarButton.addActionListener(_ => registrarOActualizar())
    vista.editarButton.addActionListener(_ => prepararEdicion())
    vista.eliminarButton.addActionListener(_ => eliminarPresupuesto())

    val cerrarVentana = () => {
      limpiarFormulario()
      SwingUtilities.getWindowAncestor(vista.rootPanel).dispose()
    }

    vista.cancelarButton.addActionListener(_ => cerrarVentana())
    vista.cancelarButton1.addActionListener(_ => cerrarVentana())

    // Escuchadores para campos numéricos
    val campos = List(
      vista.txtIngresosNetos,
      vista.txtGastosFijosObligatorios,
      vista.txtGastosVariablesNecesarios,
      vista.txtGastosDiscrecionales
    )

    val listener = new DocumentListener {
      def insertUpdate(e: DocumentEvent): Unit = actualizarDiferencia()
      def removeUpdate(e: DocumentEvent): Unit = actualizarDiferencia()
      def changedUpdate(e: DocumentEvent): Unit = actualizarDiferencia()
    }

    campos.foreach(_.getDocument.addDocumentListener(listener))
  }


  private def registrarOActualizar(): Unit = {
    try {
      val nombre = vista.txtNombrePresupuesto.getText.trim
      val ingresos = vista.txtIngresosNetos.getText.trim.toDouble
      val gastosFijos = vista.txtGastosFijosObligatorios.getText.trim.toDouble
      val gastosVariables = vista.txtGastosVariablesNecesarios.getText.trim.toDouble
      val gastosDiscrecionales = vista.txtGastosDiscrecionales.getText.trim.toDouble

      if (nombre.isEmpty || ingresos <= 0)
        throw new IllegalArgumentException("Nombre vacío o ingresos inválidos.")

      val anioActual = LocalDate.now().getYear

      val presupuesto = Presupuesto(
        id = 0,
        nombre = nombre,
        ingresosNetos = ingresos,
        gastosFijos = gastosFijos,
        gastosVariables = gastosVariables,
        gastosDiscrecionales = gastosDiscrecionales,
        anio = anioActual,
        usuarioId = usuario
      )

      if (presupuestoEnEdicion.isDefined) {
        val editado = presupuesto.copy(id = presupuestoEnEdicion.get.id)
        gestor.actualizarPresupuesto(editado)
        JOptionPane.showMessageDialog(null, "Presupuesto actualizado correctamente.")
      } else {
        if (gestor.existePresupuestoAnual(usuario, anioActual)) {
          JOptionPane.showMessageDialog(null, s"Ya existe un presupuesto para el año $anioActual.", "Error", JOptionPane.WARNING_MESSAGE)
          return
        }
        gestor.agregarPresupuesto(presupuesto)
        JOptionPane.showMessageDialog(null, "Presupuesto registrado correctamente.")
      }

      presupuestoEnEdicion = None
      limpiarFormulario()
      cargarTablaPresupuestos()

    } catch {
      case _: NumberFormatException =>
        JOptionPane.showMessageDialog(null, "Ingrese valores numéricos válidos.")
      case e: Exception =>
        JOptionPane.showMessageDialog(null, s"Error: ${e.getMessage}")
    }
  }

  private def prepararEdicion(): Unit = {
    val fila = vista.table1.getSelectedRow
    if (fila == -1) {
      JOptionPane.showMessageDialog(null, "Seleccione un presupuesto de la tabla.")
      return
    }

    val id = vista.table1.getValueAt(fila, 0).toString.toInt
    gestor.obtenerPorId(id) match {
      case Some(p) =>
        presupuestoEnEdicion = Some(p)
        vista.tabbedPane1.setSelectedIndex(0)
        vista.txtNombrePresupuesto.setText(p.nombre)
        vista.txtIngresosNetos.setText(p.ingresosNetos.toString)
        vista.txtGastosFijosObligatorios.setText(p.gastosFijos.toString)
        vista.txtGastosVariablesNecesarios.setText(p.gastosVariables.toString)
        vista.txtGastosDiscrecionales.setText(p.gastosDiscrecionales.toString)
        val diferencia = p.ingresosNetos - (p.gastosFijos + p.gastosVariables + p.gastosDiscrecionales)
        vista.lblDiferencia.setText(f" $$${diferencia}%.2f")
      case None =>
        JOptionPane.showMessageDialog(null, "Presupuesto no encontrado.")
    }
  }

  private def eliminarPresupuesto(): Unit = {
    val fila = vista.table1.getSelectedRow
    if (fila == -1) {
      JOptionPane.showMessageDialog(null, "Seleccione un presupuesto para eliminar.")
      return
    }

    val id = vista.table1.getValueAt(fila, 0).toString.toInt
    val confirmado = JOptionPane.showConfirmDialog(null, s"¿Desea eliminar el presupuesto $id?", "Confirmación", JOptionPane.YES_NO_OPTION)
    if (confirmado == JOptionPane.YES_OPTION) {
      if (gestor.eliminarPorId(id)) {
        JOptionPane.showMessageDialog(null, "Presupuesto eliminado correctamente.")
        cargarTablaPresupuestos()
      }
    }
  }

  private def limpiarFormulario(): Unit = {
    vista.txtNombrePresupuesto.setText("")
    vista.txtIngresosNetos.setText("")
    vista.txtGastosFijosObligatorios.setText("")
    vista.txtGastosVariablesNecesarios.setText("")
    vista.txtGastosDiscrecionales.setText("")
    vista.lblDiferencia.setText("")
    presupuestoEnEdicion = None
  }

  private def actualizarDiferencia(): Unit = {
    try {
      val ingresos = vista.txtIngresosNetos.getText.trim.toDoubleOption.getOrElse(0.0)
      val gastosFijos = vista.txtGastosFijosObligatorios.getText.trim.toDoubleOption.getOrElse(0.0)
      val gastosVariables = vista.txtGastosVariablesNecesarios.getText.trim.toDoubleOption.getOrElse(0.0)
      val gastosDiscrecionales = vista.txtGastosDiscrecionales.getText.trim.toDoubleOption.getOrElse(0.0)

      val diferencia = ingresos - (gastosFijos + gastosVariables + gastosDiscrecionales)
      vista.lblDiferencia.setText(f" $$${diferencia}%.2f")
    } catch {
      case _: Exception => vista.lblDiferencia.setText("Error")
    }
  }

}