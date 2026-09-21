package com.elitec.spatial_geometry

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GltfPipelineIntegrationTest {

    @After
    fun tearDown() {
        GlobalMeshRegistry.clear()
        GlobalMeshRegistry.maxEntries = GlobalMeshRegistry.DEFAULT_MAX_ENTRIES
    }

    @Test
    fun realSampleModelGlbLoadsNormalizesAndRegistersSuccessfully() {
        val stream = javaClass.getResourceAsStream("/sample_model.glb")
            ?: javaClass.classLoader?.getResourceAsStream("sample_model.glb")
        assertNotNull("sample_model.glb must be available in test resources", stream)

        val rawMesh = stream!!.use { GltfBinaryParser.parse(it) }

        assertTrue("Raw mesh must contain vertices", rawMesh.vertexCount > 0)
        assertTrue("Raw mesh must contain indices", rawMesh.indexCount > 0)

        // Normalize bounds to unit box (mirroring rememberModel behavior)
        val normalized = rawMesh.normalizedToUnitBounds()
        val bounds = normalized.computeBounds()
        assertNotNull("Normalized mesh bounds must be present", bounds)

        val maxExtent = maxOf(bounds!!.extentX, bounds.extentY, bounds.extentZ)
        assertTrue("Normalized mesh extent should be approximately 1.0 (<= 1.5)", maxExtent <= 1.5f)
        assertTrue("Normalized mesh extent must be finite", maxExtent.isFinite())

        // Register into GlobalMeshRegistry
        val modelId = "raw:sample_model_test"
        GlobalMeshRegistry.register(modelId, normalized)

        val retrieved = GlobalMeshRegistry.get(modelId)
        assertNotNull("Model must be retrievable from GlobalMeshRegistry", retrieved)
        assertEquals(normalized.vertexCount, retrieved?.vertexCount)
        assertEquals(normalized.indexCount, retrieved?.indexCount)

        // Validate versioning
        val versioned = GlobalMeshRegistry.getVersioned(modelId)
        assertNotNull(versioned)
        assertEquals(1L, versioned?.version)
    }
}
