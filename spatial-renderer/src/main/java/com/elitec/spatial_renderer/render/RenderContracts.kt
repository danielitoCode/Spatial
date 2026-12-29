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
 * instancia ya descartada. Tiene un default no-op para preservar implementaciones existentes que no
 * necesiten cancelación (p. ej. `ImmediateFrameScheduler`, que es síncrono).
 */
interface FrameScheduler {
    fun requestFrame(onFrame: (RenderFrame) -> Unit)
    fun cancel() {}
}

/**
 * Referencia opaca a un recurso GPU.
 *
 * Ownership:
 * - La instancia que crea/adquiere el handle es su único propietario y responsable de liberarlo.
 * - Frames, runtime y renderer sólo reciben referencias prestadas; nunca adquieren ownership.
 * - El propietario debe coordinar `release()` con el hilo/contexto GL que creó el recurso.
 * - `release()` debe ser idempotente. Tras liberación, el handle no puede volver a usarse.
 * - El propietario debe mantener el recurso vivo mientras cualquier frame encolado pueda consumirlo.
 *
 * El renderer puede conservar temporalmente la referencia, pero al descartar un frame o perderse
 * el contexto sólo elimina esa referencia: nunca llama a `release()`.
 */
interface GpuResourceHandle {
    val id: String

    /** Libera recurso bajo responsabilidad exclusiva del propietario; debe ser idempotente. */
    fun release()
}

/**
 * Snapshot de datos consumidos durante un frame de render.
 *
 * [frameTimeNanos] es timestamp monotónico de frame (nanosegundos), no hora de pared.
 * [resources] contiene referencias GPU prestadas: incluirlas no transfiere propiedad ni autoriza
 * al backend a liberarlas. El propietario debe mantenerlas vivas hasta terminar su consumo.
 * [lights] transporta contratos de luz hasta backend; vacío por defecto preserva escenas legacy.
 * Las listas son snapshots superficiales; runtime y renderer copian colecciones al cruzar límites
 * asíncronos. Los objetos contenidos siguen perteneciendo a sus respectivos propietarios.
 */
data class RenderFrame @JvmOverloads constructor(
    val frameTimeNanos: Long,
    val nodes: List<RenderableNode> = emptyList(),
    val resources: List<GpuResourceHandle> = emptyList(),
    val cameraState: CameraSnapshot = CameraSnapshot(),
    val clearColor: Color4 = Color4.TRANSPARENT,
    val lights: List<LightData> = emptyList(),
)
