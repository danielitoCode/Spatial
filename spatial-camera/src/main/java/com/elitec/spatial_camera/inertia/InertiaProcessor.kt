package com.elitec.spatial_camera.inertia

import com.elitec.spatial_camera.camera.CameraDelta
import kotlin.math.abs

/**
 * Handles cinematic gesture inertia and damping decay for smooth orbit and zoom controls.
 */
class InertiaProcessor(
    private val dampingFactor: Float = DEFAULT_DAMPING_FACTOR,
    private val stopThreshold: Float = DEFAULT_STOP_THRESHOLD
) {
    private var velocityYaw = 0f
    private var velocityPitch = 0f
    private var velocityZoom = 1f // Multiplicative identity

    /**
     * Feeds recent user interaction deltas into the accumulator to update instantaneous velocities.
     */
    fun feedDelta(delta: CameraDelta) {
        velocityYaw = delta.deltaYaw
        velocityPitch = delta.deltaPitch
        if (delta.zoomScaleDelta != 1f) {
            velocityZoom = delta.zoomScaleDelta
        }
    }

    /**
     * Computes the next decayed [CameraDelta] step based on the damping factor.
     * Returns null when energy drops below the stop threshold.
     */
    fun computeDecayStep(): CameraDelta? {
        velocityYaw *= dampingFactor
        velocityPitch *= dampingFactor
        
        // Decay multiplicative zoom towards 1.0 (rest state)
        val zoomDeviation = velocityZoom - 1f
        velocityZoom = 1f + (zoomDeviation * dampingFactor)

        val hasYaw = abs(velocityYaw) > stopThreshold
        val hasPitch = abs(velocityPitch) > stopThreshold
        val hasZoom = abs(velocityZoom - 1f) > stopThreshold * 0.01f

        if (!hasYaw && !hasPitch && !hasZoom) {
            reset()
            return null
        }

        return CameraDelta(
            deltaYaw = if (hasYaw) velocityYaw else 0f,
            deltaPitch = if (hasPitch) velocityPitch else 0f,
            zoomScaleDelta = velocityZoom
        )
    }

    fun reset() {
        velocityYaw = 0f
        velocityPitch = 0f
        velocityZoom = 1f
    }

    companion object {
        const val DEFAULT_DAMPING_FACTOR = 0.88f
        const val DEFAULT_STOP_THRESHOLD = 0.005f
    }
}
