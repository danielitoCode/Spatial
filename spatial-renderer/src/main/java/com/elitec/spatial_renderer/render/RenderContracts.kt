package com.elitec.spatial_renderer.render

import com.elitec.spatial_core.camera.CameraSnapshot
import com.elitec.spatial_core.render.Color4
import com.elitec.spatial_core.scene.LightData
import com.elitec.spatial_core.scene.RenderableNode

/** Contrato mínimo para disparar render de un frame. */
interface RenderBackend {
    fun render(frame: RenderFrame)
}

/**
 * Contrato mínimo para agendar el siguiente frame.
 *
 * [cancel] permite a un host cancelar un callback pendiente durante su `dispose()`/lifecycle
 * teardown, para que un [ChoreographerFrameScheduler]-like scheduler no dispare `onFrame` sobre una
 * instancia ya descartada (limitación no bloqueante detectada en la auditoría del ítem 1.1: no había
 * forma de cancelar un `postFrameCallback` en vuelo). Tiene un default no-op para no romper
 * implementaciones existentes que no necesiten cancelación (p. ej. `ImmediateFrameScheduler`, que es
 * síncrono y no tiene nada en vuelo que cancelar).
 */
interface FrameScheduler {
    fun requestFrame(onFrame: (RenderFrame) -> Unit)
    fun cancel() {}
}

/** Handle opaco de recursos GPU para evitar filtrar implementación concreta. */
interface GpuResourceHandle {
    val id: String
    fun release()
}

/**
 * Snapshot de datos consumidos durante un frame de render.
 *
 * [frameTimeNanos] es timestamp monotónico de frame (nanosegundos), no hora de pared.
 * [resources] son referencias prestadas: incluirlas no transfiere propiedad ni autoriza al backend
 * a liberarlas. El ciclo de vida permanece bajo control del propietario del recurso.
 * [lights] transporta contratos de luz desde Compose/runtime hasta backend. Su valor por defecto
 * conserva compatibilidad con escenas y consumidores que todavía no proporcionan iluminación.
 * Las listas forman una instantánea superficial; productores no deben mutarlas tras enviarlas.
 */
data class RenderFrame(
    val frameTimeNanos: Long,
    val nodes: List<RenderableNode> = emptyList(),
    val resources: List<GpuResourceHandle> = emptyList(),
    val cameraState: CameraSnapshot = CameraSnapshot(),
    val clearColor: Color4 = Color4.TRANSPARENT,
    val lights: List<LightData> = emptyList(),
)
