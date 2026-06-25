package com.thecourt.game.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.thecourt.game.ui.components.BoardNode
import com.thecourt.game.ui.components.ChoiceChip
import com.thecourt.game.ui.components.CourtScaffold
import com.thecourt.game.ui.components.PrimaryAction
import com.thecourt.game.ui.components.ScreenColumn
import com.thecourt.game.ui.components.SecondaryAction
import com.thecourt.game.ui.components.SectionCard
import com.thecourt.game.ui.navigation.Routes
import com.thecourt.game.ui.viewmodel.MainViewModel

@Composable
fun BoardScreen(navController: NavController, viewModel: MainViewModel, caseId: Int) {
    LaunchedEffect(caseId) { viewModel.selectCase(caseId) }
    val suspects by viewModel.suspects(caseId).collectAsState(initial = emptyList())
    val evidence by viewModel.evidence(caseId).collectAsState(initial = emptyList())
    val connections by viewModel.connections(caseId).collectAsState(initial = emptyList())
    var from by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    val nodes = (suspects.map { it.name } + evidence.map { it.title }).distinct()
    CourtScaffold(title = "لوحة التحقيق", navController = navController) {
        ScreenColumn {
            SectionCard("العناصر") {
                nodes.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { node -> ChoiceChip(node, selected = from == node || to == node, onClick = { if (from.isBlank()) from = node else to = node }) }
                    }
                }
            }
            SectionCard("إنشاء رابط منطقي") {
                Text("من: ${from.ifBlank { "اختر عنصراً" }}")
                Text("إلى: ${to.ifBlank { "اختر عنصراً آخر" }}")
                OutlinedTextField(value = reason, onValueChange = { reason = it }, modifier = Modifier.fillMaxWidth(), label = { Text("سبب الربط") })
                PrimaryAction("تثبيت الرابط", {
                    if (from.isNotBlank() && to.isNotBlank() && from != to) {
                        viewModel.addConnection(caseId, from, to, reason)
                        from = ""
                        to = ""
                        reason = ""
                    }
                }, enabled = from.isNotBlank() && to.isNotBlank() && from != to)
            }
            SectionCard("الروابط المثبتة") {
                if (connections.isEmpty()) Text("لم تثبت روابط بعد.")
                connections.forEach { c -> BoardNode("${c.fromNode} ← ${c.toNode}", c.reasoning) }
            }
            SecondaryAction("العودة إلى المعمل", { navController.navigate(Routes.lab(caseId)) })
            PrimaryAction("منصة الحكم", { navController.navigate(Routes.verdict(caseId)) })
        }
    }
}

