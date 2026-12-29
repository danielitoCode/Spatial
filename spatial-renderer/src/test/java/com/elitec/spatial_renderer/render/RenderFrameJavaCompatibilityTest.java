package com.elitec.spatial_renderer.render;

import static org.junit.Assert.assertTrue;

import com.elitec.spatial_core.camera.CameraSnapshot;
import com.elitec.spatial_core.render.Color4;
import java.util.Collections;
import org.junit.Test;

public class RenderFrameJavaCompatibilityTest {
    @Test
    public void preservesLegacyFiveArgumentConstructorForJava() {
        RenderFrame frame = new RenderFrame(
            10L,
            Collections.emptyList(),
            Collections.emptyList(),
            new CameraSnapshot(),
            new Color4(0f, 0f, 0f, 0f)
        );

        assertTrue(frame.getLights().isEmpty());
    }
}
