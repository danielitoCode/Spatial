# Core 2 Milestone Checklist: Lighting, Materials & Textures

This checklist defines the "Definition of Done" for the **Spatial Core 2** milestone. The goal of Core 2 is to move away from flat-color rendering by introducing basic real-time lighting, texture mapping, and enhanced PBR material evaluation within the OpenGL ES 3.0 pipeline.

---

## 💡 1. Real-Time Lighting System
- [ ] **Light Pipeline Data Transport**: Transport `LightData` contracts from the Compose `Scene` layer down into the low-level `RenderFrame` payload.
- [ ] **Ambient & Directional Light Shaders**: Upgrade the Vertex/Fragment shaders to evaluate a base Ambient term combined with a single global Directional Light source (Lambertian or basic Phong shading).
- [ ] **Normal Matrix Vector Transformations**: Compute and upload the proper inverse-transpose `NormalMatrix` for every node to guarantee correct lighting directions under non-uniform scaling.
- [ ] **Multi-Light Architecture Support**: Structure the engine to accept a list of multiple light nodes (e.g., Point lights) for future pipeline expansion.

## 🎨 2. Enhanced PBR Materials
- [ ] **Metallic & Roughness Shader Binding**: Integrate public `PbrMaterial` values (`metallicFactor` and `roughnessFactor`) into shader uniform bindings.
- [ ] **Specular Highlight Evaluation**: Upgrade shading calculations to support specular reflections based on camera viewpoint and surface roughness.
- [ ] **Material Fallbacks**: Ensure unlit objects or models without specific PBR parameters degrade gracefully into solid diffuse-only representations.

## 🗺️ 3. Texture Mapping
- [ ] **Texture Resource API**: Design a public `TextureResource` model (similar to `ModelResource`) to reference drawables, assets, or bitmap buffers.
- [ ] **Texture Buffering & JIT Upload**: Wire up loading mechanisms to bind standard Android images into active OpenGL 2D Texture Units (`GL_TEXTURE0`).
- [ ] **UV Coordinate Shader Integration**: Enable `TexCoordAttributeLocation` attribute streaming and sample textures within the Fragment shader using model UV mapping.

## 🧪 4. Testing & Performance
- [ ] **Lighting Contract Sanity Tests**: Unit tests confirming lighting intensity, color vectors, and normalization contracts remain stable under different transformation scales.
- [ ] **Texture Registry Leak Prevention**: Verify that texture memory is properly released when texture nodes leave the composition scope (`onDispose`).
- [ ] **60 FPS Performance Target**: Profile the upgraded lighting/texture pipeline to maintain 60 FPS on mid-range devices with at least 5 lit/textured primitives.

---
*Status: ⏳ Planned*
*Last Updated: 2026-07-09*
