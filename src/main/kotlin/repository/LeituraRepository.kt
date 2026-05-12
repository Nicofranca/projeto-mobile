package repository

import com.mongodb.client.MongoClient
import com.mongodb.client.MongoClients
import com.mongodb.client.MongoCollection
import com.mongodb.client.model.Sorts
import model.LeituraMotor
import org.bson.Document

/**
 * Responsável exclusivamente pelo acesso ao MongoDB Atlas.
 * Isola toda a comunicação com o banco — nenhum outro arquivo conhece o Mongo.
 */
class LeituraRepository(mongoUri: String) {

    private val client: MongoClient = MongoClients.create(mongoUri)

    private val colecao: MongoCollection<Document> = client
        .getDatabase("industria_iot")
        .getCollection("leituras_motor")

    /**
     * Busca as [limite] leituras mais recentes, ordenadas por timestamp desc.
     * doc.getDouble("temperatura") retorna null automaticamente quando o campo
     * foi salvo como null no Mongo — ativando o Null Safety do Kotlin.
     */
    fun buscarRecentes(limite: Int = 5): List<LeituraMotor> {
        return try {
            colecao
                .find()
                .sort(Sorts.descending("timestamp"))
                .limit(limite)
                .map { doc ->
                    LeituraMotor(
                        motorId     = doc.getInteger("motor_id") ?: 0,
                        temperatura = doc.getDouble("temperatura"),  // null se sensor offline
                        timestamp   = doc.getString("timestamp") ?: ""
                    )
                }
                .toList()
        } catch (e: Exception) {
            println("${util.Cores.VERMELHO}[Repositório] Erro: ${e.message}${util.Cores.RESET}")
            emptyList()
        }
    }

    fun fechar() = client.close()
}
