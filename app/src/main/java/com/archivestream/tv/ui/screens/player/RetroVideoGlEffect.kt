package com.archivestream.tv.ui.screens.player

import android.content.Context
import android.opengl.GLES20
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.PlaybackException
import androidx.media3.common.VideoFrameProcessingException
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.RetroFilterIntensity
import com.archivestream.tv.domain.model.ScanlineMode
import java.io.IOException
import kotlin.math.roundToInt

private const val MAX_RETRO_SHADER_HEIGHT = 720

internal class RetroFilterUniformState(
    initialMode: ScanlineMode = ScanlineMode.OFF,
    initialIntensity: RetroFilterIntensity = RetroFilterIntensity.MEDIUM
) {
    @Volatile
    var mode: ScanlineMode = initialMode

    @Volatile
    var intensity: RetroFilterIntensity = initialIntensity
}

@OptIn(UnstableApi::class)
internal class RetroVideoGlEffect(
    private val uniformState: RetroFilterUniformState,
    private val onShaderError: () -> Unit
) : GlEffect {

    private val mainHandler = Handler(Looper.getMainLooper())

    private fun reportShaderError(error: Throwable) {
        Log.e(TAG, "Retro GPU shader failed; falling back to static overlay", error)
        mainHandler.post(onShaderError)
    }

    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram =
        try {
            RetroVideoGlShaderProgram(context, useHdr, uniformState, ::reportShaderError)
        } catch (e: VideoFrameProcessingException) {
            reportShaderError(e)
            throw e
        } catch (e: GlUtil.GlException) {
            reportShaderError(e)
            throw VideoFrameProcessingException(e)
        } catch (e: IOException) {
            reportShaderError(e)
            throw VideoFrameProcessingException(e)
        }

    private companion object {
        const val TAG = "RetroVideoGlEffect"
    }
}

@OptIn(UnstableApi::class)
private class RetroVideoGlShaderProgram(
    context: Context,
    useHdr: Boolean,
    private val uniformState: RetroFilterUniformState,
    private val onShaderError: (Throwable) -> Unit
) : BaseGlShaderProgram(useHdr, 2) {

    private data class CompiledModeProgram(
        val glProgram: GlProgram,
        val spec: RetroShaderSpec
    )

    private val vertexGlsl: String
    private val identityMatrix = GlUtil.create4x4IdentityMatrix()
    private val frameCoords = GlUtil.getNormalizedCoordinateBounds()
    private val programsByMode = HashMap<Int, CompiledModeProgram>()
    private val resolutionBuf = floatArrayOf(1280f, 720f)

    init {
        try {
            vertexGlsl = readRawShader(context, R.raw.retro_video_vertex_shader)
            getOrCreateProgram(0)
        } catch (e: IOException) {
            throw VideoFrameProcessingException(e)
        } catch (e: GlUtil.GlException) {
            throw VideoFrameProcessingException(e)
        }
    }

    override fun configure(inputWidth: Int, inputHeight: Int): Size {
        val safeW = inputWidth.coerceAtLeast(2)
        val safeH = inputHeight.coerceAtLeast(2)
        val scaledSize = capRetroOutputSize(safeW, safeH)
        resolutionBuf[0] = scaledSize.width.toFloat()
        resolutionBuf[1] = scaledSize.height.toFloat()
        return scaledSize
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        val activeMode = uniformState.mode
        val modeId = if (activeMode.usesGpuShader) activeMode.shaderModeId else 0
        try {
            val compiled = getOrCreateProgram(modeId)
            val program = compiled.glProgram
            val spec = compiled.spec

            program.use()
            program.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
            if (spec.usesIntensity) {
                program.setFloatUniform("uIntensity", uniformState.intensity.multiplier)
            }
            if (spec.usesTime) {
                val timeSec = (presentationTimeUs % 60_000_000L).toFloat() / 1_000_000f
                program.setFloatUniform("uTimeSec", timeSec)
            }
            if (spec.usesResolution) {
                program.setFloatsUniform("uResolution", resolutionBuf)
            }
            program.bindAttributesAndUniforms()
            GLES20.glDisable(GLES20.GL_BLEND)
            GLES20.glClearColor(0f, 0f, 0f, 1f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        } catch (e: GlUtil.GlException) {
            onShaderError(e)
            throw VideoFrameProcessingException(e, presentationTimeUs)
        }
    }

    override fun release() {
        super.release()
        programsByMode.values.forEach { entry ->
            runCatching { entry.glProgram.delete() }
        }
        programsByMode.clear()
    }

    private fun getOrCreateProgram(modeId: Int): CompiledModeProgram {
        programsByMode[modeId]?.let { return it }
        val spec = resolveRetroShaderSpec(modeId)
        val program = GlProgram(vertexGlsl, spec.glsl).apply {
            setBufferAttribute("aFramePosition", frameCoords, GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE)
            setFloatsUniform("uTransformationMatrix", identityMatrix)
            setFloatsUniform("uTexTransformationMatrix", identityMatrix)
        }
        return CompiledModeProgram(program, spec).also { programsByMode[modeId] = it }
    }
}

@OptIn(UnstableApi::class)
internal fun capRetroOutputSize(inputWidth: Int, inputHeight: Int): Size {
    if (inputHeight <= MAX_RETRO_SHADER_HEIGHT) {
        return Size(inputWidth, inputHeight)
    }
    val aspect = inputWidth.toFloat() / inputHeight.toFloat()
    val rawWidth = (MAX_RETRO_SHADER_HEIGHT * aspect).roundToInt()
    val evenWidth = (rawWidth and -2).coerceAtLeast(2)
    return Size(evenWidth, MAX_RETRO_SHADER_HEIGHT)
}

private fun readRawShader(context: Context, resId: Int): String =
    context.resources.openRawResource(resId).bufferedReader().use { it.readText() }

internal fun isVideoFrameProcessingError(error: PlaybackException): Boolean {
    var cursor: Throwable? = error
    var depth = 0
    while (cursor != null && depth < 8) {
        if (cursor is VideoFrameProcessingException || cursor is GlUtil.GlException) {
            return true
        }
        cursor = cursor.cause
        depth++
    }
    return false
}
