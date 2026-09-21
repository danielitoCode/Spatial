package com.elitec.spatial_compose

import com.elitec.spatial_compose.scene.SceneNode
import com.elitec.spatial_compose.scene.toRenderableNode
import com.elitec.spatial_core.scene.RenderableNode
import com.elitec.spatial_geometry.GlobalMeshRegistry
import com.elitec.spatial_geometry.MeshData
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ModelLoadingLifecycleTest {

    @After
    fun tearDown() {
        GlobalMeshRegistry.clear()
    }

    @Test
    fun `model resource registration lifecycle maps cleanly to renderer registry`() {
        // Given
        val meshId = "raw:test_lifecycle_model"
        val mockMesh = MeshData.FallbackTriangle

        // When: Register model in GlobalMeshRegistry (Simulating rememberModel completing its IO stream)
        GlobalMeshRegistry.register(meshId, mockMesh)

        // Then: Verify it is instantly retrievable and stored successfully
        val registeredMesh = GlobalMeshRegistry.get(meshId)
        assertNotNull("Mesh data should be retrievable from GlobalMeshRegistry", registeredMesh)
        assertEquals(mockMesh.vertexCount, registeredMesh?.vertexCount)

        // When: Creating a SceneNode.Model
        val node = SceneNode.Model(meshId = meshId)
        val renderableNode: RenderableNode = node.toRenderableNode()

        // Then: Parity between Compose node definition and low-level renderer contract is retained
        assertEquals(meshId, renderableNode.meshId)
    }
}
