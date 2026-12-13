package modelo

import java.io.Serializable
import java.time.LocalDate

case class Presupuesto(
                        id: Int,
                        nombre: String,
                        ingresosNetos: Double,
                        gastosFijos: Double,
                        gastosVariables: Double,
                        gastosDiscrecionales: Double,
                        usuarioId: String,
                        anio: Int = LocalDate.now().getYear
                      ) extends Serializable {

  def totalGastos: Double = gastosFijos + gastosVariables + gastosDiscrecionales

  def diferencia: Double = ingresosNetos - totalGastos

  def esValido: Boolean = {
    nombre.trim.nonEmpty &&
      ingresosNetos >= 0 &&
      gastosFijos >= 0 &&
      gastosVariables >= 0 &&
      gastosDiscrecionales >= 0
  }
}