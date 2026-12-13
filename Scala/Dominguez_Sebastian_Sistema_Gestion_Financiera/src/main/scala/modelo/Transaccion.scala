package modelo

import java.time.LocalDate

case class Transaccion(
                        id: Int,
                        tipo: String,
                        categoria: String,
                        monto: Double,
                        descripcion: String,
                        dia: Int,
                        mes: Int,
                        anio: Int,
                        usuarioId: String
                      ) extends Serializable {
  val fecha: LocalDate = LocalDate.of(anio, mes, dia)
}

