package modelo

import java.time.LocalDate

case class Meta(
                 id: Int,
                 nombre: String,
                 monto: Double,
                 fechaLimite: LocalDate,
                 tipo: String,
                 prioridad: String,
                 usuarioId: String
               ) extends Serializable
