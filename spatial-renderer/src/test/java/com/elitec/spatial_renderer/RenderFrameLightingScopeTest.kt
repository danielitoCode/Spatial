package com.elitec.spatial_renderer

import com.elitec.spatial_core.camera.CameraSnapshot
import com.elitec.spatial_core.render.Color4
import com.elitec.spatial_core.scene.LightData
import com.elitec.spatial_core.scene.RenderableNode
import com.elitec.spatial_renderer.render.GpuResourceHandle
import com.elitec.spatial_renderer.render.RenderFrame
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class RenderFrameLightingScopeTest {

    @Test
    fun `render frame carries complete render snapshot without dropping fields`() {
        val nodes = listOf(RenderableNode(meshId = "Cube"))
        val lights = listOf(LightData(dirY = -1f, intensity = 1.5f))
        val resources = listOf(TestGpuResourceHandle("mesh-1"))
        val camera = CameraSnapshot(yaw = 25f, pitch = -10f, zoom = 1.5f)
        val clearColor = Color4(0.1f, 0.2f, 0.3f, 1f)

        val frame = RenderFrame(
            frameTimeNanos = 1234L,
            nodes = nodes,
            resources = resources,
            cameraState = camera,
            clearColor = clearColor,
            lights = lights,
        )

        assertEquals(1234L, frame.frameTimeNanos)
        assertSame(nodes, frame.nodes)
        assertSame(resources, frame.resources)
        assertEquals(camera, frame.cameraState)
        assertEquals(clearColor, frame.clearColor)
        assertSame(lights, frame.lights)
    }

    @Test
    fun `new light field defaults empty and preserves legacy construction`() {
        val frame = RenderFrame(frameTimeNanos = 0L)

        assertEquals(emptyList<LightData>(), frame.lights)
        assertEquals(emptyList<RenderableNode>(), frame.nodes)
        assertEquals(emptyList<GpuResourceHandle>(), frame.resources)
        assertEquals(Color4.TRANSPARENT, frame.clearColor)
    }

    private class TestGpuResourceHandle(override val id: String) : GpuResourceHandle {
        override fun release() = Unit
    }
}
