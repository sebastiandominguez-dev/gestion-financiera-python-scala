package controlador

import modelo.{GestorMetas, GestorPresupuestos, GestorTransacciones, Usuario}
import vista.{ConfigurarVistaNotificaciones, VistaNotificaciones}

import java.time.LocalDate
import javax.swing._
import java.awt.Color

class ControladorNotificaciones(usuario: Usuario) {

  private val vista = new VistaNotificaciones()
  private var dialogo: Option[JDialog] = None

  private val gestorMetas = new GestorMetas()
  private val gestorPresupuestos = new GestorPresupuestos()
  private val gestorTransacciones = new GestorTransacciones()

  def mostrar(): Unit = {
    generarNotificaciones()
    if (vista.txtaNotificaciones.getText.trim.isEmpty)
      agregarNotificacion("No hay notificaciones por el momento.", "info")

    val dlg = ConfigurarVistaNotificaciones.mostrar(vista)
    dialogo = Some(dlg)
    dlg.setVisible(true)
  }

  private def agregarNotificacion(mensaje: String, tipo: String = "info"): Unit = {
    val prefijo = tipo match {
      case "advertencia" => "[¡Advertencia!] "
      case "recomendacion" => "[Recomendación] "
      case _ => "[Info] "
    }
    vista.txtaNotificaciones.append(prefijo + mensaje + "\n\n")
  }

  private def generarNotificaciones(): Unit = {
    val transacciones = gestorTransacciones.listarPorUsuario(usuario.usuario)
    val metas = gestorMetas.listarMetasUsuario(usuario.usuario)
    val presupuestos = gestorPresupuestos.listarPorUsuario(usuario.usuario)
    val hoy = LocalDate.now()

    if (metas.isEmpty) {
      agregarNotificacion("Aún no has creado metas financieras.", "recomendacion")
    } else {
      metas.foreach { meta =>
        val diasRestantes = java.time.temporal.ChronoUnit.DAYS.between(hoy, meta.fechaLimite)
        if (diasRestantes <= 7)
          agregarNotificacion(s"Tu meta '${meta.nombre}' vence en $diasRestantes días.", "advertencia")
      }
    }

    if (presupuestos.isEmpty) {
      agregarNotificacion("No tienes presupuestos registrados. Considera definir uno.", "advertencia")
    }

    val ingresos = transacciones.filter(_.tipo == "Ingreso").map(_.monto).sum
    val gastos = transacciones.filter(_.tipo == "Gasto").map(_.monto).sum

    if (ingresos > 0 && gastos > ingresos)
      agregarNotificacion("Tus gastos superan tus ingresos. Revisa tu presupuesto.", "advertencia")

    if (ingresos == 0 && gastos == 0)
      agregarNotificacion("No se han registrado transacciones. Comienza hoy a tomar control de tus finanzas.", "recomendacion")
    else if (ingresos == 0)
      agregarNotificacion("No se han registrado ingresos.", "recomendacion")
    else if (gastos == 0)
      agregarNotificacion("No se han registrado gastos. ¿Todo está al día?", "recomendacion")

    val gastosRecientes = transacciones.filter { t =>
      t.tipo == "Gasto" && java.time.temporal.ChronoUnit.DAYS.between(t.fecha, hoy) <= 30
    }

    if (gastosRecientes.nonEmpty) {
      val montos = gastosRecientes.map(_.monto)
      val promedio = montos.sum / montos.length
      val umbral = promedio * 2
      gastosRecientes.foreach { t =>
        if (t.monto > umbral)
          agregarNotificacion(f"Gasto elevado en '${t.categoria}': $$${t.monto}%.2f", "advertencia")
      }
    }
  }

  def tieneAdvertencias: Boolean = {
    vista.txtaNotificaciones.getText.contains("[¡Advertencia!]")
  }
}