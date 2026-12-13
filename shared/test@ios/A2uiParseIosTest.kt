package com.davi.dev.gemmasenpai

import androidx.a2ui.compose.runtime.A2uiMessageParser
import androidx.a2ui.model.protocol.A2uiCreateSurfaceMessage
import androidx.a2ui.model.protocol.A2uiUpdateComponentsMessage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

// iOS only: on the Android host (JVM) the library's parser needs android.util.JsonReader, which is not mocked.
class A2uiParseTest {
    private val parser = A2uiMessageParser()

    @Test
    fun parsesCreateSurface() {
        val m = assertIs<A2uiCreateSurfaceMessage>(parser.parse(CREATE))
        assertEquals("main", m.surfaceId)
        assertEquals(CATALOG, m.catalogId)
    }

    @Test
    fun parsesFlatComponentListAndKeepsUnknownOnes() {
        val m = assertIs<A2uiUpdateComponentsMessage>(parser.parse(UPDATE))
        assertEquals(listOf("root__text_1", "x", "root"), m.components.map { it.id })
    }
}
