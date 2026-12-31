package com.hachiware.scoop.feature.intake.demo.lab

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import kotlin.math.min
import kotlin.math.round

// :feature:intake:impl이 assets에 담는 모델이다.
private const val EncoderAssetPath = "interactive_segmentation_encoder.int8.tflite"
private const val DecoderAssetPath = "interactive_segmentation_decoder.int8.tflite"

// 두 모델이 받고 내보내는 그림의 한 변.
private const val ModelSide = 768
private const val ChannelCount = 3
private const val ThreadCount = 4

// 이미지를 줄일 때 위치의 소수부를 1/32 단위로 나타낸다.
private const val FractionBits = 5
private const val FractionOne = 1 shl FractionBits
private const val PositionBits = 10

/** 인코더가 이미지에서 뽑은 특징. */
internal class ImageFeatures(val values: List<ByteBuffer>)

/**
 * 획으로 가리킨 객체를 찾는 모델(MagicTouch).
 *
 * 인코더와 디코더는 각각 수백 MB를 쓰므로, 동시에 메모리에 올리지 않고 실행할 때마다 열고 닫는다.
 */
internal class SegmentationModel(private val context: Context) {
    /** [area] 안만 잘라 분석한다. */
    fun analyze(
        image: Bitmap,
        area: PixelRect = PixelRect(
            left = 0,
            top = 0,
            right = image.width,
            bottom = image.height,
        ),
    ): ImageFeatures {
        val input = image.toModelInput(area = area)
        return withInterpreter(assetPath = EncoderAssetPath) { encoder ->
            val features = List(size = encoder.outputTensorCount) { index ->
                nativeBuffer(byteCount = encoder.getOutputTensor(index).numBytes())
            }
            encoder.runForMultipleInputsOutputs(
                arrayOf(input),
                features.withIndex().associate { (index, buffer) -> index to buffer },
            )
            ImageFeatures(values = features)
        }
    }

    /** @return [width]x[height] 크기의 마스크 */
    fun segment(features: ImageFeatures, strokes: List<Stroke>, width: Int, height: Int): Mask {
        val input = drawStrokes(strokes = strokes, size = ModelSide).toModelInput()
        val output = nativeBuffer(byteCount = ModelSide * ModelSide * Float.SIZE_BYTES)
        withInterpreter(assetPath = DecoderAssetPath) { decoder ->
            features.values.forEach { it.rewind() }
            decoder.runForMultipleInputsOutputs(
                (listOf(element = input) + features.values).toTypedArray(),
                mapOf(pair = 0 to output),
            )
        }
        output.rewind()
        val confidences = FloatArray(size = ModelSide * ModelSide)
        output.asFloatBuffer().get(confidences)
        return Mask(
            width = width,
            height = height,
            values = resizeSquare(
                values = confidences,
                side = ModelSide,
                width = width,
                height = height,
            ),
        )
    }

    private inline fun <T> withInterpreter(assetPath: String, block: (Interpreter) -> T): T {
        val model = context.assets.openFd(assetPath).use { asset ->
            FileInputStream(asset.fileDescriptor).use { stream ->
                stream.channel.map(
                    FileChannel.MapMode.READ_ONLY,
                    asset.startOffset,
                    asset.declaredLength,
                )
            }
        }
        return Interpreter(model, Interpreter.Options().setNumThreads(ThreadCount)).use(block = block)
    }
}

private fun nativeBuffer(byteCount: Int): ByteBuffer =
    ByteBuffer.allocateDirect(byteCount).order(ByteOrder.nativeOrder())

private fun StrokeImage.toModelInput(): ByteBuffer {
    val input = nativeBuffer(
        byteCount = include.size * include.size * ChannelCount * Float.SIZE_BYTES,
    )
    for (y in 0 until include.size) {
        for (x in 0 until include.size) {
            input.putFloat(if (include[x, y]) 1f else 0f)
            input.putFloat(if (exclude[x, y]) 1f else 0f)
            input.putFloat(if (lasso[x, y]) 1f else 0f)
        }
    }
    input.rewind()
    return input
}

/** [area]를 비율과 상관없이 모델 크기의 정사각형으로 늘리거나 줄이고, 색을 0..1로 바꾼다. */
private fun Bitmap.toModelInput(area: PixelRect): ByteBuffer {
    val width = area.width
    val height = area.height
    val input = nativeBuffer(
        byteCount = ModelSide * ModelSide * ChannelCount * Float.SIZE_BYTES,
    )
    val columns = IntArray(size = ModelSide) { samplePosition(index = it, length = width) }
    val upper = IntArray(size = width)
    val lower = IntArray(size = width)
    for (row in 0 until ModelSide) {
        val position = samplePosition(index = row, length = height)
        val top = position shr FractionBits
        val fractionY = position and (FractionOne - 1)
        getPixels(upper, 0, width, area.left, area.top + top, width, 1)
        val next = min(a = top + 1, b = height - 1)
        getPixels(lower, 0, width, area.left, area.top + next, width, 1)
        for (column in columns) {
            val left = column shr FractionBits
            val right = min(a = left + 1, b = width - 1)
            val fractionX = column and (FractionOne - 1)
            for (shift in 16 downTo 0 step 8) {
                val sum = (FractionOne - fractionY) *
                        ((FractionOne - fractionX) * upper[left].channel(shift = shift) +
                                fractionX * upper[right].channel(shift = shift)) +
                        fractionY *
                        ((FractionOne - fractionX) * lower[left].channel(shift = shift) +
                                fractionX * lower[right].channel(shift = shift))
                val color = (sum + FractionOne * FractionOne / 2) shr (2 * FractionBits)
                input.putFloat(color / 255f)
            }
        }
    }
    input.rewind()
    return input
}

/** [length]픽셀 중 모델의 [index]번째 픽셀이 가져올 위치. 단위는 1/32픽셀이다. */
internal fun samplePosition(index: Int, length: Int): Int {
    val position = round(
        x = index.toDouble() * length / ModelSide * (1 shl PositionBits),
    ).toInt()
    val rounding = 1 shl (PositionBits - FractionBits - 1)
    // 이미지가 아주 작으면 반올림한 위치가 마지막 픽셀을 넘을 수 있다.
    return ((position + rounding) shr (PositionBits - FractionBits))
        .coerceAtMost(maximumValue = (length - 1) shl FractionBits)
}

/** getPixels가 되돌린 투명도 곱을 다시 적용한 색. 투명한 픽셀은 검은색이 된다. */
private fun Int.channel(shift: Int): Int {
    val alpha = this ushr 24
    val color = (this shr shift) and 0xFF
    return if (alpha == 255) color else (color * alpha + 127) / 255
}

/** 한 변이 [side]인 정사각형 값을 [width]x[height] 크기로 부드럽게 늘리거나 줄인다. */
internal fun resizeSquare(values: FloatArray, side: Int, width: Int, height: Int): FloatArray {
    val lefts = IntArray(size = width)
    val fractions = FloatArray(size = width)
    for (x in 0 until width) {
        val position = centeredPosition(index = x, from = width, to = side)
        lefts[x] = position.toInt()
        fractions[x] = position - lefts[x]
    }
    val resized = FloatArray(size = width * height)
    for (y in 0 until height) {
        val position = centeredPosition(index = y, from = height, to = side)
        val top = position.toInt()
        val fractionY = position - top
        val upper = top * side
        val lower = min(a = top + 1, b = side - 1) * side
        for (x in 0 until width) {
            val left = lefts[x]
            val right = min(a = left + 1, b = side - 1)
            val above = values[upper + left] +
                    (values[upper + right] - values[upper + left]) * fractions[x]
            val below = values[lower + left] +
                    (values[lower + right] - values[lower + left]) * fractions[x]
            resized[y * width + x] = above + (below - above) * fractionY
        }
    }
    return resized
}

/** 길이 [from]의 [index]번째 픽셀 가운데가 길이 [to]에서 놓이는 위치. */
private fun centeredPosition(index: Int, from: Int, to: Int): Float =
    ((index + 0.5f) * to / from - 0.5f).coerceIn(minimumValue = 0f, maximumValue = to - 1f)
