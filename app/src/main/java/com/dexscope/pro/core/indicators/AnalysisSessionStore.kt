package com.dexscope.pro.core.indicators

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.dexscope.pro.core.session.SessionExport

object AnalysisSessionStore {
    private val _indicators = MutableStateFlow<List<IndicatorRecord>>(emptyList())
    val indicators: StateFlow<List<IndicatorRecord>> = _indicators.asStateFlow()
    private val _hasSession = MutableStateFlow(false)
    val hasSession: StateFlow<Boolean> = _hasSession.asStateFlow()
    private val _lastExport = MutableStateFlow<SessionExport?>(null)
    val lastExport: StateFlow<SessionExport?> = _lastExport.asStateFlow()

    fun publish(records: List<IndicatorRecord>) { _indicators.value = records; _hasSession.value = true }
    fun publishExport(export: SessionExport) { _lastExport.value = export }
    fun clear() { _indicators.value = emptyList(); _hasSession.value = false }
}
