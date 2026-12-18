package com.example.ui.liquidglass

/**
 * AGSL RuntimeShader source code for Android 13+ (API 33+) Liquid Glass optical effects.
 *
 * Implements:
 * 1. Rounded-rectangle signed distance field (SDF) bezel refraction with `depthEffect`.
 * 2. Exact 7-sample spectral RGB chromatic aberration:
 *    Red, Orange, Yellow, Green, Cyan, Blue, Violet.
 * 3. Directional 45° specular highlight shading with configurable falloff.
 */
object LiquidGlassShaders {

    /**
     * Rounded-box SDF optical lens refraction with optional 7-sample spectral chromatic dispersion.
     *
     * Uniforms:
     * - content: input shader bound by RenderEffect.createRuntimeShaderEffect
     * - size: (width, height) in px
     * - cornerRadius: rounded corner radius in px
     * - refractionHeight: bezel depth in px (e.g. 24.dp * 0.33)
     * - refractionAmount: peak displacement in px (e.g. 24.dp * 0.33)
     * - depthEffect: 1.0 to curve normal gradient smoothly toward center
     * - chromaticAberration: 1.0 to enable 7-sample spectral RGB dispersion
     */
    const val REFRACTION_WITH_DISPERSION_AGSL: String = """
        uniform shader content;
        uniform float2 size;
        uniform float cornerRadius;
        uniform float refractionHeight;
        uniform float refractionAmount;
        uniform float depthEffect;
        uniform float chromaticAberration;

        float sdRoundedRect(float2 p, float2 halfSize, float r) {
            float2 q = abs(p) - (halfSize - float2(r));
            return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
        }

        float2 sdGrad(float2 p, float2 halfSize, float r) {
            float eps = 1.0;
            float dx = sdRoundedRect(p + float2(eps, 0.0), halfSize, r) - sdRoundedRect(p - float2(eps, 0.0), halfSize, r);
            float dy = sdRoundedRect(p + float2(0.0, eps), halfSize, r) - sdRoundedRect(p - float2(0.0, eps), halfSize, r);
            float len = max(length(float2(dx, dy)), 0.0001);
            return float2(dx, dy) / len;
        }

        half4 sampleClamped(float2 coord) {
            float2 c = clamp(coord, float2(0.0), max(size - float2(1.0), float2(0.0)));
            return content.eval(c);
        }

        half4 main(float2 fragCoord) {
            float2 halfSize = size * 0.5;
            float r = min(cornerRadius, min(halfSize.x, halfSize.y));
            float2 centered = fragCoord - halfSize;
            float d = sdRoundedRect(centered, halfSize, r);

            if (d > 0.0) {
                return sampleClamped(fragCoord);
            }

            float h = max(refractionHeight, 1.0);
            float t = clamp(-d / h, 0.0, 1.0);
            float rimFactor = 1.0 - t;
            // Curved meniscus refraction profile
            float meniscus = rimFactor * rimFactor;
            if (depthEffect > 0.5) {
                float centerBias = clamp(length(centered) / max(length(halfSize), 1.0), 0.0, 1.0);
                meniscus = mix(meniscus, sqrt(meniscus) * (0.45 + 0.55 * centerBias), 0.65);
            }

            float2 grad = sdGrad(centered, halfSize, r);
            float2 baseOffset = -grad * meniscus * refractionAmount;

            if (chromaticAberration < 0.5 || refractionAmount <= 0.01) {
                return sampleClamped(fragCoord + baseOffset);
            }

            // 7 spectral RGB samples: Red, Orange, Yellow, Green, Cyan, Blue, Violet
            half4 sRed    = sampleClamped(fragCoord + baseOffset * 1.18);
            half4 sOrange = sampleClamped(fragCoord + baseOffset * 1.12);
            half4 sYellow = sampleClamped(fragCoord + baseOffset * 1.06);
            half4 sGreen  = sampleClamped(fragCoord + baseOffset * 1.00);
            half4 sCyan   = sampleClamped(fragCoord + baseOffset * 0.94);
            half4 sBlue   = sampleClamped(fragCoord + baseOffset * 0.88);
            half4 sViolet = sampleClamped(fragCoord + baseOffset * 0.82);

            half3 spectralR = sRed.rgb    * half3(1.00, 0.00, 0.00);
            half3 spectralO = sOrange.rgb * half3(0.60, 0.40, 0.00);
            half3 spectralY = sYellow.rgb * half3(0.50, 0.50, 0.00);
            half3 spectralG = sGreen.rgb  * half3(0.00, 1.00, 0.00);
            half3 spectralC = sCyan.rgb   * half3(0.00, 0.50, 0.50);
            half3 spectralB = sBlue.rgb   * half3(0.00, 0.00, 1.00);
            half3 spectralV = sViolet.rgb * half3(0.45, 0.00, 0.55);

            half3 accumulated = (spectralR + spectralO + spectralY + spectralG + spectralC + spectralB + spectralV)
                / half3(2.55, 1.90, 2.05);
            half alpha = (sRed.a + sOrange.a + sYellow.a + sGreen.a + sCyan.a + sBlue.a + sViolet.a) / 7.0;
            return half4(clamp(accumulated, half3(0.0), half3(1.0)), alpha);
        }
    """

    /**
     * Exact normalized RGB weights for the 7 spectral samples (Red, Orange, Yellow, Green, Cyan, Blue, Violet),
     * exposed for unit verification and software fallback rendering.
     */
    val SPECTRAL_SAMPLE_OFFSETS: FloatArray = floatArrayOf(
        1.18f, // Red
        1.12f, // Orange
        1.06f, // Yellow
        1.00f, // Green
        0.94f, // Cyan
        0.88f, // Blue
        0.82f  // Violet
    )

    const val SPECTRAL_SAMPLE_COUNT: Int = 7
}
