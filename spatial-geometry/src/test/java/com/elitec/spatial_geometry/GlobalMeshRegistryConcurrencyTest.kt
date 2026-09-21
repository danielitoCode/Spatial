package com.elitec.spatial_geometry

import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class GlobalMeshRegistryConcurrencyTest {

    @After
    fun tearDown() {
        GlobalMeshRegistry.clear()
        GlobalMeshRegistry.maxEntries = GlobalMeshRegistry.DEFAULT_MAX_ENTRIES
    }

    @Test
    fun concurrentRegisterAndReadOperateWithoutCorruptionOrDeadlock() {
        val numWriters = 4
        val numReaders = 4
        val iterationsPerThread = 500
        val totalThreads = numWriters + numReaders
        val executor = Executors.newFixedThreadPool(totalThreads)
        val startLatch = CountDownLatch(1)
        val completionLatch = CountDownLatch(totalThreads)
        val errors = AtomicInteger(0)

        // Seed some initial meshes
        for (i in 0 until 10) {
            GlobalMeshRegistry.register("mesh_$i", MeshData.FallbackTriangle)
        }

        // Writer threads simulating async loaders (IO threads)
        for (w in 0 until numWriters) {
            executor.execute {
                try {
                    startLatch.await()
                    for (i in 0 until iterationsPerThread) {
                        val key = "mesh_${(w * iterationsPerThread + i) % 20}"
                        val mesh = if (i % 2 == 0) MeshData.FallbackTriangle else MeshData.ErrorMesh
                        GlobalMeshRegistry.register(key, mesh)
                    }
                } catch (t: Throwable) {
                    errors.incrementAndGet()
                } finally {
                    completionLatch.countDown()
                }
            }
        }

        // Reader threads simulating GL render thread (onDrawFrame)
        for (r in 0 until numReaders) {
            executor.execute {
                try {
                    startLatch.await()
                    for (i in 0 until iterationsPerThread) {
                        val key = "mesh_${i % 20}"
                        val versioned = GlobalMeshRegistry.getVersioned(key)
                        if (versioned != null) {
                            // Verify internal consistency: meshData and version must be valid
                            assertNotNull(versioned.meshData)
                            assertTrue(versioned.version > 0)
                        }
                    }
                } catch (t: Throwable) {
                    errors.incrementAndGet()
                } finally {
                    completionLatch.countDown()
                }
            }
        }

        startLatch.countDown()
        val finished = completionLatch.await(10, TimeUnit.SECONDS)
        executor.shutdown()

        assertTrue("All concurrent worker threads should complete within timeout", finished)
        assertTrue("No exceptions should occur during concurrent registry access", errors.get() == 0)
    }
}
