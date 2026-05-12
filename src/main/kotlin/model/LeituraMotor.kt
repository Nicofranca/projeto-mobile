package model

/**
 * Representa uma leitura vinda do MongoDB.
 * temperatura é Double? — nullable — pois o sensor pode falhar e gravar null.
 */
data class LeituraMotor(
    val motorId     : Int,
    val temperatura : Double?,   // ← NULL SAFETY: campo anulável
    val timestamp   : String
)
