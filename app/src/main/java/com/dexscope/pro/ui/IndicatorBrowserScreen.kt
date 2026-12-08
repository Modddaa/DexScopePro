package com.dexscope.pro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dexscope.pro.core.indicators.IndicatorKind
import com.dexscope.pro.core.indicators.IndicatorExplanationEngine
import com.dexscope.pro.core.indicators.IndicatorRecord
import com.dexscope.pro.core.indicators.IndicatorViewModel

private val Navy = Color(0xFF0B1020)
private val Panel = Color(0xFF151D32)
private val Cyan = Color(0xFF32D5E7)
private val Muted = Color(0xFF9BA9C8)
private val High = Color(0xFFFF7777)

@Composable
fun IndicatorBrowserScreen(modifier: Modifier = Modifier, viewModel: IndicatorViewModel = viewModel()) {
    val query by viewModel.query.collectAsState()
    val kind by viewModel.kind.collectAsState()
    val records = remember(query, kind) { viewModel.filtered() }
    var selected by remember { mutableStateOf<IndicatorRecord?>(null) }
    LazyColumn(modifier.fillMaxSize().background(Navy).padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
        item {
            Text("مركز المؤشرات", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("الروابط والصلاحيات والارتباطات داخل الكود", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp, bottom = 12.dp))
            OutlinedTextField(value = query, onValueChange = viewModel::setQuery, modifier = Modifier.fillMaxWidth(), placeholder = { Text("ابحث في المؤشرات والمواقع") }, leadingIcon = { Icon(Icons.Outlined.Search, null) }, singleLine = true, shape = RoundedCornerShape(14.dp))
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = kind == null, onClick = { viewModel.setKind(null) }, label = { Text("الكل") })
                IndicatorKind.entries.forEach { option -> FilterChip(selected = kind == option, onClick = { viewModel.setKind(if (kind == option) null else option) }, label = { Text(option.label) }) }
            }
        }
        item { Text("${records.size} نتائج مرتبطة", color = Cyan, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp)) }
        selected?.let { detail -> item { IndicatorDetailCard(detail) } }
        items(records) { record -> IndicatorCard(record) { selected = record } }
    }
}

@Composable
private fun IndicatorCard(record: IndicatorRecord, onClick: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Link, null, tint = Cyan, modifier = Modifier.size(19.dp))
                Spacer(Modifier.size(8.dp))
                Text(record.value, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                AssistChip(onClick = {}, label = { Text(record.kind.label, fontSize = 10.sp) })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("الخطورة: ${record.severity.label}", color = if (record.severity.name == "HIGH") High else Muted, fontSize = 11.sp)
                Text("${record.locations.size} ارتباط", color = Muted, fontSize = 11.sp)
            }
            record.locations.take(2).forEach { location ->
                Text("${location.dexFile}  ›  ${location.className}.${location.methodName}()", color = Color(0xFFBDEFF4), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun IndicatorDetailCard(record: IndicatorRecord) {
    val explanation = IndicatorExplanationEngine.explain(record)
    val clipboard = LocalClipboardManager.current
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF19304A)), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("تفاصيل المؤشر", color = Cyan, fontWeight = FontWeight.Bold)
            Text(record.value, color = Color.White, fontSize = 14.sp)
            Button(onClick = { clipboard.setText(AnnotatedString(record.value)) }) { Text("نسخ القيمة") }
            Text("النوع: ${record.kind.label}  ·  الخطورة: ${record.severity.label}", color = Color(0xFFBDEFF4), fontSize = 12.sp)
            Text("ماذا يعني؟", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(explanation.meaning, color = Color.White, fontSize = 12.sp, lineHeight = 18.sp)
            Text("درجة المخاطر التقديرية: ${explanation.riskScore}/100", color = if (explanation.riskScore >= 60) High else Color(0xFFFFD166), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text("ماذا أفحص بعد ذلك؟", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(explanation.recommendation, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
            Text("الارتباطات", color = Muted, fontSize = 11.sp)
            record.locations.forEach { location ->
                Text("${location.dexFile} › ${location.className}.${location.methodName}()${location.lineNumber?.let { " — سطر $it" } ?: ""}", color = Color.White, fontSize = 11.sp)
                location.lineText?.let { sourceLine ->
                    Text(sourceLine, color = Color(0xFFFFD166), fontSize = 10.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                    Button(onClick = { clipboard.setText(AnnotatedString(sourceLine)) }) { Text("نسخ سطر Smali") }
                }
            }
        }
    }
}
