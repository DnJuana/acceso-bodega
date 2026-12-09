package com.example.myapplication

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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

    @Test
    fun simuladorRespondeTagYConfirmacionDePuerta() {
        val sim = SimuladorConexion()
        assertTrue(sim.conectar())

        // 1. GET,TAG debe entregar la primera tarjeta en orden: DAT,TAG,A1B2C3D4
        sim.enviar(MensajesBodega.pedirTag())
        val respTag = sim.recibir()
        assertNotNull(respTag)
        assertEquals(listOf("DAT", "TAG", "A1B2C3D4"), Protocolo.leer(respTag!!))

        // 2. CMD,PUERTA,OPEN debe responder ACK,PUERTA,OPEN
        sim.enviar(MensajesBodega.abrirPuerta())
        val respOpen = sim.recibir()
        assertNotNull(respOpen)
        assertEquals(listOf("ACK", "PUERTA", "OPEN"), Protocolo.leer(respOpen!!))

        // 3. CMD,PUERTA,CLOSE debe responder ACK,PUERTA,CLOSE
        sim.enviar(MensajesBodega.cerrarPuerta())
        val respClose = sim.recibir()
        assertNotNull(respClose)
        assertEquals(listOf("ACK", "PUERTA", "CLOSE"), Protocolo.leer(respClose!!))

        sim.cerrar()
    }

    @Test
    fun simuladorRespondeErroresDeFormatoYChecksum() {
        val sim = SimuladorConexion()
        sim.conectar()

        // Sin $ ni * -> ERR,FMT
        sim.enviar("CMD,PUERTA,OPEN")
        val respFmt = sim.recibir()
        assertNotNull(respFmt)
        assertEquals(listOf("ERR", "FMT"), Protocolo.leer(respFmt!!))

        // Checksum incorrecto -> ERR,CHK
        sim.enviar("\$CMD,PUERTA,OPEN*00")
        val respChk = sim.recibir()
        assertNotNull(respChk)
        assertEquals(listOf("ERR", "CHK"), Protocolo.leer(respChk!!))

        sim.cerrar()
    }
}