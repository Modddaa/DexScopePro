package com.dexscope.pro.core.indicators

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.ZipFile

/** Minimal Android ResXMLTree reader focused on uses-permission entries. */
object BinaryAndroidManifestReader {
    private const val RES_STRING_POOL_TYPE = 0x0001
    private const val RES_XML_START_ELEMENT_TYPE = 0x0102
    private const val UTF8_FLAG = 0x00000100

    fun readPermissions(bytes: ByteArray): List<String> = runCatching {
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val strings = readStringPool(buffer)
        val permissions = linkedSetOf<String>()
        while (buffer.remaining() >= 8) {
            val chunkStart = buffer.position()
            val type = u16(buffer)
            val headerSize = u16(buffer)
            val chunkSize = buffer.int
            if (chunkSize < headerSize || chunkSize > bytes.size - chunkStart || chunkSize < 8) break
            if (type == RES_XML_START_ELEMENT_TYPE && headerSize >= 16 && chunkSize >= 36) {
                buffer.position(chunkStart + 16)
                val nameIndex = buffer.int
                val attributeStart = u16(buffer)
                val attributeSize = u16(buffer)
                val attributeCount = u16(buffer)
                buffer.position(chunkStart + headerSize)
                val elementName = strings.getOrNull(nameIndex)
                if (elementName == "uses-permission" && attributeSize >= 20) {
                    repeat(attributeCount) {
                        if (buffer.position() + attributeSize > chunkStart + chunkSize) return@repeat
                        val namespace = buffer.int
                        val attrName = strings.getOrNull(buffer.int)
                        val rawValue = strings.getOrNull(buffer.int)
                        buffer.position(buffer.position() + 2)
                        buffer.get()
                        val dataType = buffer.get().toInt() and 0xFF
                        val data = buffer.int
                        if (attrName == "name") {
                            val value = rawValue ?: if (dataType == 0x03) strings.getOrNull(data) else null
                            if (value?.startsWith("android.permission.") == true) permissions += value
                        }
                        val consumed = 20
                        if (attributeSize > consumed) buffer.position(buffer.position() + attributeSize - consumed)
                    }
                }
            }
            buffer.position(chunkStart + chunkSize)
        }
        permissions.toList()
    }.getOrDefault(emptyList())

    private fun readStringPool(buffer: ByteBuffer): List<String> {
        val start = buffer.position()
        val type = u16(buffer); val headerSize = u16(buffer); val size = buffer.int
        if (type != RES_STRING_POOL_TYPE) return emptyList()
        val stringCount = buffer.int
        buffer.int // styleCount
        val flags = buffer.int
        val stringsStart = buffer.int
        buffer.int // stylesStart
        val offsets = IntArray(stringCount) { buffer.int }
        val utf8 = (flags and UTF8_FLAG) != 0
        return offsets.map { offset ->
            val saved = buffer.position()
            buffer.position(start + stringsStart + offset)
            val value = if (utf8) readUtf8(buffer) else readUtf16(buffer)
            buffer.position(saved)
            value
        }
    }

    private fun readUtf8(buffer: ByteBuffer): String {
        readLength8(buffer); val length = readLength8(buffer)
        val bytes = ByteArray(length); buffer.get(bytes); buffer.get()
        return bytes.toString(Charsets.UTF_8)
    }

    private fun readUtf16(buffer: ByteBuffer): String {
        val length = readLength16(buffer); val bytes = ByteArray(length * 2); buffer.get(bytes); buffer.short
        return bytes.toString(Charsets.UTF_16LE)
    }

    private fun readLength8(buffer: ByteBuffer): Int { val value = buffer.get().toInt() and 0xFF; return if (value and 0x80 != 0) ((value and 0x7F) shl 8) or (buffer.get().toInt() and 0xFF) else value }
    private fun readLength16(buffer: ByteBuffer): Int { val value = buffer.short.toInt() and 0xFFFF; return if (value and 0x8000 != 0) ((value and 0x7FFF) shl 16) or (buffer.short.toInt() and 0xFFFF) else value }
    private fun u16(buffer: ByteBuffer): Int = buffer.short.toInt() and 0xFFFF
}
