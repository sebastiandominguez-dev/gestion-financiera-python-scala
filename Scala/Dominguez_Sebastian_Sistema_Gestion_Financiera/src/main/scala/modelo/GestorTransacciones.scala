package modelo

import java.io._
import scala.collection.mutable.{ListBuffer, Map}

class GestorTransacciones(ruta: String = Almacenamiento.ruta("transacciones.dat"),
                          rutaCategorias: String = Almacenamiento.ruta("categoriasTransaccion.dat")) {

  private var transacciones: ListBuffer[Transaccion] = cargar()
  private var contadorId: Int = transacciones.map(_.id).sorted.lastOption.getOrElse(0)

  private var categoriasPorUsuario: Map[String, Set[String]] = cargarCategorias()


  def agregar(t: Transaccion): Boolean = {
    val nueva = t.copy(id = generarId())
    transacciones += nueva
    guardar()
    true
  }

  def editar(t: Transaccion): Boolean = {
    transacciones = transacciones.map { x =>
      if (x.id == t.id) t else x
    }
    guardar()
    true
  }

  def eliminar(id: Int): Boolean = {
    val inicial = transacciones.size
    transacciones = transacciones.filterNot(_.id == id)
    guardar()
    inicial != transacciones.size
  }

  def listarPorUsuario(usuarioId: String): List[Transaccion] =
    transacciones.filter(_.usuarioId == usuarioId).toList


  def agregarCategoria(usuarioId: String, nombre: String): Unit = {
    val actuales = categoriasPorUsuario.getOrElse(usuarioId, Set())
    categoriasPorUsuario.update(usuarioId, actuales + nombre)
    guardarCategorias()
  }

  def eliminarCategoria(usuarioId: String, nombre: String): Unit = {
    val actuales = categoriasPorUsuario.getOrElse(usuarioId, Set())
    categoriasPorUsuario.update(usuarioId, actuales - nombre)
    guardarCategorias()
  }

  def obtenerCategorias(usuarioId: String): List[String] =
    categoriasPorUsuario.getOrElse(usuarioId, Set()).toList.sorted


  private def generarId(): Int = {
    contadorId += 1
    contadorId
  }

  private def guardar(): Unit = {
    val oos = new ObjectOutputStream(new FileOutputStream(ruta))
    oos.writeObject(transacciones.toList)
    oos.close()
  }

  private def cargar(): ListBuffer[Transaccion] = {
    val archivo = new File(ruta)
    if (!archivo.exists()) return ListBuffer()
    val ois = new ObjectInputStream(new FileInputStream(archivo))
    val lista = ois.readObject().asInstanceOf[List[Transaccion]]
    ois.close()
    ListBuffer(lista: _*)
  }

  private def guardarCategorias(): Unit = {
    val oos = new ObjectOutputStream(new FileOutputStream(rutaCategorias))
    oos.writeObject(categoriasPorUsuario.toMap)
    oos.close()
  }

  private def cargarCategorias(): Map[String, Set[String]] = {
    val f = new File(rutaCategorias)
    if (!f.exists()) return Map()
    val ois = new ObjectInputStream(new FileInputStream(f))
    val mapaInmutable = ois.readObject().asInstanceOf[scala.collection.immutable.Map[String, Set[String]]]
    ois.close()
    scala.collection.mutable.Map.from(mapaInmutable)
  }

}
