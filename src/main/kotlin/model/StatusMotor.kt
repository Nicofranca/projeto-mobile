package model

import util.Cores

enum class StatusMotor(val rotulo: String, val cor: String, val emoji: String) {
    NORMAL         ("NORMAL",         Cores.VERDE,    "✅"),
    ATENCAO        ("ATENCAO",        Cores.AMARELO,  "⚠️ "),
    CRITICO        ("CRITICO",        Cores.VERMELHO, "🔥"),
    SENSOR_OFFLINE ("SENSOR OFFLINE", Cores.ROXO,     "📡")
}
