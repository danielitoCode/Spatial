package com.elitec.spatial_compose.scene

import com.elitec.spatial_compose.modifier.identityMatrix
import com.elitec.spatial_compose.modifier.multiply
import com.elitec.spatial_compose.modifier.toModelMatrix
import com.elitec.spatial_compose.shapes.defaultMaterial
import com.elitec.spatial_core.scene.MaterialData
import com.elitec.spatial_core.scene.RenderableNode
import com.elitec.spatial_geometry.GlobalMeshRegistry

internal fun SceneNode.toRenderableNode(): RenderableNode = when (this) {
    is SceneNode.Primitive -> RenderableNode(
        meshId = shape.name,
        modelMatrix = modifier.toModelMatrix(),
        material = modifier.material?.toMaterialData() ?: shape.defaultMaterial(),
    )
    is SceneNode.Model -> {
        val registryMaterial = GlobalMeshRegistry.get(meshId)?.material
        RenderableNode(
            meshId = meshId,
            modelMatrix = modifier.toModelMatrix(),
            material = modifier.material?.toMaterialData() 
                ?: registryMaterial 
                ?: MaterialData(r = 1f, g = 1f, b = 1f, a = 1f),
        )
    }
    is SceneNode.Group -> {
        children.firstOrNull()?.toRenderableNode()
            ?: RenderableNode(meshId = "Cube", modelMatrix = modifier.toModelMatrix())
    }
}

/**
 * Recursively flattens a [SceneNode] hierarchy into a flat list of [RenderableNode]s,
 * accumulating parent transform matrices down the tree (M_world = M_parent * M_node).
 */
internal fun SceneNode.flattenToRenderableNodes(
    parentMatrix: FloatArray = identityMatrix(),
): List<RenderableNode> {
    val worldMatrix = parentMatrix.multiply(modifier.toModelMatrix())
    return when (this) {
        is SceneNode.Primitive -> listOf(
            RenderableNode(
                meshId = shape.name,
                modelMatrix = worldMatrix,
                material = modifier.material?.toMaterialData() ?: shape.defaultMaterial(),
            )
        )
        is SceneNode.Model -> {
            val registryMaterial = GlobalMeshRegistry.get(meshId)?.material
            listOf(
                RenderableNode(
                    meshId = meshId,
                    modelMatrix = worldMatrix,
                    material = modifier.material?.toMaterialData()
                        ?: registryMaterial
                        ?: MaterialData(r = 1f, g = 1f, b = 1f, a = 1f),
                )
            )
        }
        is SceneNode.Group -> {
            children.flatMap { it.flattenToRenderableNodes(worldMatrix) }
        }
    }
}
