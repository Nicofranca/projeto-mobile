package dashboard

import model.Estatisticas
import model.LeituraMotor
import model.StatusMotor
import service.MotorService
import util.Cores

/**
 * Responsável apenas por renderizar as informações no terminal.
 * Nao acessa banco nem contém regras de negócio.
 */
object Dashboard {

    fun renderizar(leituras: List<LeituraMotor>, ciclo: Int) {
        val borda = Cores.CIANO + Cores.BOLD
        val R     = Cores.RESET

        limparTela()

        println("$borda╔══════════════════════════════════════════════════════════════╗$R")
        println("$borda║   🏭  SISTEMA IoT INDUSTRIAL — Dashboard Kotlin              ║$R")
        println("$borda╠══════════════════════════════════════════════════════════════╣$R")
        println("${Cores.CINZA}  Fonte: MongoDB Atlas | Ciclo: #$ciclo | Polling: 3s | Leituras: ${leituras.size}$R")
        println("$borda╠══════════════════════════════════════════════════════════════╣$R")

        if (leituras.isEmpty()) {
            println("${Cores.VERMELHO}${Cores.BOLD}  Sem dados. Verifique se o populador Python esta rodando.$R")
        } else {
            renderTabela(leituras)
            val stats = MotorService.calcularEstatisticas(leituras)
            renderEstatisticas(stats, borda, R)
            renderAlertas(leituras, stats)
        }

        println("$borda╚══════════════════════════════════════════════════════════════╝$R")
        println("${Cores.CINZA}  [Ctrl+C para encerrar]$R")
    }

    private fun limparTela() = print("\u001B[2J\u001B[H")

    private fun renderTabela(leituras: List<LeituraMotor>) {
        println("${Cores.BOLD}  Motor │  Temperatura  │  Timestamp      │  Status${Cores.RESET}")
        println("${Cores.CINZA}  ──────┼───────────────┼─────────────────┼──────────────────────${Cores.RESET}")

        leituras.forEach { leitura ->
            val status = MotorService.classificarStatus(leitura.temperatura)

            // Operador Elvis (?:) — se null, exibe "NULL" sem travar
            val tempDisplay = leitura.temperatura
                ?.let { "   %6.1f C  ".format(it) }
                ?: "     NULL     "

            val ts = formatarTimestamp(leitura.timestamp)
            println("${status.cor}  M-${leitura.motorId.toString().padEnd(3)} │ $tempDisplay │ $ts │ ${status.emoji} ${status.rotulo}${Cores.RESET}")
        }
    }

    private fun renderEstatisticas(stats: Estatisticas, borda: String, R: String) {
        val mediaStr  = stats.media?.let  { "%.1f C".format(it) } ?: "N/A"
        val maximaStr = stats.maxima?.let { "%.1f C".format(it) } ?: "N/A"
        val minimaStr = stats.minima?.let { "%.1f C".format(it) } ?: "N/A"

        println("$borda╠══════════════════════════════════════════════════════════════╣$R")
        println("${Cores.BOLD}  Estatisticas$R")
        println("     Leituras validas : ${Cores.VERDE}${stats.validas}/${stats.total}$R")
        println("     Media: ${Cores.CIANO}$mediaStr$R  |  Max: ${Cores.VERMELHO}$maximaStr$R  |  Min: ${Cores.VERDE}$minimaStr$R")
    }

    private fun renderAlertas(leituras: List<LeituraMotor>, stats: Estatisticas) {
        if (stats.nullas > 0) {
            println()
            println("${Cores.ROXO}${Cores.BOLD}  [ALERTA] ${stats.nullas} sensor(es) OFFLINE detectado(s)!")
            println("     Acionando protocolo de manutencao preventiva...${Cores.RESET}")
        }

        val criticos = leituras.filter {
            MotorService.classificarStatus(it.temperatura) == StatusMotor.CRITICO
        }
        if (criticos.isNotEmpty()) {
            println()
            println("${Cores.VERMELHO}${Cores.BOLD}  [CRITICO] Temperatura acima de 80 C detectada!")
            println("     Reduzindo carga do motor imediatamente...${Cores.RESET}")
        }
    }

    private fun formatarTimestamp(ts: String): String = try {
        val (data, hora) = ts.take(19).split("T")
        val partes = data.split("-")
        "${partes[2]}/${partes[1]} $hora"
    } catch (e: Exception) {
        ts.take(16)
    }
}
