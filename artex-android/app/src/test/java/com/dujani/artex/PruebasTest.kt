package com.dujani.artex

import com.dujani.artex.mas.GRUPOS
import com.dujani.artex.red.ClienteArtex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PruebasTest {
    @Test fun organizacionOriginal() {
        assertEquals(6, GRUPOS.size)
        assertEquals(179, GRUPOS.sumOf { it.destinos.size })
    }
    @Test fun numeroSinInventar() {
        assertEquals(17L, ClienteArtex.numero("{\"findings\": 17}", "findings"))
        assertNull(ClienteArtex.numero("{}", "findings"))
    }
}
