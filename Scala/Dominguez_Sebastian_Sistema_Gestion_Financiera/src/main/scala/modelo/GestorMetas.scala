package modelo

import java.io._
import java.time.LocalDate
import scala.collection.mutable.ListBuffer

class GestorMetas(rutaArchivo: String = Almacenamiento.ruta("metas.dat")) {

  private var metas: ListBuffer[Meta] = cargarDatos()
  private var contadorId: Int = obtenerUltimoId()

  private def obtenerUltimoId(): Int = {
    if (metas.nonEmpty) metas.map(_.id).max else 0
  }

  def generarId(): Int = {
    contadorId += 1
    contadorId
  }

  def agregarMeta(meta: Meta): Boolean = {
    metas += meta
    guardarDatos()
    true
  }

  def eliminarMeta(idMeta: Int): Boolean = {
    val metaOpt = metas.find(_.id == idMeta)
    metaOpt match {
      case Some(meta) =>
        metas -= meta
        guardarDatos()
        true
      case None => false
    }
  }

  def actualizarMeta(metaActualizada: Meta): Boolean = {
    val index = metas.indexWhere(_.id == metaActualizada.id)
    if (index >= 0) {
      metas.update(index, metaActualizada)
      guardarDatos()
      true
    } else false
  }

  def listarMetasUsuario(usuarioId: String): List[Meta] = {
    metas.filter(_.usuarioId == usuarioId).toList
  }

  def obtenerMetaPorId(idMeta: Int): Option[Meta] = {
    metas.find(_.id == idMeta)
  }

  private def guardarDatos(): Unit = {
    val file = new ObjectOutputStream(new FileOutputStream(rutaArchivo))
    file.writeObject(metas.toList)
    file.close()
  }

  private def cargarDatos(): ListBuffer[Meta] = {
    val archivo = new File(rutaArchivo)
    if (archivo.exists()) {
      val file = new ObjectInputStream(new FileInputStream(archivo))
      val data = file.readObject().asInstanceOf[List[Meta]]
      file.close()
      ListBuffer.from(data)
    } else {
      ListBuffer.empty[Meta]
    }
  }
}
