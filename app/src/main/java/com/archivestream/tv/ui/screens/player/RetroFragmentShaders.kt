package com.archivestream.tv.ui.screens.player

internal data class RetroShaderSpec(
    val glsl: String,
    val usesIntensity: Boolean,
    val usesTime: Boolean,
    val usesResolution: Boolean
)

private const val COMMON_HEADER = """
precision mediump float;
uniform sampler2D uTexSampler;
varying vec2 vTexSamplingCoord;
const float TWO_PI = 6.2831853;
"""

private const val COMMON_BARREL_AND_CORNER = """
vec2 applyBarrel(vec2 uv, float curvature) {
    vec2 centered = uv * 2.0 - 1.0;
    float r2 = dot(centered, centered);
    return centered * (1.0 + curvature * r2) * 0.5 + 0.5;
}
float tubeCornerMask(vec2 uv, float cornerSize) {
    if (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) return 0.0;
    vec2 distEdge = min(uv, 1.0 - uv);
    float edgeFade = smoothstep(0.0, 0.012, min(distEdge.x, distEdge.y));
    vec2 cornerVec = max(vec2(cornerSize) - distEdge, vec2(0.0));
    float cornerMask = 1.0 - smoothstep(cornerSize * 0.85, cornerSize, length(cornerVec));
    return edgeFade * cornerMask;
}
vec3 applyVignette(vec3 col, vec2 uv, float strength) {
    vec2 c = uv - 0.5;
    return col * clamp(1.0 - dot(c, c) * strength, 0.25, 1.0);
}
float scanlineWave(float yCoord, float lines, float depth, float phaseShift) {
    float w = 0.5 + 0.5 * sin((yCoord * lines + phaseShift) * TWO_PI);
    return mix(clamp(1.0 - depth, 0.22, 1.0), 1.0 + depth * 0.14, w);
}
"""

private const val COMMON_NOISE = """
float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}
float hash11(float p) {
    float x = fract(p * 0.1031);
    x *= x + 33.33;
    return fract(x * (x + x));
}
"""

private val PASSTHROUGH_SPEC = RetroShaderSpec(
    glsl = """
$COMMON_HEADER
void main() {
    gl_FragColor = texture2D(uTexSampler, vTexSamplingCoord);
}
""".trimIndent(),
    usesIntensity = false,
    usesTime = false,
    usesResolution = false
)

private val CRT_480I_SPEC = RetroShaderSpec(
    glsl = """
$COMMON_HEADER
uniform float uIntensity;
uniform float uTimeSec;
$COMMON_BARREL_AND_CORNER
void main() {
    vec2 uv = applyBarrel(vTexSamplingCoord, 0.11 * uIntensity);
    float mask = tubeCornerMask(uv, 0.042 * clamp(uIntensity, 0.65, 1.35));
    if (mask <= 0.001) {
        gl_FragColor = vec4(0.0, 0.0, 0.0, 1.0);
        return;
    }
    vec3 col = texture2D(uTexSampler, uv).rgb;
    float fieldPhase = floor(mod(uTimeSec * 30.0, 2.0)) * 0.5;
    float scan = scanlineWave(uv.y, 260.0, 0.34 * uIntensity, fieldPhase * 0.55);
    float triad = sin(uv.x * 240.0 * TWO_PI);
    vec3 grille = mix(vec3(0.95), vec3(1.06, 1.02, 0.96), 0.5 + 0.5 * triad);
    col *= scan * grille;
    col = mix(col, col * vec3(1.05, 1.01, 0.94), 0.35 * uIntensity);
    col = applyVignette(col, uv, 0.85 * uIntensity);
    gl_FragColor = vec4(clamp(col * mask, 0.0, 1.0), 1.0);
}
""".trimIndent(),
    usesIntensity = true,
    usesTime = true,
    usesResolution = false
)

private val ARCADE_80S_SPEC = RetroShaderSpec(
    glsl = """
$COMMON_HEADER
uniform float uIntensity;
$COMMON_BARREL_AND_CORNER
void main() {
    vec2 uv = applyBarrel(vTexSamplingCoord, 0.08 * uIntensity);
    float mask = tubeCornerMask(uv, 0.025 * clamp(uIntensity, 0.65, 1.35));
    if (mask <= 0.001) {
        gl_FragColor = vec4(0.0, 0.0, 0.0, 1.0);
        return;
    }
    vec3 src = texture2D(uTexSampler, uv).rgb;
    float luma = dot(src, vec3(0.299, 0.587, 0.114));
    vec3 col = clamp(mix(vec3(luma), src, 1.0 + 0.32 * uIntensity), 0.0, 1.0);
    col = clamp((col - 0.5) * (1.0 + 0.18 * uIntensity) + 0.5, 0.0, 1.0);
    float bloom = smoothstep(0.55, 1.0, luma) * 0.14 * uIntensity;
    float scan = scanlineWave(uv.y, 216.0, 0.56 * uIntensity, 0.0);
    col = applyVignette(col * (scan + bloom), uv, 0.90 * uIntensity);
    gl_FragColor = vec4(clamp(col * mask, 0.0, 1.0), 1.0);
}
""".trimIndent(),
    usesIntensity = true,
    usesTime = false,
    usesResolution = false
)

private val VHS_TAPE_SPEC = RetroShaderSpec(
    glsl = """
$COMMON_HEADER
uniform float uIntensity;
uniform float uTimeSec;
$COMMON_BARREL_AND_CORNER
$COMMON_NOISE
void main() {
    vec2 uv = vTexSamplingCoord;
    float trackingPulse = smoothstep(0.92, 1.0, sin(uTimeSec * 1.4));
    uv.x += sin(uv.y * 28.0 + uTimeSec * 14.0) * (0.0025 + 0.006 * trackingPulse) * uIntensity;
    float headBand = 1.0 - smoothstep(0.0, 0.036, uv.y);
    float tearNoise = hash11(floor(uTimeSec * 24.0) + floor(uv.y * 120.0)) - 0.5;
    uv.x += headBand * tearNoise * 0.045 * uIntensity;

    float bleed = 0.0085 * uIntensity;
    float r = texture2D(uTexSampler, clamp(uv + vec2(bleed, 0.0), 0.0, 1.0)).r;
    float g = texture2D(uTexSampler, clamp(uv, 0.0, 1.0)).g;
    float b = texture2D(uTexSampler, clamp(uv - vec2(bleed, 0.0), 0.0, 1.0)).b;
    vec3 col = vec3(r, g, b) * 0.94 + vec3(0.03, 0.02, 0.015) * uIntensity;
    col = mix(col, col * vec3(1.08, 1.01, 0.88), 0.45 * uIntensity);

    float grain = hash12(uv * vec2(320.0, 240.0) + fract(uTimeSec * 17.3) * 100.0) - 0.5;
    col += vec3(grain * 0.11 * uIntensity + headBand * abs(tearNoise) * 0.28 * uIntensity);
    col *= scanlineWave(uv.y, 240.0, 0.24 * uIntensity, 0.0);
    col = applyVignette(col, vTexSamplingCoord, 0.80 * uIntensity);
    gl_FragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
""".trimIndent(),
    usesIntensity = true,
    usesTime = true,
    usesResolution = false
)

private val RF_ANTENNA_SPEC = RetroShaderSpec(
    glsl = """
$COMMON_HEADER
uniform float uIntensity;
uniform float uTimeSec;
$COMMON_BARREL_AND_CORNER
$COMMON_NOISE
void main() {
    vec2 uv = applyBarrel(vTexSamplingCoord, 0.06 * uIntensity);
    float mask = tubeCornerMask(uv, 0.022 * clamp(uIntensity, 0.65, 1.35));
    if (mask <= 0.001) {
        gl_FragColor = vec4(0.0, 0.0, 0.0, 1.0);
        return;
    }
    vec3 baseCol = texture2D(uTexSampler, uv).rgb;
    vec3 ghostCol = texture2D(uTexSampler, clamp(uv - vec2(0.014 * uIntensity, 0.001), 0.0, 1.0)).rgb;
    vec3 col = mix(baseCol, ghostCol, clamp(0.26 * uIntensity, 0.0, 0.42));
    float luma = dot(col, vec3(0.299, 0.587, 0.114));
    col = clamp(mix(vec3(luma), col, 1.0 + 0.18 * uIntensity), 0.0, 1.0);

    float humBar = 0.05 * uIntensity * sin(uv.y * TWO_PI + uTimeSec * 1.1);
    float snow = hash12(uv * vec2(280.0, 210.0) + fract(uTimeSec * 29.0) * 173.0) - 0.5;
    float snowMask = smoothstep(0.32, 0.50, abs(snow));
    col += vec3(snow * 0.20 * uIntensity + snowMask * 0.10 * uIntensity + humBar);
    col *= scanlineWave(uv.y, 250.0, 0.26 * uIntensity, 0.0);
    col = applyVignette(col, uv, 0.72 * uIntensity);
    gl_FragColor = vec4(clamp(col * mask, 0.0, 1.0), 1.0);
}
""".trimIndent(),
    usesIntensity = true,
    usesTime = true,
    usesResolution = false
)

private fun buildPhosphorSpec(
    darkRgb: String,
    midRgb: String,
    hiRgb: String
): RetroShaderSpec = RetroShaderSpec(
    glsl = """
$COMMON_HEADER
uniform float uIntensity;
$COMMON_BARREL_AND_CORNER
void main() {
    vec2 uv = applyBarrel(vTexSamplingCoord, 0.08 * uIntensity);
    float mask = tubeCornerMask(uv, 0.035 * clamp(uIntensity, 0.65, 1.35));
    if (mask <= 0.001) {
        gl_FragColor = vec4(0.0, 0.0, 0.0, 1.0);
        return;
    }
    vec3 src = texture2D(uTexSampler, uv).rgb;
    float luma = dot(src, vec3(0.299, 0.587, 0.114));
    float boosted = clamp(smoothstep(0.04, 0.96, luma) * (0.95 + 0.15 * uIntensity), 0.0, 1.0);
    vec3 mono = mix($darkRgb, $midRgb, smoothstep(0.0, 0.65, boosted));
    mono = mix(mono, $hiRgb, smoothstep(0.65, 1.0, boosted));
    mono *= scanlineWave(uv.y, 240.0, 0.38 * uIntensity, 0.0);
    mono = applyVignette(mono, uv, 0.92 * uIntensity);
    gl_FragColor = vec4(clamp(mono * mask, 0.0, 1.0), 1.0);
}
""".trimIndent(),
    usesIntensity = true,
    usesTime = false,
    usesResolution = false
)

private val PHOSPHOR_GREEN_SPEC = buildPhosphorSpec(
    darkRgb = "vec3(0.012, 0.070, 0.024)",
    midRgb = "vec3(0.140, 0.910, 0.345)",
    hiRgb = "vec3(0.785, 1.000, 0.878)"
)

private val PHOSPHOR_AMBER_SPEC = buildPhosphorSpec(
    darkRgb = "vec3(0.078, 0.035, 0.004)",
    midRgb = "vec3(1.000, 0.608, 0.102)",
    hiRgb = "vec3(1.000, 0.929, 0.761)"
)

private val CINEMA_16MM_SPEC = RetroShaderSpec(
    glsl = """
$COMMON_HEADER
uniform float uIntensity;
uniform float uTimeSec;
$COMMON_BARREL_AND_CORNER
$COMMON_NOISE
void main() {
    vec3 src = texture2D(uTexSampler, vTexSamplingCoord).rgb;
    float luma = dot(src, vec3(0.299, 0.587, 0.114));
    float contrast = clamp((luma - 0.5) * (1.18 + 0.20 * uIntensity) + 0.52, 0.0, 1.0);
    vec3 col = mix(vec3(0.06, 0.055, 0.045), vec3(0.96, 0.92, 0.84), contrast);

    float flicker = 1.0 + 0.05 * uIntensity * sin(uTimeSec * 22.0 + sin(uTimeSec * 7.0));
    col *= flicker;
    float grain = hash12(vTexSamplingCoord * vec2(360.0, 220.0) + fract(uTimeSec * 18.0) * 97.0) - 0.5;
    col += vec3(grain * 0.14 * uIntensity);

    float frameTick = floor(uTimeSec * 12.0);
    float scratchX = hash11(frameTick * 1.37);
    float scratchOn = step(0.68, hash11(frameTick * 3.13));
    float scratchMask = scratchOn * (1.0 - smoothstep(0.0, 0.0024, abs(vTexSamplingCoord.x - scratchX)));
    col = mix(col, vec3(0.88, 0.84, 0.76), scratchMask * 0.42 * uIntensity);

    col = applyVignette(col, vTexSamplingCoord, 1.15 * uIntensity);
    gl_FragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
""".trimIndent(),
    usesIntensity = true,
    usesTime = true,
    usesResolution = false
)

private val FILM_70S_COLOR_SPEC = RetroShaderSpec(
    glsl = """
$COMMON_HEADER
uniform float uIntensity;
uniform float uTimeSec;
$COMMON_BARREL_AND_CORNER
$COMMON_NOISE
void main() {
    vec3 src = texture2D(uTexSampler, vTexSamplingCoord).rgb;
    float luma = dot(src, vec3(0.299, 0.587, 0.114));
    vec3 warmHi = src * vec3(1.16, 1.03, 0.78);
    vec3 coolShadow = src * vec3(0.92, 0.98, 1.05) + vec3(0.02, 0.025, 0.015);
    vec3 graded = mix(coolShadow, warmHi, smoothstep(0.15, 0.85, luma));
    float gradedLuma = dot(graded, vec3(0.299, 0.587, 0.114));
    graded = clamp(mix(vec3(gradedLuma), graded, 1.0 + 0.14 * uIntensity), 0.0, 1.0);
    graded = clamp((graded - 0.5) * (1.08 + 0.12 * uIntensity) + 0.5, 0.0, 1.0);
    vec3 col = mix(src, graded, clamp(uIntensity, 0.55, 1.0));

    float grain = hash12(vTexSamplingCoord * vec2(320.0, 200.0) + fract(uTimeSec * 16.0) * 81.0) - 0.5;
    col += vec3(grain * 0.08 * uIntensity);
    col *= 1.0 + 0.025 * uIntensity * sin(uTimeSec * 18.0);
    col = applyVignette(col, vTexSamplingCoord, 0.95 * uIntensity);
    gl_FragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
""".trimIndent(),
    usesIntensity = true,
    usesTime = true,
    usesResolution = false
)

private val BROADCAST_PVM_SPEC = RetroShaderSpec(
    glsl = """
$COMMON_HEADER
uniform float uIntensity;
uniform vec2 uResolution;
$COMMON_BARREL_AND_CORNER
void main() {
    vec2 uv = vTexSamplingCoord;
    vec3 src = texture2D(uTexSampler, uv).rgb;
    vec3 col = clamp((src - 0.5) * (1.0 + 0.18 * uIntensity) + 0.5, 0.0, 1.0);
    float scan = scanlineWave(uv.y, 320.0, 0.30 * uIntensity, 0.0);
    float subX = mod(uv.x * max(uResolution.x, 640.0) * 0.38, 3.0);
    vec3 grille = vec3(0.94, 0.94, 1.10);
    if (subX < 1.0) {
        grille = vec3(1.10, 0.94, 0.94);
    } else if (subX < 2.0) {
        grille = vec3(0.94, 1.10, 0.94);
    }
    vec3 maskTint = mix(vec3(1.0), grille, clamp(0.48 * uIntensity, 0.20, 0.72));
    col = applyVignette(col * scan * maskTint, uv, 0.40 * uIntensity);
    gl_FragColor = vec4(clamp(col, 0.0, 1.0), 1.0);
}
""".trimIndent(),
    usesIntensity = true,
    usesTime = false,
    usesResolution = true
)

internal fun resolveRetroShaderSpec(shaderModeId: Int): RetroShaderSpec = when (shaderModeId) {
    1 -> CRT_480I_SPEC
    2 -> ARCADE_80S_SPEC
    3 -> VHS_TAPE_SPEC
    4 -> RF_ANTENNA_SPEC
    5 -> PHOSPHOR_GREEN_SPEC
    6 -> PHOSPHOR_AMBER_SPEC
    7 -> CINEMA_16MM_SPEC
    8 -> FILM_70S_COLOR_SPEC
    9 -> BROADCAST_PVM_SPEC
    else -> PASSTHROUGH_SPEC
}
