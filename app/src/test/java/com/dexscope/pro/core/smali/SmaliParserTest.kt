package com.dexscope.pro.core.smali

import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmaliParserTest {
    @Test
    fun parsesClassMethodAndFullSource() {
        val dir = Files.createTempDirectory("smali-test").toFile()
        val file = dir.resolve("Demo.smali")
        file.writeText(".class public Ldemo/Demo;\n.method public run()V\n    return-void\n.end method\n")
        val result = SmaliParser.parseDirectory(dir)
        assertEquals("Demo", result.single().simpleName)
        assertEquals("run", result.single().methods.single().name)
        assertTrue(result.single().methods.single().source.contains("return-void"))
    }
}
