package com.elitec.spatial_runtime

import com.elitec.spatial_camera.camera.SpatialCamera
import com.elitec.spatial_core.camera.CameraSnapshot
import com.elitec.spatial_core.scene.LightData
import com.elitec.spatial_core.scene.RenderableNode
import com.elitec.spatial_renderer.render.FrameScheduler
import com.elitec.spatial_renderer.render.GpuResourceHandle
import com.elitec.spatial_renderer.render.RenderBackend
import com.elitec.spatial_renderer.render.RenderFrame
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SpatialRuntimeFrameStateTest {

    @Test
    fun `render frame forwards nodes lights and camera snapshot to backend`() {
        val backend = RecordingRenderBackend()
        val runtime = SpatialRuntime(
            renderBackend = backend,
            frameScheduler = object : FrameScheduler {
                override fun requestFrame(onFrame: (RenderFrame) -> Unit) {
                    onFrame(RenderFrame(frameTimeNanos = 0L))
                }
            },
            cameraRuntime = SpatialCamera(),
        )
        val nodes = listOf(RenderableNode(meshId = "Sphere"))
        val lights = listOf(
            LightData(
                dirX = 0.25f,
                dirY = -1f,
                dirZ = 0.5f,
                intensity = 2f,
                r = 1f,
                g = 0.8f,
                b = 0.6f,
            )
        )
        val camera = CameraSnapshot(yaw = 42f, pitch = -12f, zoom = 2f)

        runtime.onInitialize()
        runtime.renderFrame(
            frameTimeNanos = 123L,
            nodes = nodes,
            lights = lights,
            cameraSnapshot = camera,
        )

        val frame = backend.frames.single()
        assertEquals(123L, frame.frameTimeNanos)
        assertEquals(nodes, frame.nodes)
        assertEquals(lights, frame.lights)
        assertEquals(camera.yaw, frame.cameraState.yaw)
        assertEquals(camera.pitch, frame.cameraState.pitch)
        assertEquals(camera.zoom, frame.cameraState.zoom)
    }

    @Test
    fun `scheduled frame preserves nodes and lights until backend dispatch`() {
        var scheduledCallback: ((RenderFrame) -> Unit)? = null
        val backend = RecordingRenderBackend()
        val runtime = SpatialRuntime(
            renderBackend = backend,
            frameScheduler = object : FrameScheduler {
                override fun requestFrame(onFrame: (RenderFrame) -> Unit) {
                    scheduledCallback = onFrame
                }
            },
            cameraRuntime = SpatialCamera(),
        )
        val nodes = listOf(RenderableNode(meshId = "Sphere"))
        val lights = listOf(LightData(dirX = 0.2f, dirY = -1f, intensity = 0.8f))
        val camera = CameraSnapshot(yaw = 15f, pitch = -5f, zoom = 1.2f)

        runtime.onInitialize()
        runtime.requestFrame(nodes = nodes, lights = lights, cameraSnapshot = camera)
        scheduledCallback!!.invoke(RenderFrame(frameTimeNanos = 9876L))

        val frame = backend.frames.single()
        assertEquals(9876L, frame.frameTimeNanos)
        assertEquals(nodes, frame.nodes)
        assertEquals(lights, frame.lights)
        assertEquals(camera, frame.cameraState)
    }


    @Test
    fun `runtime forwards borrowed gpu handles to backend without releasing them`() {
        val backend = RecordingRenderBackend()
        val resource = RecordingGpuResourceHandle("texture-1")
        val runtime = SpatialRuntime(
            renderBackend = backend,
            frameScheduler = object : FrameScheduler {
                override fun requestFrame(onFrame: (RenderFrame) -> Unit) {
                    onFrame(RenderFrame(frameTimeNanos = 1L))
                }
            },
            cameraRuntime = SpatialCamera(),
        )

        runtime.onInitialize()
        runtime.renderFrame(
            frameTimeNanos = 456L,
            nodes = emptyList(),
            cameraSnapshot = CameraSnapshot(),
            resources = listOf<GpuResourceHandle>(resource),
        )

        assertEquals(listOf(resource), backend.frames.single().resources)
        assertFalse(resource.released)
    }

    @Test
    fun `scheduled frame snapshots resource collection and keeps ownership with caller`() {
        var scheduledCallback: ((RenderFrame) -> Unit)? = null
        val backend = RecordingRenderBackend()
        val resource = RecordingGpuResourceHandle("buffer-1")
        val mutableResources = mutableListOf<GpuResourceHandle>(resource)
        val runtime = SpatialRuntime(
            renderBackend = backend,
            frameScheduler = object : FrameScheduler {
                override fun requestFrame(onFrame: (RenderFrame) -> Unit) {
                    scheduledCallback = onFrame
                }
            },
            cameraRuntime = SpatialCamera(),
        )

        runtime.onInitialize()
        runtime.requestFrame(
            nodes = emptyList(),
            cameraSnapshot = CameraSnapshot(),
            resources = mutableResources,
        )
        mutableResources.clear()
        scheduledCallback!!.invoke(RenderFrame(frameTimeNanos = 2L))

        assertEquals(listOf(resource), backend.frames.single().resources)
        assertFalse(resource.released)
    }

    private class RecordingGpuResourceHandle(override val id: String) : GpuResourceHandle {
        var released = false

        override fun release() {
            if (!released) released = true
        }
    }

    private class RecordingRenderBackend : RenderBackend {
        val frames = mutableListOf<RenderFrame>()

        override fun render(frame: RenderFrame) {
            frames += frame
        }
    }
}
