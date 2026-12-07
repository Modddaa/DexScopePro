package com.dexscope.pro.core.indicators

import org.junit.Assert.assertTrue
import org.junit.Test

class BinaryAndroidManifestReaderTest {
    @Test
    fun invalidBytesReturnEmptyInsteadOfCrashing() {
        assertTrue(BinaryAndroidManifestReader.readPermissions(byteArrayOf(1, 2, 3)).isEmpty())
    }
}
