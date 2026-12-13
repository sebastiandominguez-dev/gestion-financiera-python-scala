package controlador

import vista._
import modelo.Usuario

import javax.swing._

class ControladorPrincipal(usuario: Usuario) {

  private val vista = new VistaPrincipal()
  private val usuarioId = usuario.usuario

  def mostrar(): Unit = {
    ConfigurarVistaPrincipal.mostrar(vista)
    configurarInterfaz()
    conectarAcciones()
  }


  private def configurarInterfaz(): Unit = {
    val nombreCompleto = s"${usuario.nombre} ${usuario.apellido}"
    vista.lblSaldo.setText(s"Bienvenid@, $nombreCompleto")
  }

  private def conectarAcciones(): Unit = {
    vista.metasButton.addActionListener(_ => abrirMetas())
    vista.presupuestoButton.addActionListener(_ => abrirPresupuesto())
    vista.transaccionesButton.addActionListener(_ => abrirTransacciones())
    vista.reporteButton.addActionListener(_ => abrirReporte())
    vista.notificacionesbutton.addActionListener(_ => abrirNotificaciones())
    vista.AcercaDeButton.addActionListener(_ => mostrarAcercaDe())

    vista.itemMetas.addActionListener(_ => abrirMetas())
    vista.itemPresupuesto.addActionListener(_ => abrirPresupuesto())
    vista.itemTransacciones.addActionListener(_ => abrirTransacciones())
    vista.itemReporte.addActionListener(_ => abrirReporte())
    vista.itemNotificaciones.addActionListener(_ => abrirNotificaciones())
    vista.itemAcercaDe.addActionListener(_ => mostrarAcercaDe())
    vista.itemSalir.addActionListener(_ => System.exit(0))
  }


  private def abrirMetas(): Unit = {
    val vistaMeta = new VistaMeta()
    val controlador = new ControladorMeta(vistaMeta,usuarioId)
    controlador.mostrar()
  }

  private def abrirPresupuesto(): Unit = {
    val vistaPresupuesto = new VistaPresupuesto()
    val controlador = new ControladorPresupuesto(vistaPresupuesto, usuarioId)
    controlador.mostrarPresupuesto()
  }

  private def abrirTransacciones(): Unit = {
    val vistaTransaccion = new VistaTransaccion()
    val controlador = new ControladorTransaccion(vistaTransaccion, usuarioId)
    controlador.mostrarTransaccionesVista()
  }

  private def abrirReporte(): Unit = {
    val controlador = new ControladorReporte(usuario)
    controlador.mostrar()
  }

  private def abrirNotificaciones(): Unit = {
    val controlador = new ControladorNotificaciones(usuario)
    controlador.mostrar()
  }

  private def mostrarAcercaDe(): Unit = {
    JOptionPane.showMessageDialog(null,
      "Sistema de Gestión Financiera\nCreado por: Sebastián Domínguez G.")
  }
}