package com.elitec.spatial_compose

import com.elitec.spatial_compose.layout.Alignment3D
import com.elitec.spatial_compose.layout.BoundingBox3D
import com.elitec.spatial_compose.layout.calculateBoxLayout
import com.elitec.spatial_compose.layout.calculateColumnLayout
import com.elitec.spatial_compose.layout.calculateRowLayout
import com.elitec.spatial_compose.layout.calculateStackLayout
import com.elitec.spatial_compose.layout.computeBoundingBox
import com.elitec.spatial_compose.modifier.Modifier3D
import com.elitec.spatial_compose.scene.SceneNode
import com.elitec.spatial_compose.scene.flattenToRenderableNodes
import com.elitec.spatial_compose.shapes.PrimitiveShape
import com.elitec.spatial_units.deg
import com.elitec.spatial_units.meters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Layout3DTest {

    @Test
    fun `cube bounding box computes exact unit dimensions`() {
        val cubeNode = SceneNode.Primitive(shape = PrimitiveShape.Cube)
        val bounds = cubeNode.computeBoundingBox()

        assertEquals(1f, bounds.width, 1e-5f)
        assertEquals(1f, bounds.height, 1e-5f)
        assertEquals(1f, bounds.depth, 1e-5f)
        assertEquals(0f, bounds.centerX, 1e-5f)
        assertEquals(0f, bounds.centerY, 1e-5f)
        assertEquals(0f, bounds.centerZ, 1e-5f)
    }

    @Test
    fun `cylinder bounding box computes exact unit dimensions`() {
        val cylinderNode = SceneNode.Primitive(shape = PrimitiveShape.Cylinder)
        val bounds = cylinderNode.computeBoundingBox()

        assertEquals(1f, bounds.width, 1e-5f)
        assertEquals(1f, bounds.height, 1e-5f)
        assertEquals(1f, bounds.depth, 1e-5f)
    }

    @Test
    fun `plane bounding box computes zero height`() {
        val planeNode = SceneNode.Primitive(shape = PrimitiveShape.Plane)
        val bounds = planeNode.computeBoundingBox()

        assertEquals(1f, bounds.width, 1e-5f)
        assertEquals(0f, bounds.height, 1e-5f)
        assertEquals(1f, bounds.depth, 1e-5f)
    }

    @Test
    fun `modifier size scales bounding box proportionally`() {
        val node = SceneNode.Primitive(
            shape = PrimitiveShape.Cube,
            modifier = Modifier3D.Default.size(2f.meters, 3f.meters, 4f.meters),
        )
        val bounds = node.computeBoundingBox()

        assertEquals(2f, bounds.width, 1e-5f)
        assertEquals(3f, bounds.height, 1e-5f)
        assertEquals(4f, bounds.depth, 1e-5f)
    }

    @Test
    fun `modifier position offsets bounding box`() {
        val node = SceneNode.Primitive(
            shape = PrimitiveShape.Cube,
            modifier = Modifier3D.Default.position(5f.meters, (-2f).meters, 10f.meters),
        )
        val bounds = node.computeBoundingBox()

        assertEquals(5f, bounds.centerX, 1e-5f)
        assertEquals(-2f, bounds.centerY, 1e-5f)
        assertEquals(10f, bounds.centerZ, 1e-5f)
    }

    @Test
    fun `row layout arranges children sequentially along X with spacing`() {
        val child1 = SceneNode.Primitive(shape = PrimitiveShape.Cube, modifier = Modifier3D.Default.size(1f.meters))
        val child2 = SceneNode.Primitive(shape = PrimitiveShape.Cube, modifier = Modifier3D.Default.size(1f.meters))

        val positioned = calculateRowLayout(
            children = listOf(child1, child2),
            spacingMeters = 0.5f,
            verticalAlignment = Alignment3D.Center,
            depthAlignment = Alignment3D.Center,
        )

        assertEquals(2, positioned.size)
        // Total width = 1 + 1 + 0.5 = 2.5m. startX = -1.25.
        // child1 center = -1.25 + 0.5 = -0.75m.
        // child2 center = -0.75 + 0.5 + 0.5 + 0.5 = +0.75m.
        assertEquals(-0.75f, positioned[0].modifier.position.x.meters, 1e-5f)
        assertEquals(0.75f, positioned[1].modifier.position.x.meters, 1e-5f)
        assertEquals(0f, positioned[0].modifier.position.y.meters, 1e-5f)
        assertEquals(0f, positioned[1].modifier.position.y.meters, 1e-5f)
    }

    @Test
    fun `row layout respects vertical alignment`() {
        val tallChild = SceneNode.Primitive(shape = PrimitiveShape.Cube, modifier = Modifier3D.Default.size(1f.meters, 4f.meters, 1f.meters))
        val shortChild = SceneNode.Primitive(shape = PrimitiveShape.Cube, modifier = Modifier3D.Default.size(1f.meters, 2f.meters, 1f.meters))

        // Start (Bottom) alignment: shortChild should be at -0.5 * 4 + 0.5 * 2 = -1.0
        val alignedStart = calculateRowLayout(
            children = listOf(tallChild, shortChild),
            spacingMeters = 0f,
            verticalAlignment = Alignment3D.Start,
            depthAlignment = Alignment3D.Center,
        )
        assertEquals(-1.0f, alignedStart[1].modifier.position.y.meters, 1e-5f)

        // End (Top) alignment: shortChild should be at 0.5 * 4 - 0.5 * 2 = +1.0
        val alignedEnd = calculateRowLayout(
            children = listOf(tallChild, shortChild),
            spacingMeters = 0f,
            verticalAlignment = Alignment3D.End,
            depthAlignment = Alignment3D.Center,
        )
        assertEquals(1.0f, alignedEnd[1].modifier.position.y.meters, 1e-5f)
    }

    @Test
    fun `column layout arranges children sequentially along Y with spacing`() {
        val child1 = SceneNode.Primitive(shape = PrimitiveShape.Cube, modifier = Modifier3D.Default.size(1f.meters))
        val child2 = SceneNode.Primitive(shape = PrimitiveShape.Cube, modifier = Modifier3D.Default.size(1f.meters))

        val positioned = calculateColumnLayout(
            children = listOf(child1, child2),
            spacingMeters = 0.5f,
            horizontalAlignment = Alignment3D.Center,
            depthAlignment = Alignment3D.Center,
        )

        assertEquals(2, positioned.size)
        // Total height = 2.5m. startY = +1.25m.
        // child1 is top (+0.75m), child2 is bottom (-0.75m)
        assertEquals(0.75f, positioned[0].modifier.position.y.meters, 1e-5f)
        assertEquals(-0.75f, positioned[1].modifier.position.y.meters, 1e-5f)
        assertEquals(0f, positioned[0].modifier.position.x.meters, 1e-5f)
        assertEquals(0f, positioned[1].modifier.position.x.meters, 1e-5f)
    }

    @Test
    fun `stack layout arranges children sequentially along Z with spacing`() {
        val child1 = SceneNode.Primitive(shape = PrimitiveShape.Cube, modifier = Modifier3D.Default.size(1f.meters))
        val child2 = SceneNode.Primitive(shape = PrimitiveShape.Cube, modifier = Modifier3D.Default.size(1f.meters))

        val positioned = calculateStackLayout(
            children = listOf(child1, child2),
            spacingMeters = 1.0f,
            horizontalAlignment = Alignment3D.Center,
            verticalAlignment = Alignment3D.Center,
        )

        assertEquals(2, positioned.size)
        // Total depth = 1 + 1 + 1 = 3m. startZ = +1.5m.
        // child1 center = 1.5 - 0.5 = +1.0m
        // child2 center = 1.0 - 0.5 - 1.0 - 0.5 = -1.0m
        assertEquals(1.0f, positioned[0].modifier.position.z.meters, 1e-5f)
        assertEquals(-1.0f, positioned[1].modifier.position.z.meters, 1e-5f)
    }

    @Test
    fun `box layout centers and overlays children`() {
        val bigCube = SceneNode.Primitive(shape = PrimitiveShape.Cube, modifier = Modifier3D.Default.size(4f.meters))
        val smallSphere = SceneNode.Primitive(shape = PrimitiveShape.Sphere, modifier = Modifier3D.Default.size(1f.meters))

        val positioned = calculateBoxLayout(
            children = listOf(bigCube, smallSphere),
            horizontalAlignment = Alignment3D.Center,
            verticalAlignment = Alignment3D.Center,
            depthAlignment = Alignment3D.Center,
        )

        assertEquals(2, positioned.size)
        assertEquals(0f, positioned[0].modifier.position.x.meters, 1e-5f)
        assertEquals(0f, positioned[1].modifier.position.x.meters, 1e-5f)
        assertEquals(0f, positioned[0].modifier.position.y.meters, 1e-5f)
        assertEquals(0f, positioned[1].modifier.position.y.meters, 1e-5f)
        assertEquals(0f, positioned[0].modifier.position.z.meters, 1e-5f)
        assertEquals(0f, positioned[1].modifier.position.z.meters, 1e-5f)
    }

    @Test
    fun `group node flattens recursively and applies container transform to children`() {
        val child1 = SceneNode.Primitive(
            shape = PrimitiveShape.Cube,
            modifier = Modifier3D.Default.position((-1f).meters, 0f.meters, 0f.meters),
        )
        val child2 = SceneNode.Primitive(
            shape = PrimitiveShape.Sphere,
            modifier = Modifier3D.Default.position(1f.meters, 0f.meters, 0f.meters),
        )

        // Group container translated by (0, 5, -10)
        val group = SceneNode.Group(
            children = listOf(child1, child2),
            modifier = Modifier3D.Default.position(0f.meters, 5f.meters, (-10f).meters),
        )

        val renderables = group.flattenToRenderableNodes()
        assertEquals(2, renderables.size)

        // Child1 world position: (-1, 5, -10)
        // Matrix elements 12, 13, 14 are tx, ty, tz
        assertEquals(-1f, renderables[0].modelMatrix[12], 1e-5f)
        assertEquals(5f, renderables[0].modelMatrix[13], 1e-5f)
        assertEquals(-10f, renderables[0].modelMatrix[14], 1e-5f)

        // Child2 world position: (1, 5, -10)
        assertEquals(1f, renderables[1].modelMatrix[12], 1e-5f)
        assertEquals(5f, renderables[1].modelMatrix[13], 1e-5f)
        assertEquals(-10f, renderables[1].modelMatrix[14], 1e-5f)
    }

    @Test
    fun `nested groups flatten all descendant renderables`() {
        val innerCube = SceneNode.Primitive(shape = PrimitiveShape.Cube)
        val innerGroup = SceneNode.Group(
            children = listOf(innerCube),
            modifier = Modifier3D.Default.position(0f.meters, 2f.meters, 0f.meters),
        )
        val outerSphere = SceneNode.Primitive(shape = PrimitiveShape.Sphere)
        val outerGroup = SceneNode.Group(
            children = listOf(innerGroup, outerSphere),
            modifier = Modifier3D.Default.position(3f.meters, 0f.meters, 0f.meters),
        )

        val renderables = outerGroup.flattenToRenderableNodes()
        assertEquals(2, renderables.size)

        // innerCube has total translation (3, 2, 0)
        assertEquals(3f, renderables[0].modelMatrix[12], 1e-5f)
        assertEquals(2f, renderables[0].modelMatrix[13], 1e-5f)

        // outerSphere has total translation (3, 0, 0)
        assertEquals(3f, renderables[1].modelMatrix[12], 1e-5f)
        assertEquals(0f, renderables[1].modelMatrix[13], 1e-5f)
    }
}
