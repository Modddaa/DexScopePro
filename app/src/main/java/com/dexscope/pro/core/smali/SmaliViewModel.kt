package com.dexscope.pro.core.smali

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SmaliBrowserState(val modules: List<DexModule> = demoModules(), val query: String = "", val selectedClass: String? = null)

class SmaliViewModel : ViewModel() {
    private val _state = MutableStateFlow(SmaliBrowserState())
    val state: StateFlow<SmaliBrowserState> = _state.asStateFlow()

    fun setQuery(query: String) { _state.value = _state.value.copy(query = query) }
    fun selectClass(descriptor: String) { _state.value = _state.value.copy(selectedClass = descriptor) }

    fun filteredModules(): List<DexModule> {
        val query = _state.value.query.trim().lowercase()
        if (query.isBlank()) return _state.value.modules
        return _state.value.modules.mapNotNull { module ->
            val classes = module.classes.mapNotNull { klass ->
                val methods = klass.methods.filter { it.signature.lowercase().contains(query) }
                if (klass.simpleName.lowercase().contains(query) || methods.isNotEmpty()) klass.copy(methods = if (methods.isEmpty()) klass.methods else methods) else null
            }
            if (classes.isNotEmpty()) module.copy(classes = classes) else null
        }
    }
}

private fun demoModules() = listOf(
    DexModule("classes.dex", listOf(
        SmaliClassNode("Lcom/example/MainActivity;", "MainActivity", listOf(
            SmaliMethodNode("onCreate(Landroid/os/Bundle;)V", "onCreate", 42, ".method protected onCreate(Landroid/os/Bundle;)V\\n    .locals 2\\n    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V\\n    return-void\\n.end method"),
            SmaliMethodNode("loadConfig()Ljava/lang/String;", "loadConfig", 18, ".method private loadConfig()Ljava/lang/String;\\n    .locals 1\\n    const-string v0, \"https://api.example.com/v1/config\"\\n    return-object v0\\n.end method")
        )),
        SmaliClassNode("Lcom/example/net/ApiClient;", "ApiClient", listOf(
            SmaliMethodNode("request(Ljava/lang/String;)Lokhttp3/Call;", "request", 31, ".method public request(Ljava/lang/String;)Lokhttp3/Call;\\n    .locals 2\\n    invoke-virtual {p0, p1}, Lcom/example/net/ApiClient;->buildHeaders()Ljava/util/Map;\\n    return-object v0\\n.end method"),
            SmaliMethodNode("buildHeaders()Ljava/util/Map;", "buildHeaders", 15, ".method private buildHeaders()Ljava/util/Map;\\n    .locals 1\\n    const-string v0, \"authorization\"\\n    return-object v0\\n.end method")
        ))
    )),
    DexModule("classes2.dex", listOf(
        SmaliClassNode("Lcom/example/security/TokenStore;", "TokenStore", listOf(
            SmaliMethodNode("getToken()Ljava/lang/String;", "getToken", 12, ".method public getToken()Ljava/lang/String;\\n    .locals 1\\n    const-string v0, \"api_key\"\\n    return-object v0\\n.end method")
        ))
    ))
)
