package com.dexscope.pro.core.control

import android.content.Context
import com.dexscope.pro.core.analysis.AnalysisState
import com.dexscope.pro.core.analysis.PackageSummary
import com.dexscope.pro.core.indicators.AnalysisSessionStore
import com.dexscope.pro.core.indicators.IndicatorRecord
import com.dexscope.pro.core.session.SessionExport
import com.dexscope.pro.core.session.SessionRepository
import java.io.File

/** Orchestrates package analysis outputs without coupling UI to individual engines. */
class AnalysisController(private val context: Context) {
    data class ControlSnapshot(
        val state: AnalysisState,
        val indicators: List<IndicatorRecord>,
        val latestExport: SessionExport?
    )

    fun publishCompletedAnalysis(summary: PackageSummary, indicators: List<IndicatorRecord>): SessionExport {
        AnalysisSessionStore.publish(indicators)
        val export = SessionRepository.save(context, summary, indicators)
        AnalysisSessionStore.publishExport(export)
        return export
    }

    fun clearSession() {
        AnalysisSessionStore.clear()
    }

    fun savedSessionCount(): Int = SessionRepository.list(context).size

    fun reportFile(session: File, extension: String): File? = SessionRepository.reportFile(session, extension)
}
