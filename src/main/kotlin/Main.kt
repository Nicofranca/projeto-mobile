import dashboard.Dashboard
import repository.LeituraRepository
import util.Cores


fun main() {
    val mongoUri     : String  = "mongodb+srv://viniciuszapella_db_user:VDCkhL8dliaUVFR9@cluster0.vcouow0.mongodb.net/?retryWrites=true&w=majority"
    val intervaloMs  : Long    = 3_000L
    val limite       : Int     = 5
    var ciclo        : Int     = 0

    val repository = LeituraRepository(mongoUri)

    Runtime.getRuntime().addShutdownHook(Thread {
        repository.fechar()
        println("\n${Cores.CIANO}Conexao encerrada. Ate mais!${Cores.RESET}")
    })

    splashScreen()

    while (true) {
        ciclo++
        val leituras = repository.buscarRecentes(limite)
        Dashboard.renderizar(leituras, ciclo)
        Thread.sleep(intervaloMs)
    }
}

private fun splashScreen() {
    println("${Cores.CIANO}${Cores.BOLD}")
    println("  ╔══════════════════════════════════════╗")
    println("  ║  IoT Industrial — Kotlin Client      ║")
    println("  ║  Conectando ao MongoDB Atlas...      ║")
    println("  ╚══════════════════════════════════════╝")
    println(Cores.RESET)
    Thread.sleep(1_500)
}
