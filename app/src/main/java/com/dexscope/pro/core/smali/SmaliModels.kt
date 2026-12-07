package com.dexscope.pro.core.smali

data class DexModule(val name: String, val classes: List<SmaliClassNode>)
data class SmaliClassNode(val descriptor: String, val simpleName: String, val methods: List<SmaliMethodNode>)
data class SmaliMethodNode(val signature: String, val name: String, val lineCount: Int, val source: String = "")
