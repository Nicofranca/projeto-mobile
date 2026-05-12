package model

data class Estatisticas(
    val total   : Int,
    val validas : Int,
    val nullas  : Int,
    val media   : Double?,
    val maxima  : Double?,
    val minima  : Double?
)
