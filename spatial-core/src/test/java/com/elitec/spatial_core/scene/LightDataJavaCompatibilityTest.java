package com.elitec.spatial_core.scene;

import static org.junit.Assert.assertEquals;

import com.elitec.spatial_core.camera.CameraSnapshot;
import com.elitec.spatial_core.camera.CameraUpdateSource;
import org.junit.Test;

public class LightDataJavaCompatibilityTest {
    @Test
    public void preservesSevenArgumentLightDataConstructor() {
        LightData light = new LightData(0f, -1f, 0f, 2f, 1f, 0.8f, 0.6f);

        assertEquals(-1f, light.getDirY(), 0f);
        assertEquals(2f, light.getIntensity(), 0f);
        assertEquals(0.8f, light.getG(), 0f);
    }

    @Test
    public void preservesFiveArgumentCameraSnapshotConstructor() {
        CameraSnapshot snapshot = new CameraSnapshot(
            45f, -10f, 1.5f, 7L, CameraUpdateSource.Gesture
        );

        assertEquals(45f, snapshot.getYaw(), 0f);
        assertEquals(-10f, snapshot.getPitch(), 0f);
        assertEquals(7L, snapshot.getVersion());
    }

    @Test
    public void exposesDefaultConstructorsToJava() {
        assertEquals(1f, new LightData().getIntensity(), 0f);
        assertEquals(1f, new CameraSnapshot().getZoom(), 0f);
    }
}
