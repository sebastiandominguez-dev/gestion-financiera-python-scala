package modelo

case class Usuario(
                    nombre: String,
                    apellido: String,
                    usuario: String,
                    contrasena: String
                  ) extends Serializable {

  def validarNombre: Boolean = nombre.nonEmpty && nombre.forall(_.isLetter)

  def validarApellido: Boolean = apellido.nonEmpty && apellido.forall(_.isLetter)

  def validarUsuario: Boolean = usuario.matches("^[\\w.-]{5,}$") // mínimo 5 letras

  def validarContrasena: Boolean = contrasena.length >= 6

  def esValido: Boolean =
    validarNombre && validarApellido && validarUsuario && validarContrasena
}
