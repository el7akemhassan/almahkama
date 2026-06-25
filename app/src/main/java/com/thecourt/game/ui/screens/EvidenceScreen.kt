package com.thecourt.game.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.thecourt.game.ui.components.CourtScaffold
import com.thecourt.game.ui.components.PrimaryAction
import com.thecourt.game.ui.components.ScreenColumn
import com.thecourt.game.ui.components.SecondaryAction
import com.thecourt.game.ui.components.SectionCard
import com.thecourt.game.ui.components.StatusPill
import com.thecourt.game.ui.navigation.Routes
import com.thecourt.game.ui.viewmodel.MainViewModel

@Composable
fun EvidenceScreen(navController: NavController, viewModel: MainViewModel, caseId: Int) {
    LaunchedEffect(caseId) { viewModel.selectCase(caseId) }
    val evidence by viewModel.evidence(caseId).collectAsState(initial = emptyList())
    CourtScaffold(title = "خزانة الأدلة", navController = navController) {
        ScreenColumn {
            evidence.forEach { item ->
                SectionCard(item.title, "${item.category} | درجة الثقة ${item.trustScore}/١٠٠") {
                    Text(item.description, style = MaterialTheme.typography.bodyMedium)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(if (item.isCollected) "محرز" else "غير محرز")
                        StatusPill(if (item.isAnalyzed) "تم التحليل" else "بانتظار المعمل")
                    }
                    if (!item.isCollected) {
                        PrimaryAction("تحريز الدليل", { viewModel.collectEvidence(item.id) })
                    } else {
                        SecondaryAction("إرسال إلى المعمل", { navController.navigate(Routes.lab(caseId)) })
                    }
                }
            }
            PrimaryAction("الاستجواب بناءً على الأدلة", { navController.navigate(Routes.interrogation(caseId)) })
        }
    }
}

