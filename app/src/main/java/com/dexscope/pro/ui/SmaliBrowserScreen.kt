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
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dexscope.pro.core.smali.DexModule
import com.dexscope.pro.core.smali.SmaliViewModel
import com.dexscope.pro.core.smali.SmaliMethodNode

private val Navy = Color(0xFF0B1020)
private val Panel = Color(0xFF151D32)
private val Cyan = Color(0xFF32D5E7)
private val Muted = Color(0xFF9BA9C8)

@Composable
fun SmaliBrowserScreen(modifier: Modifier = Modifier, viewModel: SmaliViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    val modules = remember(state.query, state.modules) { viewModel.filteredModules() }
    var selectedMethod by remember { mutableStateOf<SmaliMethodNode?>(null) }
    LazyColumn(modifier.fillMaxSize().background(Navy).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("متصفح DEX وSmali", color = Color.White, fontSize = 24.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Text("الكلاسات والدوال المستخرجة من الحزمة", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp, bottom = 12.dp))
            OutlinedTextField(value = state.query, onValueChange = viewModel::setQuery, modifier = Modifier.fillMaxWidth(), placeholder = { Text("ابحث عن كلاس أو دالة") }, leadingIcon = { Icon(Icons.Outlined.Search, null) }, singleLine = true, shape = RoundedCornerShape(14.dp))
        }
        modules.forEach { module ->
            item { DexModuleHeader(module) }
            items(module.classes) { klass ->
                Card(Modifier.fillMaxWidth().clickable { viewModel.selectClass(klass.descriptor) }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Code, null, tint = Cyan, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.size(9.dp))
                            Column {
                                Text(klass.simpleName, color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                                Text(klass.descriptor, color = Muted, fontSize = 11.sp)
                            }
                        }
                        klass.methods.forEach { method ->
                            Row(Modifier.fillMaxWidth().background(Color(0xFF0F1629), RoundedCornerShape(10.dp)).clickable { selectedMethod = method }.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(method.signature, color = Color(0xFFBDEFF4), fontSize = 11.sp, modifier = Modifier.weight(1f))
                                Text("${method.lineCount} سطر", color = Muted, fontSize = 10.sp)
                            }
                            if (selectedMethod == method) {
                                Column(Modifier.fillMaxWidth().background(Color(0xFF080D18), RoundedCornerShape(10.dp)).padding(12.dp)) {
                                    Text("مصدر Smali الكامل", color = Cyan, fontSize = 11.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                    Text(method.source, color = Color(0xFFD9E2FF), fontSize = 10.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, modifier = Modifier.padding(top = 8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DexModuleHeader(module: DexModule) {
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(module.name, color = Cyan, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Text("${module.classes.size} كلاسات", color = Muted, fontSize = 12.sp)
    }
}
