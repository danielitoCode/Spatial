package com.elitec.spatial_runtime

import com.elitec.spatial_camera.camera.CameraDelta
import com.elitec.spatial_camera.camera.CameraRuntimeContract
import com.elitec.spatial_core.camera.CameraSnapshot
import com.elitec.spatial_core.camera.CameraUpdateSource
import com.elitec.spatial_core.render.Color4
import com.elitec.spatial_core.render.FrameSnapshot
import com.elitec.spatial_core.render.SpatialRenderLoopContract
import com.elitec.spatial_core.render.buildOrbitFrameSnapshot
import com.elitec.spatial_core.scene.LightData
import com.elitec.spatial_core.scene.RenderableNode
import com.elitec.spatial_gesture.OrbitGestureDelta
import com.elitec.spatial_gesture.PinchZoomDelta
import com.elitec.spatial_renderer.render.FrameScheduler
import com.elitec.spatial_renderer.render.GpuResourceHandle
import com.elitec.spatial_renderer.render.RenderBackend
import com.elitec.spatial_renderer.render.RenderFrame

class SpatialRuntime(
    private val renderBackend: RenderBackend,
    private val frameScheduler: FrameScheduler,
    private val cameraRuntime: CameraRuntimeContract,
) : SpatialRenderLoopContract {

    private var initialized = false

    /**
     * Viewport aspect ratio (width / height), synced from `onSurfaceChanged` via the render host.
     * Defaults to 1:1 until the surface reports its real size, matching the renderer's own default.
     */
    @Volatile private var aspectRatio: Float = 1f

    override fun onInitialize() {
        initialized = true
    }

    /** Synchronizes the viewport aspect ratio used to populate [FrameSnapshot.viewProjection]. */
    fun updateViewport(aspectRatio: Float) {
        this.aspectRatio = if (aspectRatio.isFinite() && aspectRatio > 0f) aspectRatio else 1f
    }

    override fun onFrame(snapshot: FrameSnapshot) {
        onFrame(
            snapshot = snapshot,
            nodes = emptyList(),
            cameraSnapshot = cameraRuntime.snapshot(),
        )
    }

    fun onFrame(
        snapshot: FrameSnapshot,
        nodes: List<RenderableNode>,
        lights: List<LightData> = emptyList(),
        cameraSnapshot: CameraSnapshot,
        resources: List<GpuResourceHandle> = emptyList(),
    ) {
        if (!initialized) return

        syncCameraSnapshot(cameraSnapshot)
        renderBackend.render(
            RenderFrame(
                frameTimeNanos = snapshot.frameTimeNanos,
                nodes = nodes.toList(),
                resources = resources.toList(),
                cameraState = cameraRuntime.snapshot(),
                clearColor = snapshot.clearColor,
                lights = lights.toList(),
            )
        )
    }

    fun renderFrame(
        frameTimeNanos: Long,
        nodes: List<RenderableNode>,
        lights: List<LightData> = emptyList(),
        cameraSnapshot: CameraSnapshot,
        clearColor: Color4 = Color4.TRANSPARENT,
        resources: List<GpuResourceHandle> = emptyList(),
    ) {
        onFrame(
            snapshot = buildOrbitFrameSnapshot(
                frameTimeNanos = frameTimeNanos,
                cameraSnapshot = cameraSnapshot,
                aspectRatio = aspectRatio,
                clearColor = clearColor,
            ),
            nodes = nodes,
            lights = lights,
            cameraSnapshot = cameraSnapshot,
            resources = resources,
        )
    }

    /**
     * Encola frame con snapshot independiente de colecciones.
     *
     * Los handles GPU siguen siendo prestados: quien llama debe mantenerlos vivos hasta que el
     * callback agendado termine de consumir el frame. Shutdown cancela callback pendiente, pero
     * no libera handles porque runtime no es su propietario.
     */
    fun requestFrame(
        nodes: List<RenderableNode>,
        lights: List<LightData> = emptyList(),
        cameraSnapshot: CameraSnapshot,
        clearColor: Color4 = Color4.TRANSPARENT,
        resources: List<GpuResourceHandle> = emptyList(),
    ) {
        val capturedNodes = nodes.toList()
        val capturedLights = lights.toList()
        val capturedResources = resources.toList()
        frameScheduler.requestFrame { scheduledFrame ->
            renderFrame(
                frameTimeNanos = scheduledFrame.frameTimeNanos,
                nodes = capturedNodes,
                lights = capturedLights,
                cameraSnapshot = cameraSnapshot,
                clearColor = clearColor,
                resources = capturedResources,
            )
        }
    }

    override fun onShutdown() {
        initialized = false
        // Cancelar callbacks en vuelo; runtime no libera recursos prestados.
        frameScheduler.cancel()
    }

    fun onOrbitGesture(delta: OrbitGestureDelta) {
        applyCameraDelta(
            delta = CameraDelta(deltaYaw = delta.deltaYaw, deltaPitch = delta.deltaPitch),
            source = CameraUpdateSource.Gesture,
        )
    }

    fun onPinchGesture(delta: PinchZoomDelta) {
        applyCameraDelta(
            delta = CameraDelta(zoomScaleDelta = delta.scaleDelta),
            source = CameraUpdateSource.Gesture,
        )
    }

    /** Synchronizes the runtime camera from the official Core #1 snapshot contract. */
    fun syncCameraSnapshot(snapshot: CameraSnapshot) {
        cameraRuntime.syncSnapshot(snapshot)
    }

    /** Applies a Compose- or runtime-produced camera delta through the shared camera contract. */
    fun applyCameraDelta(
        delta: CameraDelta,
        source: CameraUpdateSource = CameraUpdateSource.Gesture,
    ) {
        cameraRuntime.applyDelta(delta = delta, source = source)
    }
}
