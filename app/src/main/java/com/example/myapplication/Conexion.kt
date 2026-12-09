package com.example.myapplication

// Contrato que usan las pantallas. No saben si detrás hay un simulador o Bluetooth real.
interface Conexion {
    fun conectar(): Boolean
    fun enviar(mensaje: String)
    fun recibir(): String?      // null si no hay mensajes pendientes
    fun cerrar()
}

// Simula al microcontrolador de la bodega (lector de tarjetas + cerradura).
class SimuladorConexion : Conexion {
    private var conectado = false
    private val cola = ArrayDeque<String>()

    // Tarjetas de prueba (coordinar con el grupo registrar "A1B2C3D4" en el CRUD)
    private val tarjetasDePrueba = listOf("A1B2C3D4", "CAFE1234", "DEADBEEF")
    private var contadorLecturas = 0

    override fun conectar(): Boolean {
        conectado = true
        return true
    }

    override fun enviar(mensaje: String) {
        if (!conectado) return
        val campos = Protocolo.leer(mensaje)
        if (campos == null) {
            cola.add(Protocolo.armar("ERR", "CHK"))
            return
        }

        when {
            // Acepta SOLO CMD,PUERTA,OPEN o CMD,PUERTA,CLOSE
            campos.size == 3 && campos[0] == "CMD" && campos[1] == "PUERTA" &&
                    (campos[2] == "OPEN" || campos[2] == "CLOSE") -> {
                cola.add(Protocolo.armar("ACK", "PUERTA", campos[2]))
            }

            // Responde lectura de tarjeta: $DAT,TAG,<codigo>*CC
            campos.size == 2 && campos[0] == "GET" && campos[1] == "TAG" -> {
                contadorLecturas++
                // Cada 4 lecturas envía un mensaje corrupto para la demo del indicador 13
                if (contadorLecturas % 4 == 0) {
                    cola.add("\$DAT,TAG,A1B2C3D4*00")
                } else {
                    val tag = tarjetasDePrueba.random()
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
    }
}