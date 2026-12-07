package com.dexscope.pro.core.smali

import java.io.File

object SmaliParser {
    private val classPattern = Regex("^\\.class.*? L(.+);$")
    private val methodPattern = Regex("^\\.method.*? (.+)$")

    fun parseDirectory(root: File): List<SmaliClassNode> = root.walkTopDown()
        .filter { it.isFile && it.extension == "smali" }
        .mapNotNull { parseFile(it) }
        .toList()

    private fun parseFile(file: File): SmaliClassNode? {
        val lines = file.readLines()
        val descriptor = lines.firstNotNullOfOrNull { classPattern.find(it)?.groupValues?.get(1)?.let { value -> "L$value;" } } ?: return null
        val methods = lines.mapIndexedNotNull { index, line ->
            methodPattern.find(line)?.groupValues?.get(1)?.let { declaration ->
                val signature = declaration.trim().substringAfterLast(' ')
                val end = lines.drop(index + 1).indexOfFirst { it.trim() == ".end method" }.let { if (it < 0) lines.lastIndex else index + it + 1 }
                SmaliMethodNode(signature, signature.substringBefore('('), end - index + 1, lines.subList(index, end + 1).joinToString("\\n"))
            }
        }
        return SmaliClassNode(descriptor, descriptor.substringAfterLast('/').removeSuffix(";"), methods)
    }

    private fun countMethodLines(lines: List<String>, start: Int): Int {
        val end = lines.drop(start + 1).indexOfFirst { it.trim() == ".end method" }
        return if (end < 0) lines.size - start else end + 1
    }
}
