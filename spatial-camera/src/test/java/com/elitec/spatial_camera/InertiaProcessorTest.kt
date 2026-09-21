package com.elitec.spatial_camera

import com.elitec.spatial_camera.camera.CameraDelta
import com.elitec.spatial_camera.inertia.InertiaProcessor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class InertiaProcessorTest {

    @Test
    fun `inertia processor feeds and decays delta values smoothly until threshold`() {
        // Given
        val processor = InertiaProcessor(dampingFactor = 0.5f, stopThreshold = 0.1f)
        val initialDelta = CameraDelta(deltaYaw = 2.0f, deltaPitch = 0.0f, zoomScaleDelta = 1.0f)

        // When
        processor.feedDelta(initialDelta)
        val step1 = processor.computeDecayStep()

        // Then: Multiplied by damping factor 0.5f
        assertNotNull(step1)
        assertEquals(1.0f, step1!!.deltaYaw, 1e-5f)

        // When: Next decay step drops to 0.5f * 1.0f = 0.5f
        val step2 = processor.computeDecayStep()
        assertNotNull(step2)
        assertEquals(0.5f, step2!!.deltaYaw, 1e-5f)

        // When: 0.5f * 0.5f = 0.25f
        val step3 = processor.computeDecayStep()
        assertNotNull(step3)
        assertEquals(0.25f, step3!!.deltaYaw, 1e-5f)

        // When: 0.25f * 0.5f = 0.125f
        val step4 = processor.computeDecayStep()
        assertNotNull(step4)

        // When: 0.125f * 0.5f = 0.0625f (below stopThreshold 0.1f)
        val step5 = processor.computeDecayStep()
        assertNull("Processor should return null once decay energy is fully depleted", step5)
    }

    @Test
    fun `reset clears accumulated velocities instantly`() {
        val processor = InertiaProcessor()
        processor.feedDelta(CameraDelta(deltaYaw = 10f, deltaPitch = 5f))
        
        processor.reset()
        
        assertNull(processor.computeDecayStep())
    }
}
