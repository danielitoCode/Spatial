# Core 1 Milestone Checklist: Foundation & Declarative API

This checklist defines the "Definition of Done" for the **Spatial Core 1** milestone. The goal of Core 1 is to provide a stable, declarative 3D engine foundation for Android using Jetpack Compose.

---

## 🏗️ 1. Declarative API (Compose Layer)
- [x] **Custom Color Support in Primitives**: Fix `SceneNode.toRenderableNode` to respect `Modifier3D.color()` in `Element.Cube`, `Element.Sphere`, and `Element.Plane`.
- [x] **Modifier3D Parity**: Ensure `position`, `rotation`, `scale`, and `size` work identically for both Primitives and Models.
- [x] **State Reactivity**: Verify that changes in `CameraState` (yaw, pitch, zoom) trigger recomposition and re-render without frame drops.
- [x] **Model Loading API**: Finalize `ModelResource.fromRawResource` and ensure it handles lifecycle (loading/unloading) correctly within `Scene`.

## 📸 2. Camera & Interaction
- [x] **Orbital Camera Damping**: Fine-tune inertia and damping factors for a "cinematic" feel.
- [x] **Zoom Clamping**: Verify zoom limits are strictly enforced at the `CameraState` level.
- [x] **Gesture Conflict Resolution**: Ensure `Scene` gestures don't conflict with parent Compose scrollables (e.g., inside a `Column` or `Pager`).
- [x] **Jump vs Animate**: Ensure `jumpTo` is truly instantaneous and `animateTo` follows the `MotionSpec` correctly.

## 🎨 3. Rendering Engine (OpenGL ES 3.0)
- [x] **Flat Color Shader Optimization**: Ensure the fragment shader is as lightweight as possible for Core 1.
- [x] **Mesh Registry Stability**: Verify that `GlobalMeshRegistry` prevents duplicate uploads of the same model/primitive.
- [x] **Background Color**: Support transparent and custom background colors for the `Scene`.
- [x] **Cleanup Strategy**: Ensure GL buffers are properly released when the `Scene` composable is disposed.

## 🧪 4. Testing & Verification
- [x] **Contract Tests**: 100% coverage of public API signatures in `ScenePublicApiContractTest`.
- [x] **Math Validation**: Ensure `Mat4` transformations match standard OpenGL expectations (Right-handed system).
- [x] **Performance Baseline**: Maintain stable 60 FPS on mid-range devices with at least 10 primitives in scene.
- [x] **Error Handling**: Graceful failure (log + empty render) when a glTF model fails to parse.

## 📖 5. Documentation & Sample
- [ ] **API Reference**: KDoc for all public classes in `spatial-compose` and `spatial-units`.
- [x] **Playground Update**: Update `PlaygroundScreen` to demonstrate custom colors on primitives.
- [ ] **Quick Start Guide**: Update `README.md` with the finalized Core 1 API usage.

---
*Status: 🛠️ In Progress*
*Last Updated: 2026-12-29*
