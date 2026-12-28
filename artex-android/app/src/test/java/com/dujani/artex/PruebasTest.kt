package com.dujani.artex

import org.junit.Assert.*
import org.junit.Test

class PruebasTest {
    @Test fun catalogoCompleto() {
        assertEquals(350, Catalogo.total)
        assertEquals(350, Catalogo.rutas.size)
        assertEquals(350, Catalogo.rutas.distinctBy { it.metodo + it.plantilla }.size)
        assertEquals(151, Catalogo.rutas.count { it.metodo == "GET" })
        assertEquals(121, Catalogo.rutas.count { it.metodo == "POST" })
        assertEquals(39, Catalogo.rutas.count { it.metodo == "DELETE" })
        assertEquals(25, Catalogo.rutas.count { it.metodo == "PUT" })
        assertEquals(14, Catalogo.rutas.count { it.metodo == "PATCH" })
    }
    @Test fun destinosYGrupos() {
        assertEquals(6, GRUPOS.size)
        assertEquals(23, GRUPOS.sumOf { it.second.size })
        assertEquals(12, PESTANAS.size)
        assertEquals(listOf("Panel", "Tareas", "Hallazgos", "Activos", "Más"), BARRA)
    }
    @Test fun redaccionSecretos() {
        assertFalse(Red.redactar("Authorization: Bearer abc.def-123").contains("abc.def"))
        assertFalse(Red.redactar("{\"password\":\"secreto\"}").contains("secreto"))
        assertFalse(Red.redactar("api_key=xyz123").contains("xyz123"))
    }
    @Test fun jsonCampos() {
        val j = Red.jsonDe(mapOf("nombre" to "a\"b", "n" to "3", "ok" to "true"))
        assertTrue(j.contains("\\\"")); assertTrue(j.contains("\"n\":3")); assertTrue(j.contains("\"ok\":true"))
    }
    @Test fun tokenExtraido() {
        assertEquals("t123", Red.extraerToken("{\"token\":\"t123\"}"))
        assertNull(Red.extraerToken("{}"))
    }
}
