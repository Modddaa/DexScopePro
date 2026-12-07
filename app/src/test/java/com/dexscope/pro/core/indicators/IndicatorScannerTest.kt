package com.dexscope.pro.core.indicators

import com.dexscope.pro.core.smali.DexModule
import com.dexscope.pro.core.smali.SmaliClassNode
import com.dexscope.pro.core.smali.SmaliMethodNode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IndicatorScannerTest {
    @Test
    fun detectsUrlIpApiAndSecretAndKeepsLocation() {
        val modules = listOf(
            DexModule(
                "classes.dex",
                listOf(
                    SmaliClassNode(
                        "Ldemo/Api;",
                        "Api",
                        listOf(
                            SmaliMethodNode(
                                "request(Ljava/lang/String;)Lokhttp3/Call;",
                                "request",
                                4,
                                "https://example.com 10.0.0.1 api_key"
                            )
                        )
                    )
                )
            )
        )
        val results = IndicatorScanner.scan(modules)
        assertTrue(results.any { it.kind == IndicatorKind.URL && it.value == "https://example.com" })
        assertTrue(results.any { it.kind == IndicatorKind.IP && it.value == "10.0.0.1" })
        assertTrue(results.any { it.kind == IndicatorKind.API })
        assertEquals("Api", results.first { it.kind == IndicatorKind.URL }.locations.first().className)
    }

    @Test
    fun manifestPermissionsAreHighSeverity() {
        val results = IndicatorScanner.scanManifestPermissions(listOf("android.permission.INTERNET"))
        assertEquals(Severity.HIGH, results.single().severity)
    }
}
