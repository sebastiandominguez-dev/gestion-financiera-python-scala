package modelo

import java.io._
import scala.collection.mutable.ListBuffer

class GestorPresupuestos(rutaArchivo: String = Almacenamiento.ruta("presupuestos.dat")) {

  private var presupuestos: ListBuffer[Presupuesto] = cargarDatos()
  private var contadorId: Int = obtenerUltimoId()

  private def obtenerUltimoId(): Int = {
    if (presupuestos.nonEmpty) presupuestos.map(_.id).max else 0
  }

  def generarId(): Int = {
    contadorId += 1
    contadorId
  }

  def agregarPresupuesto(p: Presupuesto): Boolean = {
    if (p.esValido && !existePresupuestoAnual(p.usuarioId, p.anio)) {
      val nuevo = p.copy(id = generarId())
      presupuestos += nuevo
      guardarDatos()
      true
    } else false
  }

  def actualizarPresupuesto(p: Presupuesto): Boolean = {
    val index = presupuestos.indexWhere(_.id == p.id)
    if (index != -1) {
      presupuestos.update(index, p)
      guardarDatos()
      true
    } else false
  }

  def eliminarPorId(id: Int): Boolean = {
    val encontrado = presupuestos.find(_.id == id)
    encontrado match {
      case Some(p) =>
        presupuestos -= p
        guardarDatos()
        true
      case None => false
    }
  }

  def obtenerPorId(id: Int): Option[Presupuesto] = {
    presupuestos.find(_.id == id)
  }

  def listarPorUsuario(usuarioId: String): List[Presupuesto] = {
    presupuestos.filter(_.usuarioId == usuarioId).toList
  }

  def existePresupuestoAnual(usuarioId: String, anio: Int): Boolean = {
    presupuestos.exists(p => p.usuarioId == usuarioId && p.anio == anio)
  }

  private def guardarDatos(): Unit = {
    val archivo = new File(rutaArchivo)
    archivo.getParentFile.mkdirs()
    val oos = new ObjectOutputStream(new FileOutputStream(archivo))
    oos.writeObject(presupuestos.toList)
    oos.close()
  }

  private def cargarDatos(): ListBuffer[Presupuesto] = {
    val archivo = new File(rutaArchivo)
    if (archivo.exists()) {
      val ois = new ObjectInputStream(new FileInputStream(archivo))
      val lista = ois.readObject().asInstanceOf[List[Presupuesto]]
      ois.close()
      ListBuffer.from(lista)
    } else ListBuffer.empty[Presupuesto]
  }
}
