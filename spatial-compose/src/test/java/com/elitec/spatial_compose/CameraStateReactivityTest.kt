package com.elitec.spatial_compose

import androidx.compose.runtime.snapshots.Snapshot
import com.elitec.spatial_compose.state.CameraState
import com.elitec.spatial_units.deg
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraStateReactivityTest {

    @Test
    fun `snapshot observation registers dependency and detects state mutations`() {
        // Given
        val cameraState = CameraState(yaw = 10f.deg, pitch = 15f.deg, zoom = 1.0f)
        var observationCalled = 0

        // When: Simulate Compose tracking by wrapping the snapshot read inside a Snapshot observer
        Snapshot.observe(
            readObserver = { _ ->
                observationCalled++
            }
        ) {
            // This is exactly what Scene.kt does when calling cameraState.snapshot()
            cameraState.snapshot()
        }

        // Then: The readObserver must have been triggered at least once for yaw, pitch, zoom, or version
        assertTrue("Compose should register read tracking on camera properties", observationCalled > 0)

        // When: Mutating state properties
        cameraState.orbitBy(deltaYawDegrees = 5f, deltaPitchDegrees = 2f)

        // Then: Values are synced and Compose state flow remains reactive
        assertEquals(15f, cameraState.snapshot().yaw, 1e-5f)
        assertEquals(17f, cameraState.snapshot().pitch, 1e-5f)
    }

    @Test
    fun `clamping bounds remain reactive and consistent on extreme zoom updates`() {
        val cameraState = CameraState(yaw = 0f.deg, pitch = 0f.deg, zoom = 1.0f)

        // Attempting to zoom past max clamp
        cameraState.zoomTo(100f)
        assertEquals(4.0f, cameraState.snapshot().zoom, 1e-5f) // Strict MAX_ZOOM restriction

        // Attempting to zoom below min clamp
        cameraState.zoomTo(0.01f)
        assertEquals(0.3f, cameraState.snapshot().zoom, 1e-5f) // Strict MIN_ZOOM restriction
    }
}
