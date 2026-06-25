package com.thecourt.game.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import com.thecourt.game.ui.components.CourtScaffold
import com.thecourt.game.ui.components.PrimaryAction
import com.thecourt.game.ui.components.ScreenColumn
import com.thecourt.game.ui.components.SecondaryAction
import com.thecourt.game.ui.components.SectionCard
import com.thecourt.game.ui.navigation.Routes
import com.thecourt.game.ui.viewmodel.MainViewModel

@Composable
fun LabScreen(navController: NavController, viewModel: MainViewModel, caseId: Int) {
    LaunchedEffect(caseId) { viewModel.selectCase(caseId) }
    val evidence by viewModel.evidence(caseId).collectAsState(initial = emptyList())
    CourtScaffold(title = "المعمل الجنائي", navController = navController) {
        ScreenColumn {
            SectionCard("الأقسام المتاحة", "بصمات، حمض نووي، دم، سلاح، صوت، سموم، أدلة رقمية، مستندات، خط يد، تعرف وجهي.")
            evidence.filter { it.isCollected }.forEach { item ->
                SectionCard(item.title, "نوع التحليل: ${item.analysisType}") {
                    LinearProgressIndicator(progress = { if (item.isAnalyzed) 1f else 0.35f })
                    AnimatedVisibility(visible = item.isAnalyzed) {
                        Text(item.labResult, style = MaterialTheme.typography.bodyLarge)
                    }
                    if (!item.isAnalyzed) PrimaryAction("بدء التحليل", { viewModel.analyzeEvidence(item.id) })
                }
            }
            if (evidence.none { it.isCollected }) {
                SectionCard("لا توجد عينات", "اجمع أدلة من مسرح الجريمة أولاً.")
            }
            SecondaryAction("فتح لوحة الربط", { navController.navigate(Routes.board(caseId)) })
        }
    }
}

