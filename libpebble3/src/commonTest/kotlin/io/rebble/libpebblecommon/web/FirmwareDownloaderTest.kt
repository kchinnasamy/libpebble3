package io.rebble.libpebblecommon.web

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteChannel
import io.ktor.utils.io.writeFully
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.files.SystemTemporaryDirectory
import kotlinx.io.readByteArray
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

class FirmwareDownloaderTest {
    /** The downloader's timeout must run on real time, else the test scheduler skips straight to it. */
    private fun runRealTime(block: suspend () -> Unit) = runTest { withContext(Dispatchers.Default) { block() } }

    private val body = ByteArray(300_000) { (it % 251).toByte() }
    private val dir = Path(SystemTemporaryDirectory, "fw-downloader-test").also { SystemFileSystem.createDirectories(it) }

    private fun downloader(contentLength: Boolean) = FirmwareDownloader(
        HttpClient(MockEngine {
            val headers = if (contentLength) headersOf(HttpHeaders.ContentLength, body.size.toString()) else headersOf()
            respond(body, HttpStatusCode.OK, headers)
        }),
        dir,
    )

    @Test
    fun streamsTheFileAndReportsProgressUpToOne() = runRealTime {
        val progress = mutableListOf<Float?>()
        val path = downloader(contentLength = true).downloadFirmware("https://example.org/fw.pbz", "pbz") { progress += it }
        assertNotNull(path)
        assertContentEquals(body, SystemFileSystem.source(path).buffered().readByteArray())
        assertTrue(progress.size > 1, "chunked: $progress")
        assertTrue(progress.all { it != null })
        assertEquals(1f, progress.last())
        assertTrue(progress.zipWithNext().all { (a, b) -> a!! <= b!! }, "monotonic: $progress")
    }

    @Test
    fun unknownLengthStillDownloadsWithNullProgress() = runRealTime {
        val progress = mutableListOf<Float?>()
        val path = downloader(contentLength = false).downloadFirmware("https://example.org/fw.pbz", "pbz") { progress += it }
        assertNotNull(path)
        assertContentEquals(body, SystemFileSystem.source(path).buffered().readByteArray())
        assertTrue(progress.isNotEmpty())
        progress.forEach { assertNull(it) }
    }

    @Test
    fun httpFailureGivesNull() = runRealTime {
        val d = FirmwareDownloader(HttpClient(MockEngine { respond("nope", HttpStatusCode.NotFound) }), dir)
        assertNull(d.downloadFirmware("https://example.org/missing.pbz", "pbz"))
    }

    @Test
    fun stalledBodyGivesUpAfterTheIdleTimeout() = runRealTime {
        val stalled = ByteChannel(autoFlush = true)
        stalled.writeFully(body, 0, 1000) // some data arrives, then nothing
        val d = FirmwareDownloader(
            HttpClient(MockEngine { respond(stalled, HttpStatusCode.OK, headersOf(HttpHeaders.ContentLength, body.size.toString())) }),
            dir,
            idleTimeout = 300.milliseconds,
        )
        val started = TimeSource.Monotonic.markNow()
        assertNull(d.downloadFirmware("https://example.org/stall.pbz", "pbz"))
        assertTrue(started.elapsedNow() < 10.seconds, "gave up on the idle timeout, not much later")
        assertTrue(!SystemFileSystem.exists(Path(dir, "download.pbz")), "partial file removed")
    }
}
