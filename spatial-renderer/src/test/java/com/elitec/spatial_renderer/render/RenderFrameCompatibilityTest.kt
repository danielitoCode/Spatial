package com.elitec.spatial_renderer.render

import com.elitec.spatial_core.camera.CameraSnapshot
import com.elitec.spatial_core.render.Color4
import org.junit.Assert.assertTrue
import org.junit.Test

class RenderFrameCompatibilityTest {
    @Test
    fun `legacy five argument positional constructor keeps empty lights default`() {
        val frame = RenderFrame(
            10L,
            emptyList(),
            emptyList(),
            CameraSnapshot(),
            Color4.TRANSPARENT,
        )

        assertTrue(frame.lights.isEmpty())
    }
}
