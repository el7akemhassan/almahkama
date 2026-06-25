package com.thecourt.game.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.thecourt.game.data.local.EvidenceEntity
import com.thecourt.game.ui.components.CourtScaffold
import com.thecourt.game.ui.components.PrimaryAction
import com.thecourt.game.ui.components.ScreenColumn
import com.thecourt.game.ui.components.SecondaryAction
import com.thecourt.game.ui.components.SectionCard
import com.thecourt.game.ui.navigation.Routes
import com.thecourt.game.ui.theme.CourtGold
import com.thecourt.game.ui.viewmodel.MainViewModel

@Composable
fun CrimeSceneScreen(navController: NavController, viewModel: MainViewModel, caseId: Int) {
    LaunchedEffect(caseId) { viewModel.selectCase(caseId) }
    val case by viewModel.selectedCase.collectAsState()
    val evidence by viewModel.evidence(caseId).collectAsState(initial = emptyList())
    var selected by remember { mutableStateOf<EvidenceEntity?>(null) }
    CourtScaffold(title = "مسرح الجريمة", navController = navController) {
        ScreenColumn {
            SectionCard("وصف المكان") { Text(case?.crimeSceneDescription ?: "جاري قراءة وصف المسرح.") }
            SectionCard("نقاط الفحص") {
                evidence.forEach { item ->
                    SecondaryAction(if (item.isCollected) "تم التحفظ: ${item.title}" else "فحص: ${item.title}", {
                        selected = item
                    })
                }
            }
            PrimaryAction("الانتقال إلى خزانة الأدلة", { navController.navigate(Routes.evidence(caseId)) })
        }
    }
    selected?.let { item ->
        EvidenceInspectDialog(item = item, onDismiss = { selected = null }, onCollect = {
            viewModel.collectEvidence(item.id)
            selected = null
        })
    }
}

@Composable
private fun EvidenceInspectDialog(item: EvidenceEntity, onDismiss: () -> Unit, onCollect: () -> Unit) {
    var zoom by remember { mutableStateOf(1f) }
    var angle by remember { mutableStateOf(0f) }
    val animatedAngle by animateFloatAsState(angle, label = "دوران الدليل")
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { Button(onClick = onCollect, enabled = !item.isCollected) { Text(if (item.isCollected) "تم جمعه" else "تحريز الدليل") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إغلاق") } },
        title = { Text(item.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((120 * zoom).dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(90.dp)
                            .rotate(animatedAngle),
                        colors = CardDefaults.cardColors(containerColor = CourtGold.copy(alpha = 0.18f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Box(Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                            Text(item.category, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
                Text(item.description)
                Text("الموقع: ${item.location}")
                Text("التوثيق: ${item.reliability}")
                Text("تكبير")
                Slider(value = zoom, onValueChange = { zoom = it }, valueRange = 0.8f..1.6f)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { angle -= 25f }) { Text("تدوير يمين") }
                    TextButton(onClick = { angle += 25f }) { Text("تدوير يسار") }
                }
            }
        }
    )
}

