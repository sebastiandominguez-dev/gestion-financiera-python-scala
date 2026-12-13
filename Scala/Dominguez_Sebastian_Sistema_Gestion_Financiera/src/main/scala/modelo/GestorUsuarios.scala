package modelo

import java.io._
import java.nio.file.{AtomicMoveNotSupportedException, Files, Paths, StandardCopyOption}
import scala.util.Using

class GestorUsuarios(archivo: String = Almacenamiento.ruta("usuarios.dat")) {

  private val ruta = Paths.get(archivo).toAbsolutePath
  private var usuarios: List[Usuario] = cargar()

  def agregarUsuario(usuario: Usuario): (Boolean, String) = synchronized {
    if (!usuario.esValido)
      return (false, "Datos inválidos, verifique que el usuario tenga al menos 5 caracteres y la contraseña al menos 6")

    if (existeUsuario(usuario.usuario))
      return (false, "Ya existe un usuario con ese nombre de usuario")

    val nuevo = usuario.copy(contrasena = Contrasenas.codificar(usuario.contrasena))
    val actualizados = usuarios :+ nuevo
    guardar(actualizados)
    usuarios = actualizados
    (true, "Usuario registrado correctamente")
  }

  def existeUsuario(nick: String): Boolean =
    synchronized(usuarios.exists(_.usuario == nick))

  def verificarCredenciales(usuario: String, contrasena: String): Option[Usuario] =
    synchronized(usuarios.find(_.usuario == usuario)).filter(u => Contrasenas.verificar(contrasena, u.contrasena))

  private def guardar(actualizados: List[Usuario]): Unit = {
    val directorio = Files.createDirectories(ruta.getParent)
    val temporal = Files.createTempFile(directorio, "usuarios-", ".tmp")
    try {
      Using.resource(Files.newOutputStream(temporal)) { flujo =>
        Using.resource(new ObjectOutputStream(flujo))(_.writeObject(actualizados))
      }
      try Files.move(temporal, ruta, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
      catch {
        case _: AtomicMoveNotSupportedException =>
          Files.move(temporal, ruta, StandardCopyOption.REPLACE_EXISTING)
      }
    } finally Files.deleteIfExists(temporal)
  }

  private def cargar(): List[Usuario] = {
    if (!Files.exists(ruta)) return Nil
    val guardados = Using.resource(Files.newInputStream(ruta)) { flujo =>
      Using.resource(new ObjectInputStream(flujo))(_.readObject().asInstanceOf[List[Usuario]])
    }
    if (!guardados.forall(u => Contrasenas.esHash(u.contrasena))) {
      throw new IOException("Formato de credenciales incompatible. Usa un directorio de demostración nuevo.")
    }
    guardados
  }

  def getUsuarios: List[Usuario] = synchronized(usuarios)
}
