package com.elitec.spatial_camera.camera

import com.elitec.spatial_core.camera.CameraSnapshot
import org.junit.Assert.assertEquals
import org.junit.Test

class SpatialCameraSanitizationTest {
    @Test
    fun `initial snapshot is sanitized before becoming camera state`() {
        val camera = SpatialCamera(
            initialState = CameraSnapshot(
                yaw = Float.NaN,
                pitch = Float.POSITIVE_INFINITY,
                zoom = Float.NaN,
            ),
        )

        val snapshot = camera.snapshot()
        assertEquals(0f, snapshot.yaw, 0f)
        assertEquals(0f, snapshot.pitch, 0f)
        assertEquals(1f, snapshot.zoom, 0f)
    }

    @Test
    fun `synced snapshot is sanitized including finite range limits`() {
        val camera = SpatialCamera()
        camera.syncSnapshot(
            CameraSnapshot(
                yaw = Float.NEGATIVE_INFINITY,
                pitch = 120f,
                zoom = 0f,
            ),
        )

        val snapshot = camera.snapshot()
        assertEquals(0f, snapshot.yaw, 0f)
        assertEquals(CameraSnapshot.MAX_PITCH_DEGREES, snapshot.pitch)
        assertEquals(CameraSnapshot.MIN_ZOOM, snapshot.zoom)
    }
}
