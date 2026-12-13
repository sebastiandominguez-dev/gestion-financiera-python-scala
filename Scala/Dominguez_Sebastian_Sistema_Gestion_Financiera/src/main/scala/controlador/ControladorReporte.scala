package controlador

import modelo.{GestorMetas, GestorPresupuestos, GestorTransacciones, Transaccion, Usuario}
import org.jfree.chart.{ChartFactory, ChartPanel}
import vista.{ConfigurarVistaReporte, VistaReporte}

import java.time.LocalDate
import javax.swing._
import java.util.{Map => JMap}
import scala.jdk.CollectionConverters._
import org.jfree.chart.plot.PlotOrientation
import org.jfree.data.category.DefaultCategoryDataset

import java.awt.BorderLayout

class ControladorReporte(usuario: Usuario, vista: VistaReporte = new VistaReporte()) {

  private val transacciones = new GestorTransacciones().listarPorUsuario(usuario.usuario)
  private val presupuestoOpt = new GestorPresupuestos().listarPorUsuario(usuario.usuario).find(_.anio == LocalDate.now.getYear)
  private val metas = new GestorMetas().listarMetasUsuario(usuario.usuario)

  def mostrar(): Unit = {

    if (transacciones.isEmpty) {
      JOptionPane.showMessageDialog(null,
        "No hay transacciones registradas. Por favor ingresa datos antes de generar reportes.",
        "Datos insuficientes",
        JOptionPane.WARNING_MESSAGE)
      return
    }

    prepararVista()
    ConfigurarVistaReporte.mostrar(vista)
  }

  private[controlador] def prepararVista(): Unit = {
    cargarAniosYMeses()
    cargarCategorias()
    actualizarEstadoFinanciero()
    actualizarReporteComparativo()
    generarReporteFlujoCajaMensual()
    conectarEventos()
  }

  private def conectarEventos(): Unit = {
    vista.cmbAnioEstadoFinanciero.addActionListener(_ => actualizarEstadoFinanciero())
    vista.cmbMesEstadoFinanciero.addActionListener(_ => actualizarEstadoFinanciero())
    vista.cmbAnioPreVsEj.addActionListener(_ => actualizarReporteComparativo())
    vista.cmbAnioFlujoCajaMensual.addActionListener(_ => generarReporteFlujoCajaMensual())
  }

  private def cargarAniosYMeses(): Unit = {
    val anios = transacciones.map(_.anio).distinct.sorted
    val meses = (1 to 12).toList

    vista.cmbAnioEstadoFinanciero.removeAllItems()
    anios.foreach(anio => vista.cmbAnioEstadoFinanciero.addItem(anio.toString))

    vista.cmbMesEstadoFinanciero.removeAllItems()
    meses.foreach(mes => vista.cmbMesEstadoFinanciero.addItem(mes.toString))

    vista.cmbAnioPreVsEj.removeAllItems()
    anios.foreach(anio => vista.cmbAnioPreVsEj.addItem(anio.toString))


    vista.cmbAnioFlujoCajaMensual.removeAllItems()
    anios.foreach(anio => vista.cmbAnioFlujoCajaMensual.addItem(anio.toString))

    // Selecciona mes y año actuales
    vista.cmbAnioEstadoFinanciero.setSelectedItem(LocalDate.now.getYear.toString)
    vista.cmbMesEstadoFinanciero.setSelectedItem(LocalDate.now.getMonthValue.toString)

    vista.cmbAnioPreVsEj.setSelectedItem(LocalDate.now.getYear.toString)

    vista.cmbAnioFlujoCajaMensual.setSelectedItem(LocalDate.now.getYear.toString)
  }

  private def actualizarEstadoFinanciero(): Unit = {
    val anioItem = vista.cmbAnioEstadoFinanciero.getSelectedItem
    val mesItem = vista.cmbMesEstadoFinanciero.getSelectedItem
    if (anioItem == null || mesItem == null) return

    val anio = anioItem.toString.toInt
    val mes = mesItem.toString.toInt


    val transFiltradas = transacciones.filter(t => t.anio == anio && t.mes == mes)

    val ingresos = transFiltradas.filter(_.tipo == "Ingreso")
    val egresos = transFiltradas.filter(_.tipo == "Gasto")

    val totalIngresos = ingresos.map(_.monto).sum
    val totalEgresos = egresos.map(_.monto).sum
    val balance = totalIngresos - totalEgresos

    vista.lblBalanceIngresosGastos.setText(f" $$${balance}%.2f")

    val rubroIngreso = ingresos.groupBy(_.categoria).mapValues(_.map(_.monto).sum)
      .maxByOption(_._2).map(_._1).getOrElse("N/A")
    val rubroEgreso = egresos.groupBy(_.categoria).mapValues(_.map(_.monto).sum)
      .maxByOption(_._2).map(_._1).getOrElse("N/A")

    vista.lblRubroIngresoAlto.setText(s" $rubroIngreso")
    vista.lblRubroEgresoAlto.setText(s" $rubroEgreso")

    // Gráfico de pastel
    val datosPastel = (ingresos ++ egresos).groupBy(t => s"${t.tipo} - ${t.categoria}")
      .view.mapValues(_.map(_.monto).sum).toMap

    val datosPastelJava: java.util.Map[String, java.lang.Double] =
      datosPastel.view.mapValues(v => java.lang.Double.valueOf(v)).toMap.asJava

    vista.mostrarGraficoTorta(vista.panelGraficoPastel, datosPastelJava, "Distribución por Rubros")


    graficarLineasEstadoFinanciero(anio)
  }

  private def graficarLineasEstadoFinanciero(anio: Int): Unit = {
    val dataset = new DefaultCategoryDataset()

    for (mes <- 1 to 12) {
      val ingresosMes = transacciones.filter(t => t.anio == anio && t.mes == mes && t.tipo == "Ingreso").map(_.monto).sum
      val egresosMes = transacciones.filter(t => t.anio == anio && t.mes == mes && t.tipo == "Gasto").map(_.monto).sum

      dataset.addValue(ingresosMes, "Ingresos", mes.toString)
      dataset.addValue(egresosMes, "Gastos", mes.toString)
    }

    val chart = ChartFactory.createLineChart(
      s"Ingresos vs. Gastos ($anio)",
      "Mes",
      "Monto",
      dataset,
      PlotOrientation.VERTICAL,
      true,
      true,
      false
    )

    vista.panelGraficoLineas.removeAll()
    vista.panelGraficoLineas.setLayout(new BorderLayout())
    vista.panelGraficoLineas.add(new ChartPanel(chart), BorderLayout.CENTER)
    vista.panelGraficoLineas.revalidate()
    vista.panelGraficoLineas.repaint()
  }

  private def cargarCategorias(): Unit = {
    val categorias = transacciones.map(_.categoria).distinct.sorted
  }

  private def actualizarReporteComparativo(): Unit = {
    val anioItem = vista.cmbAnioPreVsEj.getSelectedItem
    if (anioItem == null) return
    val anio = anioItem.toString.toInt

    // Ejecutado: ingresos - gastos reales
    val totalIngresos = transacciones.filter(t => t.anio == anio && t.tipo == "Ingreso").map(_.monto).sum
    val totalGastos = transacciones.filter(t => t.anio == anio && t.tipo == "Gasto").map(_.monto).sum
    val totalEjecutado = totalIngresos - totalGastos

    // Presupuestado
    val presupuestadoTotal = new GestorPresupuestos()
      .listarPorUsuario(usuario.usuario)
      .find(_.anio == anio)
      .map(p => p.ingresosNetos - (p.gastosFijos + p.gastosVariables + p.gastosDiscrecionales))
      .getOrElse(0.0)

    // Proyectado: suma de metas para ese año
    val proyectadoTotal = metas.filter(_.fechaLimite.getYear == anio).map(_.monto).sum

    // Tabla
    val modelo = new javax.swing.table.DefaultTableModel()
    modelo.setColumnIdentifiers(Array("Concepto", "Monto").map(_.asInstanceOf[Object]))
    modelo.addRow(Array("Presupuestado", f"$presupuestadoTotal%.2f").map(_.asInstanceOf[Object]))
    modelo.addRow(Array("Proyectado (Metas)", f"$proyectadoTotal%.2f").map(_.asInstanceOf[Object]))
    modelo.addRow(Array("Ejecutado", f"$totalEjecutado%.2f").map(_.asInstanceOf[Object]))
    vista.tablaComparativoValores.setModel(modelo)

    // Gráfico
    val dataset = new DefaultCategoryDataset()
    dataset.addValue(presupuestadoTotal, "Presupuestado", "Monto Total")
    dataset.addValue(proyectadoTotal, "Proyectado (Metas)", "Monto Total")
    dataset.addValue(totalEjecutado, "Ejecutado", "Monto Total")

    val chart = ChartFactory.createBarChart(
      s"Comparativo Presupuesto - Metas - Ejecutado ($anio)",
      "Concepto",
      "Monto",
      dataset,
      PlotOrientation.VERTICAL,
      true,
      true,
      false
    )

    vista.panelGraficoComparativo.removeAll()
    vista.panelGraficoComparativo.setLayout(new BorderLayout())
    vista.panelGraficoComparativo.add(new ChartPanel(chart), BorderLayout.CENTER)
    vista.panelGraficoComparativo.revalidate()
    vista.panelGraficoComparativo.repaint()
  }


  private def generarReporteFlujoCajaMensual(): Unit = {
    val anioItem = vista.cmbAnioFlujoCajaMensual.getSelectedItem

    if (anioItem == null) return

    val anio = anioItem.toString.toInt

    val datosMensuales = (1 to 12).map { mes =>
      val ingresos = transacciones.filter(t => t.anio == anio && t.mes == mes && t.tipo == "Ingreso").map(_.monto).sum
      val gastos = transacciones.filter(t => t.anio == anio && t.mes == mes && t.tipo == "Gasto").map(_.monto).sum
      val saldo = ingresos - gastos
      (mes, ingresos, gastos, saldo)
    }

    val modelo = new javax.swing.table.DefaultTableModel()
    modelo.setColumnIdentifiers(Array("Mes", "Ingresos", "Gastos", "Saldo Neto").map(_.asInstanceOf[Object]))

    datosMensuales.foreach { case (mes, ingresos, gastos, saldo) =>
      modelo.addRow(Array(
        nombreMes(mes),
        f"$ingresos%.2f",
        f"$gastos%.2f",
        f"$saldo%.2f"
      ).map(_.asInstanceOf[Object]))
    }

    vista.tablaResumenMensual.setModel(modelo)

    val dataset = new DefaultCategoryDataset()
    datosMensuales.foreach { case (mes, ingresos, gastos, saldo) =>
      val mesStr = nombreMes(mes)
      dataset.addValue(ingresos, "Ingresos", mesStr)
      dataset.addValue(gastos, "Gastos", mesStr)
      dataset.addValue(saldo, "Saldo Neto", mesStr)
    }

    val chart = ChartFactory.createLineChart(
      s"Flujo de Caja Mensual ($anio)",
      "Mes",
      "Monto",
      dataset,
      PlotOrientation.VERTICAL,
      true,
      true,
      false
    )

    vista.panelGraficoFlujoMensual.removeAll()
    vista.panelGraficoFlujoMensual.setLayout(new BorderLayout())
    vista.panelGraficoFlujoMensual.add(new ChartPanel(chart), BorderLayout.CENTER)
    vista.panelGraficoFlujoMensual.revalidate()
    vista.panelGraficoFlujoMensual.repaint()

    vista.lblResumenFlujo.setText(s"Resumen del flujo de caja del año $anio")
  }

  private def nombreMes(mes: Int): String = mes match {
    case 1 => "Enero"
    case 2 => "Febrero"
    case 3 => "Marzo"
    case 4 => "Abril"
    case 5 => "Mayo"
    case 6 => "Junio"
    case 7 => "Julio"
    case 8 => "Agosto"
    case 9 => "Septiembre"
    case 10 => "Octubre"
    case 11 => "Noviembre"
    case 12 => "Diciembre"
  }

}
