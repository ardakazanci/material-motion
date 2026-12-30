package io.github.ardakazanci.materialmotion.sample

import android.graphics.Bitmap
import android.graphics.Rect
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Encodes frames as an animated WebP that repeats forever.
 *
 * Each frame only stores the area that changed since the previous one, and a frame without changes
 * makes the previous one last longer. That keeps recordings of a mostly still screen small.
 *
 * See the [container specification](https://developers.google.com/speed/webp/docs/riff_container).
 */
internal class AnimatedWebP(private val width: Int, private val height: Int) {
    private val frames = mutableListOf<Frame>()
    private var previousPixels: IntArray? = null

    fun addFrame(bitmap: Bitmap, durationMillis: Int) {
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val changed = changedArea(previousPixels, pixels)
        if (changed == null) {
            frames.last().durationMillis += durationMillis
        } else {
            frames += Frame(changed, bitmap.encodeArea(changed), durationMillis)
            previousPixels = pixels
        }
    }

    fun encode(): ByteArray {
        val chunks = ByteArrayOutputStream().apply {
            writeChunk("VP8X") {
                writeInt(AnimationFlag)
                writeInt24(width - 1)
                writeInt24(height - 1)
            }
            writeChunk("ANIM") {
                writeInt(0) // Background color
                writeInt16(0) // Repeat forever
            }
            frames.forEach { frame ->
                writeChunk("ANMF") {
                    writeInt24(frame.area.left / 2)
                    writeInt24(frame.area.top / 2)
                    writeInt24(frame.area.width() - 1)
                    writeInt24(frame.area.height() - 1)
                    writeInt24(frame.durationMillis)
                    write(ReplacePixelsFlag)
                    write(frame.image)
                }
            }
        }
        return ByteArrayOutputStream().apply {
            writeChunk("RIFF") {
                write("WEBP".toByteArray())
                write(chunks.toByteArray())
            }
        }.toByteArray()
    }

    /** Returns null if nothing changed. The left and top are even, as the format requires. */
    private fun changedArea(before: IntArray?, after: IntArray): Rect? {
        if (before == null) return Rect(0, 0, width, height)
        val changed = after.indices.filter { before[it] != after[it] }
        if (changed.isEmpty()) return null
        val left = changed.minOf { it % width }
        val top = changed.first() / width
        return Rect(
            left - left % 2,
            top - top % 2,
            changed.maxOf { it % width } + 1,
            changed.last() / width + 1,
        )
    }

    private class Frame(val area: Rect, val image: ByteArray, var durationMillis: Int)

    private companion object {
        const val AnimationFlag = 0x02
        const val ReplacePixelsFlag = 0x02
    }
}

/** Returns the image chunk of [area], without the file header and color profile around it. */
private fun Bitmap.encodeArea(area: Rect): ByteArray {
    val file = ByteArrayOutputStream()
    Bitmap.createBitmap(this, area.left, area.top, area.width(), area.height())
        .compress(Bitmap.CompressFormat.WEBP_LOSSY, Quality, file)
    return file.toByteArray().findChunk("VP8 ")
}

private fun ByteArray.findChunk(name: String): ByteArray {
    val buffer = ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN)
    var start = FileHeaderSize
    while (start < size) {
        val contentSize = buffer.getInt(start + 4)
        val end = start + ChunkHeaderSize + contentSize + contentSize % 2
        if (String(this, start, 4) == name) return copyOfRange(start, end)
        start = end
    }
    error("No \"$name\" chunk in the encoded image")
}

private const val Quality = 80
private const val FileHeaderSize = 12
private const val ChunkHeaderSize = 8

private fun ByteArrayOutputStream.writeChunk(
    name: String,
    content: ByteArrayOutputStream.() -> Unit,
) {
    val bytes = ByteArrayOutputStream().apply(content).toByteArray()
    write(name.toByteArray())
    writeInt(bytes.size)
    write(bytes)
    if (bytes.size % 2 == 1) write(0)
}

private fun ByteArrayOutputStream.writeInt16(value: Int) = writeLittleEndian(value, byteCount = 2)

private fun ByteArrayOutputStream.writeInt24(value: Int) = writeLittleEndian(value, byteCount = 3)

private fun ByteArrayOutputStream.writeInt(value: Int) = writeLittleEndian(value, byteCount = 4)

private fun ByteArrayOutputStream.writeLittleEndian(value: Int, byteCount: Int) =
    repeat(byteCount) { write(value shr (8 * it)) }
