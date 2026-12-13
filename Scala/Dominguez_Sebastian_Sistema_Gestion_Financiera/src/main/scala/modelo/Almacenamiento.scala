package modelo

import java.nio.file.Paths

object Almacenamiento {
  def ruta(nombre: String): String =
    Paths.get(sys.props.getOrElse("gestion.datos", "datos-demo")).resolve(nombre).toString
}
