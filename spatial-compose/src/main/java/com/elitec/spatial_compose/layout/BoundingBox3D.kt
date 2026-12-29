package com.elitec.spatial_compose.layout

import androidx.compose.runtime.Immutable
import com.elitec.spatial_compose.core.Vec3Distance
import com.elitec.spatial_compose.modifier.Modifier3D
import com.elitec.spatial_compose.scene.SceneNode
import com.elitec.spatial_compose.shapes.PrimitiveShape
import com.elitec.spatial_geometry.GlobalMeshRegistry

/**
 * Represents an axis-aligned bounding box (AABB) in 3D space in meters.
 */
@Immutable
public data class BoundingBox3D(
    val minX: Float,
    val minY: Float,
    val minZ: Float,
    val maxX: Float,
    val maxY: Float,
    val maxZ: Float,
) {
    val width: Float get() = (maxX - minX).coerceAtLeast(0f)
    val height: Float get() = (maxY - minY).coerceAtLeast(0f)
    val depth: Float get() = (maxZ - minZ).coerceAtLeast(0f)

    val centerX: Float get() = (minX + maxX) * 0.5f
    val centerY: Float get() = (minY + maxY) * 0.5f
    val centerZ: Float get() = (minZ + maxZ) * 0.5f

    /**
     * Translates this bounding box by the given offsets in meters.
     */
    fun offset(dx: Float, dy: Float, dz: Float): BoundingBox3D = BoundingBox3D(
        minX = minX + dx,
        minY = minY + dy,
        minZ = minZ + dz,
        maxX = maxX + dx,
        maxY = maxY + dy,
        maxZ = maxZ + dz,
    )

    /**
     * Scales this bounding box around its center.
     */
    fun scale(sx: Float, sy: Float, sz: Float): BoundingBox3D {
        val cx = centerX
        val cy = centerY
        val cz = centerZ
        val halfW = width * 0.5f * sx
        val halfH = height * 0.5f * sy
        val halfD = depth * 0.5f * sz
        return BoundingBox3D(
            minX = cx - halfW,
            minY = cy - halfH,
            minZ = cz - halfD,
            maxX = cx + halfW,
            maxY = cy + halfH,
            maxZ = cz + halfD,
        )
    }

    /**
     * Combines this bounding box with another, producing an enclosing AABB.
     */
    fun union(other: BoundingBox3D): BoundingBox3D = BoundingBox3D(
        minX = minOf(minX, other.minX),
        minY = minOf(minY, other.minY),
        minZ = minOf(minZ, other.minZ),
        maxX = maxOf(maxX, other.maxX),
        maxY = maxOf(maxY, other.maxY),
        maxZ = maxOf(maxZ, other.maxZ),
    )

    public companion object {
        val Zero: BoundingBox3D = BoundingBox3D(0f, 0f, 0f, 0f, 0f, 0f)

        fun unitCube(): BoundingBox3D = BoundingBox3D(-0.5f, -0.5f, -0.5f, 0.5f, 0.5f, 0.5f)
        fun unitPlane(): BoundingBox3D = BoundingBox3D(-0.5f, 0f, -0.5f, 0.5f, 0f, 0.5f)
    }
}

/**
 * Computes the axis-aligned bounding box of a [SceneNode], taking its size, scale, and local position into account.
 */
internal fun SceneNode.computeBoundingBox(): BoundingBox3D {
    val baseBounds = when (this) {
        is SceneNode.Primitive -> when (shape) {
            PrimitiveShape.Cube,
            PrimitiveShape.Sphere,
            PrimitiveShape.Cylinder -> BoundingBox3D.unitCube()
            PrimitiveShape.Plane -> BoundingBox3D.unitPlane()
        }
        is SceneNode.Model -> {
            val mesh = GlobalMeshRegistry.get(meshId)
            val bounds = mesh?.computeBounds()
            if (bounds != null) {
                BoundingBox3D(
                    minX = bounds.minX,
                    minY = bounds.minY,
                    minZ = bounds.minZ,
                    maxX = bounds.maxX,
                    maxY = bounds.maxY,
                    maxZ = bounds.maxZ,
                )
            } else {
                BoundingBox3D.unitCube()
            }
        }
        is SceneNode.Group -> {
            if (children.isEmpty()) {
                BoundingBox3D.Zero
            } else {
                children.map { it.computeBoundingBox() }.reduce { acc, box -> acc.union(box) }
            }
        }
    }

    // Apply modifier sizing / scaling
    val resolvedSize = modifier.size ?: modifier.scale
    val scaledBounds = baseBounds.scale(
        sx = resolvedSize.x.meters,
        sy = resolvedSize.y.meters,
        sz = resolvedSize.z.meters,
    )

    // Apply modifier position offset
    return scaledBounds.offset(
        dx = modifier.position.x.meters,
        dy = modifier.position.y.meters,
        dz = modifier.position.z.meters,
    )
}
