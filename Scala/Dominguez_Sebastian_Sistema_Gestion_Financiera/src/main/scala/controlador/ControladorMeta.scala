package controlador

import modelo.{Almacenamiento, GestorMetas, Meta}
import vista._
import java.time.LocalDate
import javax.swing._
import javax.swing.table.DefaultTableModel
import scala.collection.mutable.ListBuffer

class ControladorMeta(vista: VistaMeta, usuario: String) {

  private val gestor = new GestorMetas()
  private val archivoTipos = Almacenamiento.ruta(s"tipos_meta_${usuario}.dat")
  private var tiposMeta: ListBuffer[String] = cargarTiposMeta()
  private var metaEnEdicion: Option[Meta] = None

  private var dialogo: Option[JDialog] = None

  def mostrar(): Unit = {
    configurar()

    vista.spnAnio.setModel(new SpinnerNumberModel(LocalDate.now().getYear, 2000, 2100, 1))
    vista.spnMes.setModel(new SpinnerNumberModel(LocalDate.now().getMonthValue, 1, 12, 1))
    vista.spnDia.setModel(new SpinnerNumberModel(LocalDate.now().getDayOfMonth, 1, 31, 1))

    vista.spnAnio.setValue(LocalDate.now().getYear)
    vista.spnMes.setValue(LocalDate.now().getMonthValue)
    vista.spnDia.setValue(LocalDate.now().getDayOfMonth)
    cargarMetas()

    val dlg = ConfigurarVistaMeta.mostrar(vista)
    dialogo = Some(dlg)
    dlg.setVisible(true)
  }

  private def configurar(): Unit = {
    vista.aceptarButton.addActionListener(_ => registrarOModificarMeta())
    vista.agregarTipoMetaButton.addActionListener(_ => abrirVentanaTipoMeta())
    vista.eliminarTipoMetaButton.addActionListener(_ => abrirVentanaEliminarTipoMeta())
    vista.eliminarButton.addActionListener(_ => eliminarMeta())
    vista.editarButton.addActionListener(_ => prepararEdicion())


    val cerrarVentana = () => {
      limpiarFormulario()
      SwingUtilities.getWindowAncestor(vista.panel1).dispose()
    }

    vista.cancelarButton.addActionListener(_ => cerrarVentana())
    vista.cancelarButton1.addActionListener(_ => cerrarVentana())

    actualizarComboTipos()
  }

  private def registrarOModificarMeta(): Unit = {
    val nombre = vista.txtNombreMeta.getText.trim
    val montoTexto = vista.txtMontoObjetivo.getText.trim

    if (nombre.isEmpty || montoTexto.isEmpty) {
      JOptionPane.showMessageDialog(dialogo.getOrElse(null), "Por favor, complete todos los campos.")
      return
    }

    val monto =
      try montoTexto.toDouble
      catch {
        case _: NumberFormatException =>
          JOptionPane.showMessageDialog(dialogo.getOrElse(null), "Monto inválido.")
          return
      }

    val anio = vista.spnAnio.getValue.toString.toInt
    val mes = vista.spnMes.getValue.toString.toInt
    val dia = vista.spnDia.getValue.toString.toInt
    val fecha = LocalDate.of(anio, mes, dia)

    val tipo = vista.cmbTipoMeta.getSelectedItem.toString
    val prioridad = vista.cmbPrioridad.getSelectedItem.toString

    if (metaEnEdicion.isDefined) {
      val meta = metaEnEdicion.get
      val metaActualizada = meta.copy(nombre = nombre, monto = monto, fechaLimite = fecha, tipo = tipo, prioridad = prioridad)
      gestor.actualizarMeta(metaActualizada)
      JOptionPane.showMessageDialog(dialogo.getOrElse(null), "Meta actualizada exitosamente.")
    } else {
      val nueva = Meta(gestor.generarId(), nombre, monto, fecha, tipo, prioridad, usuario)
      gestor.agregarMeta(nueva)
      JOptionPane.showMessageDialog(dialogo.getOrElse(null), "Meta registrada exitosamente.")
    }

    metaEnEdicion = None
    limpiarFormulario()
    cargarMetas()
  }

  private def eliminarMeta(): Unit = {
    val fila = vista.tabMostrarMetas.getSelectedRow
    if (fila == -1) {
      JOptionPane.showMessageDialog(dialogo.getOrElse(null), "Seleccione una meta para eliminar.")
      return
    }

    val id = vista.tabMostrarMetas.getValueAt(fila, 0).toString.toInt
    val confirm = JOptionPane.showConfirmDialog(dialogo.getOrElse(null), s"¿Eliminar meta con ID $id?", "Confirmar", JOptionPane.YES_NO_OPTION)

    if (confirm == JOptionPane.YES_OPTION) {
      gestor.eliminarMeta(id)
      cargarMetas()
    }
  }

  private def prepararEdicion(): Unit = {
    val fila = vista.tabMostrarMetas.getSelectedRow
    if (fila == -1) {
      JOptionPane.showMessageDialog(dialogo.getOrElse(null), "Seleccione una meta para editar.")
      return
    }

    val id = vista.tabMostrarMetas.getValueAt(fila, 0).toString.toInt
    gestor.obtenerMetaPorId(id) match {
      case Some(meta) =>
        metaEnEdicion = Some(meta)
        vista.tabbedPane1.setSelectedIndex(0)
        vista.txtNombreMeta.setText(meta.nombre)
        vista.txtMontoObjetivo.setText(meta.monto.toString)
        vista.spnAnio.setValue(meta.fechaLimite.getYear)
        vista.spnMes.setValue(meta.fechaLimite.getMonthValue)
        vista.spnDia.setValue(meta.fechaLimite.getDayOfMonth)
        vista.cmbTipoMeta.setSelectedItem(meta.tipo)
        vista.cmbPrioridad.setSelectedItem(meta.prioridad)
      case None =>
        JOptionPane.showMessageDialog(dialogo.getOrElse(null), "Meta no encontrada.")
    }
  }

  private def abrirVentanaTipoMeta(): Unit = {
    val vistaTipo = new VistaTipoMeta()
    val dlg = ConfigurarVistaTipoMeta.mostrar(vistaTipo, dialogo.getOrElse(null))

    vistaTipo.aceptarButton.addActionListener(_ => {
      val nuevoTipo = vistaTipo.txtTipoMeta.getText.trim
      if (nuevoTipo.nonEmpty && !tiposMeta.contains(nuevoTipo)) {
        tiposMeta += nuevoTipo
        guardarTiposMeta()
        actualizarComboTipos()
        JOptionPane.showMessageDialog(dlg, "Tipo de meta agregado.")
        dlg.dispose()
      } else {
        JOptionPane.showMessageDialog(dlg, "Tipo inválido o repetido.")
      }
    })

    vistaTipo.cancelarButton.addActionListener(_ => dlg.dispose())

    dlg.setVisible(true)
  }


  private def abrirVentanaEliminarTipoMeta(): Unit = {
    val vistaEliminar = new VistaTipoMetaEliminar()
    val dlg = ConfigurarVistaTipoMetaEliminar.mostrar(vistaEliminar, dialogo.getOrElse(null))

    vistaEliminar.cmbTipoMeta.removeAllItems()
    tiposMeta.foreach(vistaEliminar.cmbTipoMeta.addItem)

    vistaEliminar.aceptarButton.addActionListener(_ => {
      val seleccionado = vistaEliminar.cmbTipoMeta.getSelectedItem.toString
      val confirm = JOptionPane.showConfirmDialog(dlg, s"¿Eliminar tipo '$seleccionado'?", "Confirmar", JOptionPane.YES_NO_OPTION)

      if (confirm == JOptionPane.YES_OPTION) {
        tiposMeta -= seleccionado
        guardarTiposMeta()
        actualizarComboTipos()
        JOptionPane.showMessageDialog(dlg, "Tipo de meta eliminado.")
        dlg.dispose()
      }
    })

    vistaEliminar.cancelarButton.addActionListener(_ => dlg.dispose())

    dlg.setVisible(true)
  }

  private def cargarMetas(): Unit = {
    val columnas = Array[AnyRef]("ID", "Nombre", "Monto", "Fecha Límite", "Tipo", "Prioridad")
    val modelo = new DefaultTableModel(columnas, 0)

    gestor.listarMetasUsuario(usuario).foreach { m =>
      modelo.addRow(Array[AnyRef](
        m.id.toString,
        m.nombre,
        f"$$${m.monto}%.2f",
        m.fechaLimite.toString,
        m.tipo,
        m.prioridad
      ))
    }

    vista.tabMostrarMetas.setModel(modelo)
  }


  private def actualizarComboTipos(): Unit = {
    vista.cmbTipoMeta.removeAllItems()
    if (!tiposMeta.contains("Ninguna")) tiposMeta.prepend("Ninguna")
    tiposMeta.foreach(vista.cmbTipoMeta.addItem)
  }

  private def limpiarFormulario(): Unit = {
    vista.txtNombreMeta.setText("")
    vista.txtMontoObjetivo.setText("")
    vista.spnAnio.setValue(LocalDate.now().getYear)
    vista.spnMes.setValue(LocalDate.now().getMonthValue)
    vista.spnDia.setValue(LocalDate.now().getDayOfMonth)
    vista.cmbTipoMeta.setSelectedIndex(0)
    vista.cmbPrioridad.setSelectedIndex(0)
    metaEnEdicion = None
  }

  private def cargarTiposMeta(): ListBuffer[String] = {
    val archivo = new java.io.File(archivoTipos)
    if (archivo.exists()) {
      val ois = new java.io.ObjectInputStream(new java.io.FileInputStream(archivo))
      val tipos = ois.readObject().asInstanceOf[ListBuffer[String]]
      ois.close()
      if (tipos.isEmpty) ListBuffer("Ninguna") else tipos
    } else {
      ListBuffer("Ninguna")
    }
  }

  private def guardarTiposMeta(): Unit = {
    val archivo = new java.io.File(archivoTipos)
    archivo.getParentFile.mkdirs()
    val oos = new java.io.ObjectOutputStream(new java.io.FileOutputStream(archivo))
    oos.writeObject(tiposMeta)
    oos.close()
  }
}
