package com.negativestudios.negativemusic

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer

/**
 * Optional stereo-to-mono mix for decoded 16-bit PCM music.
 * The mixed signal is copied to both output channels, so audio stays centred on headphones
 * and speakers while preserving the player's normal stereo output format.
 */
@OptIn(UnstableApi::class)
class MonoAudioProcessor(initiallyEnabled: Boolean) : BaseAudioProcessor() {
    @Volatile
    private var monoEnabled: Boolean = initiallyEnabled
    private var pcmEncoding: Int = C.ENCODING_PCM_16BIT

    fun setMonoEnabled(enabled: Boolean) {
        monoEnabled = enabled
    }

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        pcmEncoding = inputAudioFormat.encoding
        return if (
            inputAudioFormat.channelCount == 2 &&
            (inputAudioFormat.encoding == C.ENCODING_PCM_16BIT ||
                inputAudioFormat.encoding == C.ENCODING_PCM_FLOAT)
        ) {
            inputAudioFormat
        } else {
            AudioProcessor.AudioFormat.NOT_SET
        }
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val inputStartPosition = inputBuffer.position()
        val bytes = inputBuffer.remaining()

        // BaseAudioProcessor reuses its output buffer. The pipeline can pass that same
        // buffer back as the next input, so keep an independent view before requesting output.
        val inputSnapshot = inputBuffer.duplicate().order(inputBuffer.order())
        val outputBuffer = replaceOutputBuffer(bytes)
        outputBuffer.order(inputBuffer.order())

        val inputAliasesOutput = inputBuffer === outputBuffer
        val sourceBuffer = if (inputAliasesOutput) inputSnapshot else inputBuffer

        if (!monoEnabled) {
            copyInputToOutput(inputBuffer, inputSnapshot, outputBuffer, inputStartPosition, bytes)
        } else {
            when (pcmEncoding) {
                C.ENCODING_PCM_16BIT -> {
                    while (sourceBuffer.remaining() >= 4) {
                        val left = sourceBuffer.short.toInt()
                        val right = sourceBuffer.short.toInt()
                        val mixed = ((left + right) / 2).toShort()
                        outputBuffer.putShort(mixed)
                        outputBuffer.putShort(mixed)
                    }
                    // Preserve any incomplete trailing frame instead of silently dropping it.
                    while (sourceBuffer.hasRemaining()) {
                        outputBuffer.put(sourceBuffer.get())
                    }
                }
                C.ENCODING_PCM_FLOAT -> {
                    while (sourceBuffer.remaining() >= 8) {
                        val left = sourceBuffer.float
                        val right = sourceBuffer.float
                        val mixed = ((left + right) / 2f).coerceIn(-1f, 1f)
                        outputBuffer.putFloat(mixed)
                        outputBuffer.putFloat(mixed)
                    }
                    while (sourceBuffer.hasRemaining()) {
                        outputBuffer.put(sourceBuffer.get())
                    }
                }
                else -> copyInputToOutput(inputBuffer, inputSnapshot, outputBuffer, inputStartPosition, bytes)
            }
        }
        outputBuffer.flip()
    }

    private fun copyInputToOutput(
        inputBuffer: ByteBuffer,
        inputSnapshot: ByteBuffer,
        outputBuffer: ByteBuffer,
        inputStartPosition: Int,
        byteCount: Int
    ) {
        if (inputBuffer === outputBuffer) {
            // The data is already in the output buffer when the input and output alias.
            // Shift it to the beginning only when the input had a non-zero starting position.
            if (inputStartPosition > 0) {
                for (index in 0 until byteCount) {
                    outputBuffer.put(index, inputSnapshot.get(inputStartPosition + index))
                }
            }
            outputBuffer.position(byteCount)
        } else {
            outputBuffer.put(inputBuffer)
        }
    }
}
