# Core 2 Milestone Checklist: Lighting, Materials & Textures

This checklist defines the work breakdown and Definition of Done for **Spatial Core 2**. Core 2 evolves the flat-color renderer into a real-time 3D rendering pipeline with lighting, PBR materials, and textures while preserving OpenGL ES 3.0 compatibility and existing Core 1 behavior.

Each objective must be implemented, tested, documented, and validated before being marked complete. A code change alone does not close an objective.

---

## 🧱 1. CORE2.0 — Contracts & Render Pipeline

**Goal:** Establish stable data contracts and transport scene state from Compose to the OpenGL renderer without implementing the lighting or material evaluation of later phases.

- [ ] **Complete `RenderFrame`**: Include all frame inputs required by Core 2, including light data, with safe defaults and immutable frame snapshots.
- [ ] **Transport lights from Compose to GL**: Propagate the scene's light collection through `SceneRenderHost`, runtime, `RenderFrame`, and renderer boundary. Preserve queued-frame and lifecycle behavior.
- [ ] **Define uniform contracts**: Establish typed, documented contracts for shader uniforms and attribute locations, including names, types, ownership, and update frequency. Avoid scattering raw uniform names across rendering code.
- [ ] **Define coordinate spaces**: Document world, view, clip, and tangent spaces; define vector direction conventions, handedness, units, and transformation responsibilities for positions, directions, and normals.
- [ ] **Establish backward compatibility**: Preserve existing `Scene`, `RenderFrame`, `SpatialMaterial`, and renderer consumers through compatible defaults or adapters. Existing flat-color scenes must continue rendering unchanged.
- [ ] **Define and validate `LightData`**: Document world-space ray direction convention, finite non-zero direction, linear non-negative intensity/RGB, and HDR color support.
- [ ] **Sanitize `CameraSnapshot`**: Replace non-finite yaw/pitch/zoom with stable defaults; clamp pitch and zoom; preserve finite yaw semantics.
- [ ] **Verify source and binary-facing compatibility**: Test Kotlin and Java constructors, defaults, and legacy positional `RenderFrame` calls.

**Acceptance criteria**
- Frame data reaches renderer boundary without loss or mutation across queued and immediate frame paths.
- Public and internal contracts have KDoc or equivalent documentation, including coordinate-space conventions.
- Existing callers compile without mandatory new arguments.
- Contract and runtime tests cover defaults, forwarding, and compatibility.
- No lighting, PBR, or texture behavior is falsely claimed as implemented in this phase.

## 💡 2. CORE2.1 — Basic Lighting

**Goal:** Implement first correct per-fragment lighting path using ambient and one directional light.

- [ ] **Ambient light**: Add ambient contribution with defined color/intensity semantics and stable defaults.
- [ ] **Directional light**: Add directional-light shader inputs and documented direction convention.
- [ ] **Lambertian shading**: Evaluate diffuse contribution using normalized surface normal and light direction; clamp invalid/negative contribution.
- [ ] **Normal Matrix**: Compute inverse-transpose model-view normal matrix and upload it per rendered node.
- [ ] **Non-uniform scale tests**: Verify normals and lighting under non-uniform scaling, rotations, and representative transforms.

**Acceptance criteria**
- Ambient-only, directional-only, combined, and no-light cases render deterministically.
- Normal vectors are transformed and normalized correctly.
- Tests cover rotated objects and non-uniform scaling; visual GL tests cover representative lighting output.
- Existing unlit/flat-color rendering remains available as fallback.

## 💡 3. CORE2.2 — Multi-Light Architecture

**Goal:** Generalize lighting inputs and evaluation beyond a single global directional source.

- [ ] **Light collection**: Define stable collection semantics, ordering, empty behavior, and frame ownership.
- [ ] **Point lights**: Add position, color, intensity, and attenuation contract and shader evaluation.
- [ ] **Limits and validation**: Define supported light limits; validate finite values, non-negative intensity, valid ranges, and unsupported configurations. Fail safely.
- [ ] **Future expansion**: Keep light types extensible without breaking existing directional-light contracts; document extension points for future types.

**Acceptance criteria**
- Multiple supported lights contribute correctly in one frame.
- Empty, maximum-capacity, and over-capacity collections have explicit tested behavior.
- Invalid values cannot propagate NaN/Infinity into shader calculations.
- Light iteration and uniform upload remain bounded and documented.

## 🎨 4. CORE2.3 — Physically Based Rendering (PBR)

**Goal:** Add metallic-roughness material evaluation while preserving existing material behavior.

- [ ] **Metallic/roughness uniforms**: Bind `metallicFactor` and `roughnessFactor` from `PbrMaterial` / `MaterialData` to shader inputs with documented ranges and defaults.
- [ ] **Specular evaluation**: Implement view-dependent specular response using a documented microfacet model and physically meaningful parameter handling.
- [ ] **Camera and Fresnel**: Supply camera/view direction and implement Fresnel term consistently with selected BRDF.
- [ ] **Unlit fallback**: Preserve explicit unlit path and graceful fallback when PBR data is absent or unsupported.
- [ ] **Existing material compatibility**: Keep `SpatialMaterial`, current base colors, and existing scene declarations rendering correctly. Define conversion/default behavior for legacy materials.

**Acceptance criteria**
- Metallic and roughness values visibly and predictably affect material response.
- Camera movement updates view-dependent specular and Fresnel response.
- Boundary values and missing PBR values are tested.
- Existing material API and flat-color scenes remain compatible.

## 🗺️ 5. CORE2.4 — Textures

**Goal:** Provide safe Android texture resource loading, GPU registration, sampling, and lifecycle management.

- [ ] **TextureResource**: Define public resource contract for supported Android sources (assets, resources, and/or bitmap buffers), ownership, identity, and release behavior.
- [ ] **Android decoding**: Decode supported image sources safely; handle unsupported formats, corrupt files, and decode failures without crashing rendering.
- [ ] **GPU registry and cache**: Add texture registry/cache with deduplication, explicit GL-thread upload, ownership rules, and bounded resource reuse.
- [ ] **UV and sampling**: Connect mesh UV attributes to shader sampling; define texture-coordinate set, wrapping, filtering, color-space, and sampler binding behavior.
- [ ] **Lifecycle management**: Release GPU textures when resources leave scope or renderer is disposed; handle context loss and reload where required.

**Acceptance criteria**
- Textures load from documented Android sources and appear on meshes with correct UV mapping.
- Repeated references do not cause duplicate GPU uploads unless resource content changes.
- Decode/upload failures produce controlled fallback and observable diagnostics.
- Instrumented tests verify upload, binding, release, and recreation after GL lifecycle events.
- Leak tests verify texture resources are not retained after disposal.

## 🧪 6. CORE2.5 — Validation & Performance

**Goal:** Prove correctness, lifecycle safety, compatibility, and target performance on a defined reference device.

- [ ] **Unit tests**: Cover contracts, light math, validation, coordinate transforms, normal matrices, PBR parameter handling, texture registry logic, and compatibility.
- [ ] **Instrumented OpenGL tests**: Validate shader compilation/linking, uniform and attribute bindings, render output, texture sampling, and GL lifecycle behavior on device/emulator.
- [ ] **Leak detection**: Verify buffers, programs, and textures are released on node removal, scene disposal, pause/resume, and context recreation.
- [ ] **Five-primitive benchmark**: Benchmark at least five simultaneously lit/textured primitives under documented scene, resolution, and device conditions.
- [ ] **60 FPS reference-device validation**: Measure sustained frame time on a named mid-range reference device. Record device model, Android version, resolution, test duration, average FPS, and frame-time percentiles. Target 60 FPS (16.67 ms/frame); document any deviations and evidence.

**Acceptance criteria**
- Required unit and instrumented test suites pass in CI.
- No known GL resource leaks across tested lifecycle transitions.
- Benchmark is reproducible and results are committed to milestone documentation.
- 60 FPS target is demonstrated on reference device or explicitly recorded as unmet with measured evidence and follow-up action.
- Full repository verification and website checks pass before Core 2 is declared complete.

---

## Milestone execution rules

1. Work on a dedicated feature branch for each objective or cohesive work package.
2. Merge completed and validated work packages into `Core2`; do not merge incomplete work.
3. Keep `master` unchanged during Core 2 development. Merge `Core2` into `master` only after CORE2.5 acceptance.
4. Update this checklist and supporting documentation with each verified result. Never mark an item complete based only on code presence.
5. Record test commands, results, CI run, device details, benchmark data, and known limitations.
6. Preserve Core 1 public API and behavior unless a documented, reviewed compatibility change is explicitly approved.

---

## Current status

- **CORE2.0:** Implementation in progress. `RenderFrame` transports lights and borrowed GPU handles through runtime. `LightData` validation, `CameraSnapshot.sanitized()`, Java overloads, and Kotlin/Java/positional tests are now authored on `Contracts_pipeline`; validation awaits the next CI run. Uniform contracts and complete coordinate-space documentation remain open.
- **CORE2.1–CORE2.5:** Planned; not started/accepted.
- **Integration:** `Contracts_pipeline` has not yet been merged into `Core2`.
- **CI:** Run #120 failed compiling `SpatialRuntimeFrameStateTest.kt`: missing `GpuResourceHandle` import and invariant generic list types. Test source corrected; rerun CI on latest branch head. Website verification passed in #120.

*Status: 🛠️ In Progress*
*Last Updated: 2026-12-29*
