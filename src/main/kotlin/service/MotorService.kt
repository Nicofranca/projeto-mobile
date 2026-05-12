package service

import model.Estatisticas
import model.LeituraMotor
import model.StatusMotor

/**
 * Contém as regras de negócio do sistema industrial.
 * Não sabe nada sobre banco, HTTP ou interface — só lógica pura.
 */
object MotorService {

    /**
     * Se temperatura for null (sensor offline), retorna SENSOR_OFFLINE
     * sem lançar NullPointerException — isso é o Null Safety em ação.
     */
    fun classificarStatus(temperatura: Double?): StatusMotor = when {
        temperatura == null  -> StatusMotor.SENSOR_OFFLINE
        temperatura < 50.0   -> StatusMotor.NORMAL
        temperatura < 80.0   -> StatusMotor.ATENCAO
        else                 -> StatusMotor.CRITICO
    }

    /**
     * Calcula estatísticas sobre um conjunto de leituras.
     * mapNotNull filtra os nulos de forma segura antes de calcular.
     */
    fun calcularEstatisticas(leituras: List<LeituraMotor>): Estatisticas {
        val tempValidas: List<Double> = leituras.mapNotNull { it.temperatura }

        return Estatisticas(
            total   = leituras.size,
            validas = tempValidas.size,
            nullas  = leituras.size - tempValidas.size,
            media   = tempValidas.takeIf { it.isNotEmpty() }?.average(),
            maxima  = tempValidas.maxOrNull(),
            minima  = tempValidas.minOrNull()
        )
    }
}
