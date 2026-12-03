package com.example.myapplication

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// ============================================================================
// PARTE 3 · Pruebas del protocolo (corren sin teléfono: botón ▶ junto a la clase)
// ============================================================================
class ProtocoloTest {

    @Test
    fun checksumDelEjemploDelEnunciado() {
        assertEquals("\$CMD,LED,ON*06", Protocolo.armar("CMD", "LED", "ON"))
    }

    @Test
    fun mensajesDeLaPuerta() {
        assertEquals("\$CMD,PUERTA,OPEN*59", MensajesBodega.abrirPuerta())
        assertEquals("\$CMD,PUERTA,CLOSE*1B", MensajesBodega.cerrarPuerta())
        assertEquals("\$GET,TAG*28", MensajesBodega.pedirTag())
    }

    @Test
    fun mensajeCorruptoSeDescarta() {
        assertNull(Protocolo.leer(MensajesBodega.corrupto()))
    }

    // TODO PARTE 3: probar que SimuladorConexion responde DAT,TAG,... a GET,TAG
    //  y ACK,PUERTA,OPEN a CMD,PUERTA,OPEN (cuando esté implementado).
}
