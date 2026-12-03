package io.rebble.libpebblecommon.web

import co.touchlab.kermit.Logger
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.contentLength
import io.ktor.http.isSuccess
import io.ktor.utils.io.readAvailable
import io.rebble.libpebblecommon.connection.AppContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.io.IOException
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class FirmwareDownloader(
    private val httpClient: HttpClient,
    private val fwDir: Path,
) {
    private val logger = Logger.withTag("FirmwareDownloader")

    /** [onProgress] gets the downloaded fraction after each chunk, or null while the size is unknown. */
    suspend fun downloadFirmware(url: String, type: String, onProgress: (Float?) -> Unit = {}): Path? {
        logger.d { "downloadFirmware: $url" }
        return withTimeoutOr(30.seconds, {
            val path = Path(fwDir, "download.$type")
            SystemFileSystem.delete(path, mustExist = false)
            val response = try {
                httpClient.get(url)
            } catch (e: IOException) {
                logger.w(e) { "Error downloading fw: ${e.message}" }
                return@withTimeoutOr null
            }
            if (!response.status.isSuccess()) {
                logger.w("http call failed: $response")
                return@withTimeoutOr null
            }
            val total = response.contentLength()?.takeIf { it > 0 }
            val channel = response.bodyAsChannel()
            val buffer = ByteArray(64 * 1024)
            var read = 0L
            SystemFileSystem.sink(path).buffered().use { sink ->
                while (true) {
                    val n = channel.readAvailable(buffer, 0, buffer.size)
                    if (n < 0 || (n == 0 && channel.isClosedForRead)) break
                    if (n == 0) continue
                    sink.write(buffer, 0, n)
                    read += n
                    onProgress(total?.let { (read.toFloat() / it).coerceAtMost(1f) })
                }
            }
            logger.v { "Downloaded firmware to $path ($read bytes)" }
            path
        }) {
            logger.w { "downloadFirmware timed out" }
            null
        }
    }
}

internal expect fun getFirmwareDownloadDirectory(context: AppContext): Path

internal suspend fun <T> withTimeoutOr(timeout: Duration, block: suspend CoroutineScope.() -> T, onTimeout: () -> T): T {
    return try {
        withTimeout(timeout, block)
    } catch (e: TimeoutCancellationException) {
        onTimeout()
    }
}