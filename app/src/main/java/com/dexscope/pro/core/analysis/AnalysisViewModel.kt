package com.dexscope.pro.core.analysis

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dexscope.pro.core.control.AnalysisController
import com.dexscope.pro.core.indicators.RealIndicatorPipeline
import java.io.File
import java.util.zip.ZipFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface AnalysisState {
    data object Idle : AnalysisState
    data object Inspecting : AnalysisState
    data class Ready(val summary: PackageSummary, val extractedFiles: List<File>) : AnalysisState
    data class Error(val message: String) : AnalysisState
}

class AnalysisViewModel(application: Application) : AndroidViewModel(application) {
    private val controller = AnalysisController(application)
    private val _state = MutableStateFlow<AnalysisState>(AnalysisState.Idle)
    val state: StateFlow<AnalysisState> = _state.asStateFlow()

    fun inspectAndExtract(source: File) {
        viewModelScope.launch {
            _state.value = AnalysisState.Inspecting
            _state.value = runCatching { withContext(Dispatchers.IO) { inspect(source) } }
                .fold(
                    onSuccess = { AnalysisState.Ready(it.first, it.second) },
                    onFailure = { AnalysisState.Error(it.message ?: "تعذر تحليل الملف") }
                )
        }
    }

    private fun inspect(source: File): Pair<PackageSummary, List<File>> {
        require(source.extension.lowercase() in setOf("apk", "zip")) { "اختر ملف APK أو ZIP صالحًا" }
        val sessionDir = File(getApplication<Application>().cacheDir, "sessions/${source.nameWithoutExtension}").apply { mkdirs() }
        val extracted = mutableListOf<File>()
        var totalClasses = 0
            ZipFile(source).use { zip ->
            zip.entries().asSequence().filter { !it.isDirectory && it.name.matches(Regex("classes(\\d*)?\\.dex")) }.forEach { entry ->
                val target = File(sessionDir, entry.name.substringAfterLast('/'))
                zip.getInputStream(entry).use { input -> target.outputStream().use { output -> input.copyTo(output) } }
                extracted += target
            }
            totalClasses = zip.entries().asSequence().count { it.name.endsWith(".class") }
            }
            val keywords = getApplication<Application>().assets.open("keyword_catalog.txt").bufferedReader().useLines { lines -> lines.toList() }
            val indicators = RealIndicatorPipeline.analyze(source, extracted, sessionDir, keywords)
            val summary = PackageSummary(
            sourceName = source.name,
            sizeBytes = source.length(),
            dexFiles = extracted.map { DexFileInfo(it.name, it.length()) },
            classes = totalClasses,
                methods = 0
            )
            controller.publishCompletedAnalysis(summary, indicators)
            return summary to extracted
    }
}
