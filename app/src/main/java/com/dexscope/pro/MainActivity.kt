package com.dexscope.pro

import android.net.Uri
import android.os.Bundle
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dexscope.pro.core.analysis.AnalysisState
import com.dexscope.pro.core.analysis.AnalysisViewModel
import com.dexscope.pro.core.analysis.FileResolver
import com.dexscope.pro.core.indicators.AnalysisSessionStore
import com.dexscope.pro.core.session.SessionRepository
import com.dexscope.pro.core.session.SessionShare
import com.dexscope.pro.ui.IndicatorBrowserScreen
import com.dexscope.pro.ui.SmaliBrowserScreen
import com.dexscope.pro.ui.theme.DexScopeTheme
import kotlinx.coroutines.delay

private val Navy = Color(0xFF0B1020)
private val Panel = Color(0xFF151D32)
private val Cyan = Color(0xFF32D5E7)
private val Amber = Color(0xFFFFB454)
private val Muted = Color(0xFF9BA9C8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DexScopeTheme { DexScopeApp() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DexScopeApp() {
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(1200); showSplash = false }
    if (showSplash) {
        SplashScreen()
        return
    }
    var selectedTab by remember { mutableStateOf(0) }
    val context = LocalContext.current
    val analysisViewModel: AnalysisViewModel = viewModel()
    val analysisState by analysisViewModel.state.collectAsState()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let { analysisViewModel.inspectAndExtract(FileResolver.copyToCache(context, it)) }
    }
    Scaffold(
        containerColor = Navy,
        topBar = { TopAppBar(title = { Text("DexScope Pro", fontWeight = FontWeight.Bold) }) },
        bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("التحليل", "Smali", "المؤشرات", "الإعدادات").forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(if (index == 0) Icons.Outlined.Analytics else if (index == 1) Icons.Outlined.Code else if (index == 2) Icons.Outlined.Link else Icons.Outlined.Security, label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            0 -> Dashboard(Modifier.padding(padding), analysisState) { launcher.launch(arrayOf("application/vnd.android.package-archive", "application/zip")) }
            1 -> SmaliBrowserScreen(Modifier.padding(padding))
            2 -> IndicatorBrowserScreen(Modifier.padding(padding))
            else -> SettingsScreen(Modifier.padding(padding))
        }
    }
}

@Composable
private fun Dashboard(modifier: Modifier = Modifier, state: AnalysisState, onPickFile: () -> Unit) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Spacer(Modifier.height(8.dp)); HeroCard(onPickFile) }
        item { SectionTitle("ملخص الجلسة", "آخر حزمة مفحوصة") }
        item { StatsGrid(state) }
        item { AnalysisStatus(state) }
        if (state is AnalysisState.Ready) {
            item { AnalysisSummaryCard(state) }
        }
        item { SectionTitle("محركات التحليل", "طبقات DexScope Pro") }
        items(analysisEngines) { EngineCard(it) }
        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
private fun HeroCard(onPickFile: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(58.dp).background(Cyan.copy(alpha = .15f), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                    Image(painterResource(com.dexscope.pro.R.drawable.dexscope_logo), "شعار DexScope Pro", modifier = Modifier.size(58.dp))
                }
                Spacer(Modifier.size(14.dp))
                Column {
                    Text("مختبر تحليل APK", color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("حلّل الحزمة بوضوح", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text("استخرج DEX، فكّه إلى Smali، واكتشف الكلمات والمؤشرات المرتبطة بالدوال والكلاسات.", color = Muted, lineHeight = 21.sp)
            Button(onClick = onPickFile, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Outlined.FolderZip, null)
                Spacer(Modifier.size(8.dp))
                Text("اختيار حزمة APK أو ZIP")
            }
        }
    }
}

@Composable
private fun StatsGrid(state: AnalysisState) {
    val summary = (state as? AnalysisState.Ready)?.summary
    val ready = state as? AnalysisState.Ready
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatCard("DEX", "${summary?.dexFiles?.size ?: 0}", Cyan, Modifier.weight(1f))
        StatCard("Classes", "${summary?.classes ?: 0}", Amber, Modifier.weight(1f))
        StatCard("مؤشرات", "${ready?.indicators?.size ?: 0}", Color(0xFFB79CFF), Modifier.weight(1f))
    }
}

@Composable
private fun AnalysisStatus(state: AnalysisState) {
    when (state) {
        AnalysisState.Idle -> Text("لم تبدأ جلسة تحليل بعد", color = Muted, fontSize = 12.sp)
        AnalysisState.Inspecting -> Text("جارٍ فحص الحزمة واستخراج ملفات DEX…", color = Cyan, fontSize = 12.sp)
        is AnalysisState.Error -> Text(state.message, color = Color(0xFFFF7777), fontSize = 12.sp)
        is AnalysisState.Ready -> Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF12352F)), shape = RoundedCornerShape(14.dp)) {
            Text("اكتمل التحليل: ${state.summary.sourceName} · ${state.extractedFiles.size} DEX · ${state.indicators.size} مؤشر", color = Color(0xFF8FF0BF), modifier = Modifier.padding(14.dp), fontSize = 12.sp)
        }
    }
}

@Composable
private fun AnalysisSummaryCard(state: AnalysisState.Ready) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("ملخص التحليل الفعلي", color = Cyan, fontWeight = FontWeight.Bold)
            Text("مستوى الخطر الأعلى: ${state.overallRisk}/100", color = if (state.overallRisk >= 60) Color(0xFFFF7777) else Amber, fontWeight = FontWeight.Bold)
            Text("تم ربط النتائج بالكلاسات والدوال ومصدر Smali. افتح تبويب المؤشرات لرؤية السطور ونسخها.", color = Muted, fontSize = 12.sp)
            state.indicators.take(5).forEach { indicator ->
                Text("• ${indicator.value} — ${indicator.kind.label} — ${indicator.locations.size} ارتباط", color = Color.White, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    Box(Modifier.fillMaxSize().background(Navy), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Image(painterResource(com.dexscope.pro.R.drawable.dexscope_logo), "شعار DexScope Pro", modifier = Modifier.size(220.dp))
            Text("DexScope Pro", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("APK · DEX · Smali · Analysis", color = Cyan, fontSize = 12.sp)
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, tint: Color, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, color = Muted, fontSize = 12.sp)
            Text(value, color = tint, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        }
    }
}

private data class Engine(val title: String, val description: String, val icon: @Composable () -> Unit, val tint: Color)
private val analysisEngines = listOf(
    Engine("محرك ZIP / APK", "فحص البنية واستخراج الموارد وملفات DEX", { Icon(Icons.Outlined.FolderZip, null) }, Cyan),
    Engine("محرك DEX → Smali", "تحويل bytecode إلى كود Smali قابل للتصفح", { Icon(Icons.Outlined.Code, null) }, Amber),
    Engine("محرك الكلمات والمؤشرات", "كشف URLs وPermissions وAPI calls والأنماط الحساسة", { Icon(Icons.Outlined.Search, null) }, Color(0xFFB79CFF))
)

@Composable
private fun EngineCard(engine: Engine) {
    Card(Modifier.fillMaxWidth().clickable { }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(engine.tint.copy(alpha = .14f), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides engine.tint) { engine.icon() }
            }
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(engine.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(engine.description, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
            }
            Icon(Icons.Outlined.ArrowForward, null, tint = Muted)
        }
    }
}

@Composable
private fun IndicatorsScreen(modifier: Modifier) {
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("مركز المؤشرات", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("ستظهر هنا العلاقات بين المؤشرات والدوال والكلاسات بعد تشغيل التحليل.", color = Muted)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { FilterChip(true, {}, { Text("الكل") }); FilterChip(false, {}, { Text("شبكة") }); FilterChip(false, {}, { Text("صلاحيات") }) }
        EmptyState("لا توجد نتائج بعد", "ابدأ باختيار ملف APK أو ZIP من لوحة التحليل.")
    }
}

@Composable
private fun SettingsScreen(modifier: Modifier) {
    val context = LocalContext.current
    val lastExport by AnalysisSessionStore.lastExport.collectAsState()
    var sessions by remember { mutableStateOf(SessionRepository.list(context)) }
    LaunchedEffect(lastExport) { sessions = SessionRepository.list(context) }
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("الإعدادات", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("DexScope Pro 0.1.0", color = Color.White, fontWeight = FontWeight.Bold)
                Text("تحليل محلي، قابل للتوسع، ويدعم RTL.", color = Muted)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("التقارير المحفوظة", color = Cyan, fontWeight = FontWeight.Bold)
                if (lastExport == null) {
                    Text("ستظهر تقارير JSON وHTML بعد أول تحليل مكتمل.", color = Muted, fontSize = 12.sp)
                } else {
                    Text("تم حفظ الجلسة: ${lastExport!!.sessionId}", color = Color.White, fontSize = 12.sp)
                    Text("JSON: ${lastExport!!.jsonFile}", color = Muted, fontSize = 10.sp)
                    Text("HTML: ${lastExport!!.htmlFile}", color = Muted, fontSize = 10.sp)
                }
            }
        }
        Text("الجلسات السابقة (${sessions.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        sessions.forEach { session ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(session.name, color = Cyan, fontWeight = FontWeight.Bold)
                    Text("JSON وHTML محفوظان محليًا", color = Muted, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SessionRepository.reportFile(session, "json")?.let { file -> Button(onClick = { SessionShare.share(context, file) }) { Text("مشاركة JSON") } }
                        SessionRepository.reportFile(session, "html")?.let { file -> Button(onClick = { SessionShare.share(context, file) }) { Text("مشاركة HTML") } }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, message: String) {
    Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(28.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.Analytics, null, tint = Cyan, modifier = Modifier.size(36.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.Bold)
            Text(message, color = Muted, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}
