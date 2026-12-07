package com.dexscope.pro.core.indicators

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class IndicatorViewModel : ViewModel() {
    private val demo = demoIndicators()
    private var live: List<IndicatorRecord> = emptyList()
    private var hasLiveSession = false
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()
    private val _kind = MutableStateFlow<IndicatorKind?>(null)
    val kind: StateFlow<IndicatorKind?> = _kind.asStateFlow()

    fun setQuery(value: String) { _query.value = value }
    fun setKind(value: IndicatorKind?) { _kind.value = value }
    init {
        viewModelScope.launch {
            AnalysisSessionStore.indicators.collect { live = it }
        }
        viewModelScope.launch {
            AnalysisSessionStore.hasSession.collect { hasLiveSession = it }
        }
    }

    fun filtered(): List<IndicatorRecord> {
        val all = if (hasLiveSession) live else demo
        return all.filter { item ->
        val matchesKind = _kind.value == null || item.kind == _kind.value
        val matchesQuery = _query.value.isBlank() || item.value.contains(_query.value, ignoreCase = true) || item.locations.any { it.className.contains(_query.value, true) || it.methodName.contains(_query.value, true) }
        matchesKind && matchesQuery
        }
    }
}

private fun demoIndicators() = listOf(
    IndicatorRecord("https://api.example.com/v1/config", IndicatorKind.URL, Severity.MEDIUM, listOf(IndicatorLocation("classes.dex", "ApiClient", "request"))),
    IndicatorRecord("10.0.2.2:8080", IndicatorKind.IP, Severity.MEDIUM, listOf(IndicatorLocation("classes.dex", "ApiClient", "request"))),
    IndicatorRecord("android.permission.INTERNET", IndicatorKind.PERMISSION, Severity.HIGH, listOf(IndicatorLocation("AndroidManifest.xml", "manifest", "permission"))),
    IndicatorRecord("Lokhttp3/Call;", IndicatorKind.API, Severity.LOW, listOf(IndicatorLocation("classes.dex", "ApiClient", "request"))),
    IndicatorRecord("api_key", IndicatorKind.SECRET, Severity.HIGH, listOf(IndicatorLocation("classes2.dex", "TokenStore", "getToken")))
)
