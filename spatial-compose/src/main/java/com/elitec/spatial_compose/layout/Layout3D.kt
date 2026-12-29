package com.elitec.spatial_compose.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import com.elitec.spatial_compose.core.Vec3Distance
import com.elitec.spatial_compose.modifier.Modifier3D
import com.elitec.spatial_compose.scene.LocalSceneContentScope
import com.elitec.spatial_compose.scene.SceneBuilder
import com.elitec.spatial_compose.scene.SceneContentScope
import com.elitec.spatial_compose.scene.SceneNode
import com.elitec.spatial_units.Distance
import com.elitec.spatial_units.meters

/**
 * A 3D layout composable that arranges its children sequentially along the horizontal **X** axis.
 *
 * @param modifier 3D transform applied to the entire row group (position, rotation, scale).
 * @param spacing The distance between adjacent children.
 * @param verticalAlignment Alignment of children along the vertical (Y) axis.
 * @param depthAlignment Alignment of children along the depth (Z) axis.
 * @param content The 3D elements or nested layouts contained within this row.
 */
@Composable
public fun Row3D(
    modifier: Modifier3D = Modifier3D.Default,
    spacing: Distance = 0f.meters,
    verticalAlignment: Alignment3D = Alignment3D.Center,
    depthAlignment: Alignment3D = Alignment3D.Center,
    content: @Composable () -> Unit,
) {
    val parentScope = LocalSceneContentScope.current
        ?: error("Row3D must be used within a Scene or another 3D layout container.")

    val localBuilder = remember { SceneBuilder() }
    val localScope = remember(localBuilder) { SceneContentScope(localBuilder) }

    CompositionLocalProvider(LocalSceneContentScope provides localScope) {
        content()
    }

    val placedGroup = remember(localBuilder.nodes, modifier, spacing, verticalAlignment, depthAlignment) {
        val rawChildren = localBuilder.nodes.toList()
        if (rawChildren.isEmpty()) {
            SceneNode.Group(emptyList(), modifier)
        } else {
            val positionedChildren = calculateRowLayout(
                children = rawChildren,
                spacingMeters = spacing.meters,
                verticalAlignment = verticalAlignment,
                depthAlignment = depthAlignment,
            )
            SceneNode.Group(positionedChildren, modifier)
        }
    }

    DisposableEffect(placedGroup) {
        parentScope.add(placedGroup)
        onDispose {
            parentScope.remove(placedGroup)
        }
    }
}

/**
 * A 3D layout composable that arranges its children sequentially along the vertical **Y** axis.
 *
 * @param modifier 3D transform applied to the entire column group (position, rotation, scale).
 * @param spacing The distance between adjacent children.
 * @param horizontalAlignment Alignment of children along the horizontal (X) axis.
 * @param depthAlignment Alignment of children along the depth (Z) axis.
 * @param content The 3D elements or nested layouts contained within this column.
 */
@Composable
public fun Column3D(
    modifier: Modifier3D = Modifier3D.Default,
    spacing: Distance = 0f.meters,
    horizontalAlignment: Alignment3D = Alignment3D.Center,
    depthAlignment: Alignment3D = Alignment3D.Center,
    content: @Composable () -> Unit,
) {
    val parentScope = LocalSceneContentScope.current
        ?: error("Column3D must be used within a Scene or another 3D layout container.")

    val localBuilder = remember { SceneBuilder() }
    val localScope = remember(localBuilder) { SceneContentScope(localBuilder) }

    CompositionLocalProvider(LocalSceneContentScope provides localScope) {
        content()
    }

    val placedGroup = remember(localBuilder.nodes, modifier, spacing, horizontalAlignment, depthAlignment) {
        val rawChildren = localBuilder.nodes.toList()
        if (rawChildren.isEmpty()) {
            SceneNode.Group(emptyList(), modifier)
        } else {
            val positionedChildren = calculateColumnLayout(
                children = rawChildren,
                spacingMeters = spacing.meters,
                horizontalAlignment = horizontalAlignment,
                depthAlignment = depthAlignment,
            )
            SceneNode.Group(positionedChildren, modifier)
        }
    }

    DisposableEffect(placedGroup) {
        parentScope.add(placedGroup)
        onDispose {
            parentScope.remove(placedGroup)
        }
    }
}

/**
 * A 3D layout composable that arranges its children sequentially along the depth **Z** axis.
 *
 * @param modifier 3D transform applied to the entire stack group (position, rotation, scale).
 * @param spacing The distance between adjacent children.
 * @param horizontalAlignment Alignment of children along the horizontal (X) axis.
 * @param verticalAlignment Alignment of children along the vertical (Y) axis.
 * @param content The 3D elements or nested layouts contained within this stack.
 */
@Composable
public fun Stack3D(
    modifier: Modifier3D = Modifier3D.Default,
    spacing: Distance = 0f.meters,
    horizontalAlignment: Alignment3D = Alignment3D.Center,
    verticalAlignment: Alignment3D = Alignment3D.Center,
    content: @Composable () -> Unit,
) {
    val parentScope = LocalSceneContentScope.current
        ?: error("Stack3D must be used within a Scene or another 3D layout container.")

    val localBuilder = remember { SceneBuilder() }
    val localScope = remember(localBuilder) { SceneContentScope(localBuilder) }

    CompositionLocalProvider(LocalSceneContentScope provides localScope) {
        content()
    }

    val placedGroup = remember(localBuilder.nodes, modifier, spacing, horizontalAlignment, verticalAlignment) {
        val rawChildren = localBuilder.nodes.toList()
        if (rawChildren.isEmpty()) {
            SceneNode.Group(emptyList(), modifier)
        } else {
            val positionedChildren = calculateStackLayout(
                children = rawChildren,
                spacingMeters = spacing.meters,
                horizontalAlignment = horizontalAlignment,
                verticalAlignment = verticalAlignment,
            )
            SceneNode.Group(positionedChildren, modifier)
        }
    }

    DisposableEffect(placedGroup) {
        parentScope.add(placedGroup)
        onDispose {
            parentScope.remove(placedGroup)
        }
    }
}

/**
 * A 3D layout composable that overlays its children in the same space, aligned to their bounding boxes.
 *
 * @param modifier 3D transform applied to the entire box group (position, rotation, scale).
 * @param horizontalAlignment Alignment of children along the horizontal (X) axis.
 * @param verticalAlignment Alignment of children along the vertical (Y) axis.
 * @param depthAlignment Alignment of children along the depth (Z) axis.
 * @param content The 3D elements or nested layouts contained within this box.
 */
@Composable
public fun Box3D(
    modifier: Modifier3D = Modifier3D.Default,
    horizontalAlignment: Alignment3D = Alignment3D.Center,
    verticalAlignment: Alignment3D = Alignment3D.Center,
    depthAlignment: Alignment3D = Alignment3D.Center,
    content: @Composable () -> Unit,
) {
    val parentScope = LocalSceneContentScope.current
        ?: error("Box3D must be used within a Scene or another 3D layout container.")

    val localBuilder = remember { SceneBuilder() }
    val localScope = remember(localBuilder) { SceneContentScope(localBuilder) }

    CompositionLocalProvider(LocalSceneContentScope provides localScope) {
        content()
    }

    val placedGroup = remember(localBuilder.nodes, modifier, horizontalAlignment, verticalAlignment, depthAlignment) {
        val rawChildren = localBuilder.nodes.toList()
        if (rawChildren.isEmpty()) {
            SceneNode.Group(emptyList(), modifier)
        } else {
            val positionedChildren = calculateBoxLayout(
                children = rawChildren,
                horizontalAlignment = horizontalAlignment,
                verticalAlignment = verticalAlignment,
                depthAlignment = depthAlignment,
            )
            SceneNode.Group(positionedChildren, modifier)
        }
    }

    DisposableEffect(placedGroup) {
        parentScope.add(placedGroup)
        onDispose {
            parentScope.remove(placedGroup)
        }
    }
}

// ── Pure layout placement algorithms ──────────────────────────────────────────

internal fun calculateRowLayout(
    children: List<SceneNode>,
    spacingMeters: Float,
    verticalAlignment: Alignment3D,
    depthAlignment: Alignment3D,
): List<SceneNode> {
    val boundsList = children.map { it.computeBoundingBox() }
    val totalWidth = boundsList.sumOf { it.width.toDouble() }.toFloat() +
        (children.size - 1).coerceAtLeast(0) * spacingMeters
    val maxHeight = boundsList.maxOfOrNull { it.height } ?: 0f
    val maxDepth = boundsList.maxOfOrNull { it.depth } ?: 0f

    val startX = -totalWidth * 0.5f
    var currentX = startX

    return children.mapIndexed { index, child ->
        val box = boundsList[index]
        val posX = currentX + box.width * 0.5f
        currentX += box.width + spacingMeters
        val posY = computeAxisAlignmentOffset(maxHeight, box.height, verticalAlignment)
        val posZ = computeAxisAlignmentOffset(maxDepth, box.depth, depthAlignment)
        child.offset(posX, posY, posZ)
    }
}

internal fun calculateColumnLayout(
    children: List<SceneNode>,
    spacingMeters: Float,
    horizontalAlignment: Alignment3D,
    depthAlignment: Alignment3D,
): List<SceneNode> {
    val boundsList = children.map { it.computeBoundingBox() }
    val totalHeight = boundsList.sumOf { it.height.toDouble() }.toFloat() +
        (children.size - 1).coerceAtLeast(0) * spacingMeters
    val maxWidth = boundsList.maxOfOrNull { it.width } ?: 0f
    val maxDepth = boundsList.maxOfOrNull { it.depth } ?: 0f

    val startY = totalHeight * 0.5f
    var currentY = startY

    return children.mapIndexed { index, child ->
        val box = boundsList[index]
        val posY = currentY - box.height * 0.5f
        currentY -= box.height + spacingMeters
        val posX = computeAxisAlignmentOffset(maxWidth, box.width, horizontalAlignment)
        val posZ = computeAxisAlignmentOffset(maxDepth, box.depth, depthAlignment)
        child.offset(posX, posY, posZ)
    }
}

internal fun calculateStackLayout(
    children: List<SceneNode>,
    spacingMeters: Float,
    horizontalAlignment: Alignment3D,
    verticalAlignment: Alignment3D,
): List<SceneNode> {
    val boundsList = children.map { it.computeBoundingBox() }
    val totalDepth = boundsList.sumOf { it.depth.toDouble() }.toFloat() +
        (children.size - 1).coerceAtLeast(0) * spacingMeters
    val maxWidth = boundsList.maxOfOrNull { it.width } ?: 0f
    val maxHeight = boundsList.maxOfOrNull { it.height } ?: 0f

    val startZ = totalDepth * 0.5f
    var currentZ = startZ

    return children.mapIndexed { index, child ->
        val box = boundsList[index]
        val posZ = currentZ - box.depth * 0.5f
        currentZ -= box.depth + spacingMeters
        val posX = computeAxisAlignmentOffset(maxWidth, box.width, horizontalAlignment)
        val posY = computeAxisAlignmentOffset(maxHeight, box.height, verticalAlignment)
        child.offset(posX, posY, posZ)
    }
}

internal fun calculateBoxLayout(
    children: List<SceneNode>,
    horizontalAlignment: Alignment3D,
    verticalAlignment: Alignment3D,
    depthAlignment: Alignment3D,
): List<SceneNode> {
    val boundsList = children.map { it.computeBoundingBox() }
    val maxWidth = boundsList.maxOfOrNull { it.width } ?: 0f
    val maxHeight = boundsList.maxOfOrNull { it.height } ?: 0f
    val maxDepth = boundsList.maxOfOrNull { it.depth } ?: 0f

    return children.mapIndexed { index, child ->
        val box = boundsList[index]
        val posX = computeAxisAlignmentOffset(maxWidth, box.width, horizontalAlignment)
        val posY = computeAxisAlignmentOffset(maxHeight, box.height, verticalAlignment)
        val posZ = computeAxisAlignmentOffset(maxDepth, box.depth, depthAlignment)
        child.offset(posX, posY, posZ)
    }
}

internal fun computeAxisAlignmentOffset(
    totalSpan: Float,
    childSpan: Float,
    alignment: Alignment3D,
): Float = when (alignment) {
    Alignment3D.Center -> 0f
    Alignment3D.Start -> -0.5f * totalSpan + 0.5f * childSpan
    Alignment3D.End -> 0.5f * totalSpan - 0.5f * childSpan
}

internal fun SceneNode.offset(dx: Float, dy: Float, dz: Float): SceneNode {
    val currentPos = modifier.position
    val newPos = Vec3Distance(
        x = (currentPos.x.meters + dx).meters,
        y = (currentPos.y.meters + dy).meters,
        z = (currentPos.z.meters + dz).meters,
    )
    val newModifier = modifier.position(newPos.x, newPos.y, newPos.z)
    return when (this) {
        is SceneNode.Primitive -> copy(modifier = newModifier)
        is SceneNode.Model -> copy(modifier = newModifier)
        is SceneNode.Group -> copy(modifier = newModifier)
    }
}
