package com.hachiware.scoop.feature.edit.impl.sticker

import android.content.res.Resources
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalResources
import com.hachiware.scoop.feature.edit.impl.export.ImageLuminance
import com.hachiware.scoop.feature.edit.impl.export.imageLuminance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 스티커 이미지에서 투명하지 않은 부분의 볼록 껍질이다. 어느 각도로 돌려도 상하좌우 끝은 껍질의 꼭짓점이다.
 * 좌표는 스티커를 그리는 정사각 영역의 중심이 원점이고, 한 변의 길이가 1이다.
 */
internal class StickerOutline(
    private val points: List<Offset>,
    /** 이미지를 읽기 전이거나 읽지 못했으면 null이다. */
    val image: StickerImageLuminance? = null,
) {
    fun bounds(rotationDegrees: Float): Rect {
        val radians = rotationDegrees * PI.toFloat() / 180f
        val cos = cos(x = radians)
        val sin = sin(x = radians)
        val xs = points.map { point -> point.x * cos - point.y * sin }
        val ys = points.map { point -> point.x * sin + point.y * cos }
        return Rect(left = xs.min(), top = ys.min(), right = xs.max(), bottom = ys.max())
    }

    companion object {
        /** 이미지를 읽기 전에 쓰는 정사각 영역 전체다. */
        val Square = StickerOutline(
            points = listOf(
                elements = arrayOf(
                    Offset(x = -0.5f, y = -0.5f),
                    Offset(x = 0.5f, y = -0.5f),
                    Offset(x = 0.5f, y = 0.5f),
                    Offset(x = -0.5f, y = 0.5f),
                ),
            ),
        )
    }
}

/** 스티커 이미지의 자리별 밝기다. [size]는 스티커를 그리는 정사각 영역의 한 변을 1로 한 이미지 크기다. */
internal class StickerImageLuminance(
    val size: Size,
    val luminance: ImageLuminance,
)

// 껍질과 밝기는 작아서 프로세스가 사는 동안 둔다.
private val outlines = ConcurrentHashMap<String, StickerOutline>()

@Composable
internal fun rememberStickerOutline(stickerKey: String): State<StickerOutline> {
    val resources = LocalResources.current
    return produceState(
        initialValue = outlines[stickerKey] ?: StickerOutline.Square,
        key1 = stickerKey,
    ) {
        val dispatcher = if (stickerUrl(stickerKey = stickerKey) != null) {
            Dispatchers.IO
        } else {
            Dispatchers.Default
        }
        value = withContext(context = dispatcher) {
            outlines.getOrPut(key = stickerKey) {
                loadStickerOutline(resources = resources, stickerKey = stickerKey)
            }
        }
    }
}

private fun loadStickerOutline(resources: Resources, stickerKey: String): StickerOutline {
    val path = stickerFilePath(stickerKey = stickerKey)
    val url = stickerUrl(stickerKey = stickerKey)
    val bitmap = when {
        path != null -> loadFileSticker(path = path)
        url != null -> loadRemoteSticker(url = url)
        else -> {
            val options = BitmapFactory.Options().apply { inScaled = false }
            BitmapFactory.decodeResource(
                resources,
                stickerDrawableRes(stickerKey = stickerKey),
                options
            )
        }
    } ?: return StickerOutline.Square
    val width = bitmap.width
    val height = bitmap.height
    val pixels = IntArray(size = width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

    // 각 행의 양 끝에 있는 불투명 픽셀의 모서리만으로 전체의 볼록 껍질을 만들 수 있다.
    val corners = buildList {
        for (y in 0 until height) {
            val row = y * width
            val first =
                (0 until width).firstOrNull { x -> pixels[row + x] ushr 24 != 0 } ?: continue
            val last = (width - 1 downTo first).first { x -> pixels[row + x] ushr 24 != 0 }
            for (cornerY in y..y + 1) {
                add(element = Offset(x = first.toFloat(), y = cornerY.toFloat()))
                add(element = Offset(x = last + 1f, y = cornerY.toFloat()))
            }
        }
    }
    if (corners.isEmpty()) return StickerOutline.Square

    // 이미지는 비율을 유지한 채 정사각 영역 가운데에 그려진다.
    val side = maxOf(a = width, b = height).toFloat()
    return StickerOutline(
        points = convexHull(points = corners).map { corner ->
            Offset(x = (corner.x - width / 2f) / side, y = (corner.y - height / 2f) / side)
        },
        image = StickerImageLuminance(
            size = Size(width = width / side, height = height / side),
            luminance = imageLuminance(pixels = pixels, width = width, height = height),
        ),
    )
}

/** Andrew의 monotone chain 알고리즘이다. */
private fun convexHull(points: List<Offset>): List<Offset> {
    val sorted = points.sortedWith(
        comparator = compareBy<Offset> { point -> point.x }.thenBy { point -> point.y },
    )

    fun half(source: List<Offset>): List<Offset> {
        val hull = mutableListOf<Offset>()
        source.forEach { point ->
            while (hull.size >= 2 && turn(
                    from = hull[hull.lastIndex - 1],
                    via = hull.last(),
                    to = point
                ) <= 0f
            ) {
                hull.removeAt(index = hull.lastIndex)
            }
            hull.add(element = point)
        }
        return hull.dropLast(n = 1)
    }

    return half(source = sorted) + half(source = sorted.asReversed())
}

private fun turn(from: Offset, via: Offset, to: Offset): Float =
    (via.x - from.x) * (to.y - from.y) - (via.y - from.y) * (to.x - from.x)
