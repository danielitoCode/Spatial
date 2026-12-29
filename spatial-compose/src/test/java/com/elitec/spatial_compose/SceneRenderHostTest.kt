package com.elitec.spatial_compose

import android.view.View
import com.elitec.spatial_compose.scene.SceneRenderHost
import com.elitec.spatial_compose.scene.SceneRenderHostHolder
import com.elitec.spatial_compose.scene.renderSceneFrame
import com.elitec.spatial_core.camera.CameraSnapshot
import com.elitec.spatial_core.scene.LightData
import com.elitec.spatial_core.scene.MaterialData
import com.elitec.spatial_core.scene.RenderableNode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class SceneRenderHostTest {

    @Test
    fun `scene frame dispatch sends nodes lights camera then frame request`() {
        val node = RenderableNode(
            meshId = "Cube",
            material = MaterialData(r = 1f, g = 0f, b = 0f),
        )
        val nodes = listOf(node)
        val lights = listOf(LightData(dirY = -1f, intensity = 1.5f))
        val camera = CameraSnapshot(yaw = 30f, pitch = -15f, zoom = 1.5f)
        val host = RecordingSceneRenderHost()

        host.renderSceneFrame(nodes, camera, lights = lights)

        assertEquals(listOf("nodes", "lights", "camera", "requestFrame"), host.events)
        assertSame(nodes, host.nodes)
        assertSame(lights, host.lights)
        assertEquals(camera, host.cameraSnapshot)
        assertEquals(1, host.requestFrameCount)
    }

    @Test
    fun `scene frame dispatch remains compatible when no lights are supplied`() {
        val host = RecordingSceneRenderHost()

        host.renderSceneFrame(
            nodes = listOf(RenderableNode(meshId = "Cube")),
            cameraSnapshot = CameraSnapshot(),
        )

        assertEquals(emptyList<LightData>(), host.lights)
        assertEquals(listOf("nodes", "lights", "camera", "requestFrame"), host.events)
    }

    @Test
    fun `host holder disposes current host when scene leaves composition`() {
        val host = RecordingSceneRenderHost()
        val holder = SceneRenderHostHolder().apply {
            this.host = host
        }

        holder.dispose()

        assertEquals(listOf("dispose"), host.events)
        assertEquals(1, host.disposeCount)
        assertNull(holder.host)
    }

    private class RecordingSceneRenderHost : SceneRenderHost {
        val events = mutableListOf<String>()
        var nodes: List<RenderableNode>? = null
        var lights: List<LightData>? = null
        var cameraSnapshot: CameraSnapshot? = null
        var requestFrameCount = 0
        var disposeCount = 0

        override val view: View
            get() = error("The pure host-order test does not need an Android View instance.")

        override fun updateScene(nodes: List<RenderableNode>) {
            events += "nodes"
            this.nodes = nodes
        }

        override fun updateLights(lights: List<LightData>) {
            events += "lights"
            this.lights = lights
        }

        override fun updateCamera(cameraSnapshot: CameraSnapshot) {
            events += "camera"
            this.cameraSnapshot = cameraSnapshot
        }

        override fun requestFrame() {
            events += "requestFrame"
            requestFrameCount += 1
        }

        override fun dispose() {
            events += "dispose"
            disposeCount += 1
        }
    }
}
