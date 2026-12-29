package com.elitec.spatial_core.camera

import org.junit.Assert.assertEquals
import org.junit.Test

class CameraSnapshotTest {
    @Test
    fun `sanitized snapshot replaces nonfinite values with stable defaults`() {
        val snapshot = CameraSnapshot(
            yaw = Float.NaN,
            pitch = Float.POSITIVE_INFINITY,
            zoom = Float.NEGATIVE_INFINITY,
            version = 12L,
            source = CameraUpdateSource.Remote,
        ).sanitized()

        assertEquals(0f, snapshot.yaw, 0f)
        assertEquals(0f, snapshot.pitch, 0f)
        assertEquals(1f, snapshot.zoom, 0f)
        assertEquals(12L, snapshot.version)
        assertEquals(CameraUpdateSource.Remote, snapshot.source)
    }

    @Test
    fun `sanitized snapshot clamps pitch and zoom without wrapping finite yaw`() {
        val snapshot = CameraSnapshot(
            yaw = 725f,
            pitch = -120f,
            zoom = 12f,
        ).sanitized()

        assertEquals(725f, snapshot.yaw, 0f)
        assertEquals(CameraSnapshot.MIN_PITCH_DEGREES, snapshot.pitch)
        assertEquals(CameraSnapshot.MAX_ZOOM, snapshot.zoom)
    }

    @Test
    fun `sanitized snapshot preserves valid values`() {
        val original = CameraSnapshot(yaw = -42f, pitch = 20f, zoom = 1.5f)
        assertEquals(original, original.sanitized())
    }
}
