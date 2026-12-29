package com.elitec.spatial_renderer

import com.elitec.spatial_renderer.render.RenderFrame
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RenderFrameLightingScopeTest {

    @Test
    fun `render frame exposes light transport for Core 2`() {
        val renderFrameProperties = RenderFrame::class.java.declaredFields.map { it.name }

        assertTrue(
            "Core #2 render frames must expose light transport",
            renderFrameProperties.contains("lights"),
        )
    }

    @Test
    fun `render frame defaults to no lights for compatibility`() {
        val frame = RenderFrame(frameTimeNanos = 0L)

        assertEquals(emptyList<Any>(), frame.lights)
    }
}
