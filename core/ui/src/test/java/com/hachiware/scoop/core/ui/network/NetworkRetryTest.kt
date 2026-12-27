package com.hachiware.scoop.core.ui.network

import com.hachiware.scoop.core.common.network.NonRetryableIOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.ProtocolException
import java.net.SocketTimeoutException
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLPeerUnverifiedException
import kotlin.random.Random

class NetworkRetryTest {
    private var callCount = 0
    private val waits = mutableListOf<Long>()

    @Test
    fun retriesUntilSuccess() {
        val result = retry(maxRetries = Int.MAX_VALUE) {
            if (callCount <= 8) throw SocketTimeoutException()
            "loaded"
        }

        assertEquals("loaded", result)
        assertEquals(9, callCount)
        assertEquals(8, waits.size)
    }

    @Test
    fun throwsLastErrorAfterMaxRetries() {
        val error = assertThrows(IOException::class.java) {
            retry(maxRetries = 2) { throw IOException("failure $callCount") }
        }

        assertEquals("failure 3", error.message)
        assertEquals(2, waits.size)
    }

    @Test
    fun permanentFailuresSkipBothRetryCallbackAndWait() {
        val failures = listOf(
            NonRetryableIOException(message = "invalid response", cause = IllegalArgumentException()),
            ProtocolException(),
            SSLHandshakeException("invalid certificate"),
            SSLPeerUnverifiedException("invalid host"),
        )
        failures.forEach { failure ->
            val error = assertThrows(IOException::class.java) {
                retry(maxRetries = 2) { throw failure }
            }
            assertSame(failure, error)
        }
        assertEquals(failures.size, callCount)
        assertTrue(waits.isEmpty())
    }

    @Test
    fun otherErrorsAreNotRetried() {
        assertThrows(IllegalStateException::class.java) {
            retry(maxRetries = Int.MAX_VALUE) { error(message = "bad response") }
        }

        assertEquals(1, callCount)
        assertTrue(waits.isEmpty())
    }

    @Test
    fun cancellationStopsRetrying() {
        assertThrows(CancellationException::class.java) {
            runBlocking {
                retryOnNetworkError(
                    maxRetries = Int.MAX_VALUE,
                    onRetry = { _, _ -> },
                    wait = { throw CancellationException("left screen") },
                    block = {
                        callCount++
                        throw IOException()
                    },
                )
            }
        }

        assertEquals(1, callCount)
    }

    @Test
    fun delayDoublesUpToThirtySecondsWithinJitter() {
        val expected = listOf(1_000L, 2_000L, 4_000L, 8_000L, 16_000L, 30_000L, 30_000L)
        val random = Random(seed = 0)

        expected.forEachIndexed { index, base ->
            repeat(times = 100) {
                val delay = retryDelayMillis(retryCount = index + 1, random = random)
                assertTrue("$base: $delay", delay in (base * 8 / 10)..(base * 12 / 10))
                assertTrue(delay <= 30_000L)
            }
        }
        assertTrue(retryDelayMillis(retryCount = Int.MAX_VALUE, random = random) in 24_000L..30_000L)
    }

    private fun <T> retry(maxRetries: Int, block: () -> T): T = runBlocking {
        retryOnNetworkError(
            maxRetries = maxRetries,
            onRetry = { _, retryCount -> assertEquals(callCount, retryCount) },
            wait = { millis -> waits += millis },
            block = {
                callCount++
                block()
            },
        )
    }
}
