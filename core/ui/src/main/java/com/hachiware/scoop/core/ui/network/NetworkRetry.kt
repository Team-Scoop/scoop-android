package com.hachiware.scoop.core.ui.network

import com.hachiware.scoop.core.common.network.NonRetryableIOException
import kotlinx.coroutines.delay
import java.io.IOException
import java.net.ProtocolException
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLPeerUnverifiedException
import kotlin.random.Random

private const val FirstDelayMillis = 1_000L
private const val MaxDelayMillis = 30_000L
private const val JitterRatio = 0.2

/**
 * 타임아웃이나 연결 실패([IOException])면 간격을 1초부터 두 배씩, 최대 30초까지 늘려 가며 [block]을 다시 실행한다.
 *
 * [NonRetryableIOException]과 프로토콜 및 TLS 인증 오류는 바로 던진다. 대기 중 코루틴이 취소되면 재시도도 멈춘다.
 *
 * @param maxRetries 첫 시도를 뺀 재시도 횟수. 모두 실패하면 마지막 예외를 던진다. 기본값은 성공할 때까지 재시도한다.
 * @param onRetry 재시도를 기다리기 전에 실패한 원인과 몇 번째 재시도인지 알린다.
 */
suspend fun <T> retryOnNetworkError(
    maxRetries: Int = Int.MAX_VALUE,
    onRetry: (cause: IOException, retryCount: Int) -> Unit = { _, _ -> },
    block: suspend () -> T,
): T = retryOnNetworkError(
    maxRetries = maxRetries,
    onRetry = onRetry,
    wait = { millis -> delay(timeMillis = millis) },
    block = block,
)

internal suspend fun <T> retryOnNetworkError(
    maxRetries: Int,
    onRetry: (cause: IOException, retryCount: Int) -> Unit,
    wait: suspend (Long) -> Unit,
    block: suspend () -> T,
): T {
    var retryCount = 0
    while (true) {
        try {
            return block()
        } catch (exception: IOException) {
            if (retryCount >= maxRetries || !exception.isRetryable()) throw exception
            retryCount++
            onRetry(exception, retryCount)
        }
        wait(retryDelayMillis(retryCount = retryCount))
    }
}

private fun IOException.isRetryable(): Boolean =
    this !is NonRetryableIOException && this !is ProtocolException &&
        this !is SSLHandshakeException && this !is SSLPeerUnverifiedException

/** 여러 기기의 요청이 한꺼번에 몰리지 않도록 간격을 앞뒤로 20%까지 흩뜨린다. */
internal fun retryDelayMillis(retryCount: Int, random: Random = Random.Default): Long {
    // 30초에 닿은 뒤로는 더 곱하지 않아 값이 넘치지 않는다.
    var delayMillis = FirstDelayMillis
    repeat(times = (retryCount - 1).coerceIn(range = 0..5)) { delayMillis *= 2 }
    val baseMillis = delayMillis.coerceAtMost(maximumValue = MaxDelayMillis)
    val jitter = random.nextDouble(from = -JitterRatio, until = JitterRatio)
    return (baseMillis * (1 + jitter)).toLong().coerceAtMost(maximumValue = MaxDelayMillis)
}
