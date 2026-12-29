package com.elitec.spatial_core.scene

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LightDataTest {
    @Test
    fun `accepts finite nonzero direction and nonnegative linear values including HDR color`() {
        val light = LightData(
            dirX = 2f,
            dirY = -3f,
            dirZ = 1f,
            intensity = 4f,
            r = 1.5f,
            g = 0.5f,
            b = 0f,
        )

        assertEquals(2f, light.dirX, 0f)
        assertEquals(-3f, light.dirY, 0f)
        assertEquals(4f, light.intensity, 0f)
        assertEquals(1.5f, light.r, 0f)
    }

    @Test
    fun `defaults remain a valid downward white directional light`() {
        val light = LightData()

        assertEquals(0f, light.dirX, 0f)
        assertEquals(-1f, light.dirY, 0f)
        assertEquals(0f, light.dirZ, 0f)
        assertEquals(1f, light.intensity, 0f)
        assertEquals(1f, light.r, 0f)
        assertEquals(1f, light.g, 0f)
        assertEquals(1f, light.b, 0f)
    }

    @Test
    fun `rejects zero direction`() {
        assertInvalid { LightData(dirX = 0f, dirY = 0f, dirZ = 0f) }
    }

    @Test
    fun `rejects nonfinite direction components`() {
        assertInvalid { LightData(dirX = Float.NaN) }
        assertInvalid { LightData(dirY = Float.POSITIVE_INFINITY) }
        assertInvalid { LightData(dirZ = Float.NEGATIVE_INFINITY) }
    }

    @Test
    fun `rejects nonfinite or negative intensity`() {
        assertInvalid { LightData(intensity = Float.NaN) }
        assertInvalid { LightData(intensity = Float.POSITIVE_INFINITY) }
        assertInvalid { LightData(intensity = -0.01f) }
    }

    @Test
    fun `rejects nonfinite or negative RGB components`() {
        assertInvalid { LightData(r = Float.NaN) }
        assertInvalid { LightData(g = Float.POSITIVE_INFINITY) }
        assertInvalid { LightData(b = -0.01f) }
    }

    private fun assertInvalid(block: () -> Unit) {
        var rejected = false
        try {
            block()
        } catch (_: IllegalArgumentException) {
            rejected = true
        }
        assertTrue("Expected invalid LightData to be rejected", rejected)
    }
}
