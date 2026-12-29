package com.elitec.spatial_core.scene

/**
 * Datos de material como contrato puro.
 * El módulo spatial-material implementa la lógica;
 * este tipo es lo que fluye por el pipeline de render.
 */
data class MaterialData(
    val r: Float = 0.8f,
    val g: Float = 0.8f,
    val b: Float = 0.8f,
    val a: Float = 1.0f,
    val baseColor: ColorFactor = ColorFactor(r, g, b, a),
    val metallicFactor: Float = 1.0f,
    val roughnessFactor: Float = 1.0f,
    val baseColorTexture: TextureReference? = null,
    val metallicRoughnessTexture: TextureReference? = null,
    val normalTexture: TextureReference? = null,
    val occlusionTexture: TextureReference? = null,
    val emissiveTexture: TextureReference? = null,
)

/** RGBA factor used by glTF PBR material contracts. */
data class ColorFactor(
    val r: Float = 0.8f,
    val g: Float = 0.8f,
    val b: Float = 0.8f,
    val a: Float = 1.0f,
)

/** Optional texture slot reference mirroring glTF textureInfo indices without owning image bytes. */
data class TextureReference(
    val index: Int,
    val texCoord: Int = 0,
)

/**
 * Luz direccional compartida por escena, runtime y renderer.
 *
 * Dirección expresada en espacio mundo y orientada en sentido de propagación de los rayos
 * (desde la fuente hacia la escena). El renderer debe usar su opuesto como vector hacia la luz
 * al evaluar Lambert. La dirección puede tener cualquier magnitud finita distinta de cero;
 * consumidores deben normalizarla antes de usarla en cálculos de iluminación.
 *
 * [intensity] y RGB usan escala lineal no negativa. RGB puede superar 1 para permitir HDR.
 * Este contrato valida datos, pero no implica que el shader actual evalúe iluminación.
 */
data class LightData @JvmOverloads constructor(
    val dirX: Float = 0f,
    val dirY: Float = -1f,
    val dirZ: Float = 0f,
    val intensity: Float = 1f,
    val r: Float = 1f,
    val g: Float = 1f,
    val b: Float = 1f,
) {
    init {
        require(dirX.isFinite() && dirY.isFinite() && dirZ.isFinite()) {
            "Light direction components must be finite"
        }
        require(dirX != 0f || dirY != 0f || dirZ != 0f) {
            "Light direction must be non-zero"
        }
        require(intensity.isFinite() && intensity >= 0f) {
            "Light intensity must be finite and non-negative"
        }
        require(r.isFinite() && g.isFinite() && b.isFinite() && r >= 0f && g >= 0f && b >= 0f) {
            "Light RGB components must be finite and non-negative"
        }
    }
}

/**
 * Nodo procesado listo para enviar al renderer.
 * El scene graph produce estos nodos; el renderer los consume.
 * Ninguno de los dos necesita saber del otro.
 */
data class RenderableNode(
    val meshId: String,
    val modelMatrix: FloatArray = FloatArray(16) { if (it % 5 == 0) 1f else 0f },
    val material: MaterialData = MaterialData(),
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is RenderableNode) return false
        return meshId == other.meshId &&
            modelMatrix.contentEquals(other.modelMatrix) &&
            material == other.material
    }

    override fun hashCode(): Int {
        var result = meshId.hashCode()
        result = 31 * result + modelMatrix.contentHashCode()
        result = 31 * result + material.hashCode()
        return result
    }
}
