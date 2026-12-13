package modelo

import java.security.{MessageDigest, SecureRandom}
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import scala.util.Try

private[modelo] object Contrasenas {
  private val algoritmo = "PBKDF2WithHmacSHA256"
  private val iteraciones = 600000
  private val bytesSal = 16
  private val bytesHash = 32
  private val aleatorio = new SecureRandom()
  private val codificador = Base64.getEncoder
  private val decodificador = Base64.getDecoder

  def codificar(contrasena: String): String = {
    val sal = new Array[Byte](bytesSal)
    aleatorio.nextBytes(sal)
    val hash = derivar(contrasena, sal)
    s"$algoritmo:$iteraciones:${codificador.encodeToString(sal)}:${codificador.encodeToString(hash)}"
  }

  def esHash(guardada: String): Boolean = componentes(guardada).isDefined

  def verificar(contrasena: String, guardada: String): Boolean =
    componentes(guardada).exists { case (sal, hash) =>
      MessageDigest.isEqual(hash, derivar(contrasena, sal))
    }

  private def componentes(guardada: String): Option[(Array[Byte], Array[Byte])] =
    guardada.split(":", -1) match {
      case Array(`algoritmo`, costo, salTexto, hashTexto) if costo == iteraciones.toString =>
        Try((decodificador.decode(salTexto), decodificador.decode(hashTexto))).toOption
          .filter { case (sal, hash) => sal.length == bytesSal && hash.length == bytesHash }
      case _ => None
    }

  private def derivar(contrasena: String, sal: Array[Byte]): Array[Byte] = {
    val caracteres = contrasena.toCharArray
    val especificacion = new PBEKeySpec(caracteres, sal, iteraciones, bytesHash * 8)
    try SecretKeyFactory.getInstance(algoritmo).generateSecret(especificacion).getEncoded
    finally {
      especificacion.clearPassword()
      java.util.Arrays.fill(caracteres, '\u0000')
    }
  }
}
