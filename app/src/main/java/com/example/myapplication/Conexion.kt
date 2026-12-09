package com.example.myapplication

interface Conexion {
    fun conectar(): Boolean
    fun enviar(mensaje: String)
    fun recibir(): String?
    fun cerrar()
}

class SimuladorConexion : Conexion {
    private var conectado = false
    private val cola = ArrayDeque<String>()
    private val tarjetas = listOf("A1B2C3D4", "CAFE1234", "DEADBEEF")
    private var indice = 0
    private var lecturas = 0

    override fun conectar(): Boolean {
        conectado = true
        return true
    }

    override fun enviar(mensaje: String) {
        if (!conectado) return
        val m = mensaje.trim()

        if (!m.startsWith("\$") || !m.contains('*')) {
            cola.add(Protocolo.armar("ERR", "FMT"))
            return
        }

        val campos = Protocolo.leer(m)
        if (campos == null) {
            cola.add(Protocolo.armar("ERR", "CHK"))
            return
        }

        when {
            campos.size == 3 && campos[0] == "CMD" && campos[1] == "PUERTA" &&
                    (campos[2] == "OPEN" || campos[2] == "CLOSE") -> {
                cola.add(Protocolo.armar("ACK", "PUERTA", campos[2]))
            }
            campos.size == 2 && campos[0] == "GET" && campos[1] == "TAG" -> {
                lecturas++
                if (lecturas % 4 == 0) {
                    cola.add("\$DAT,TAG,A1B2C3D4*00")
                } else {
                    val tag = tarjetas[indice]
                    indice = (indice + 1) % tarjetas.size
                    cola.add(Protocolo.armar("DAT", "TAG", tag))
                }
            }
            else -> cola.add(Protocolo.armar("ERR", "CMD"))
        }
    }

    override fun recibir(): String? = cola.removeFirstOrNull()

    override fun cerrar() {
        conectado = false
        cola.clear()
        indice = 0
        lecturas = 0
    }
}