package com.thecourt.game.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.thecourt.game.ui.components.CourtScaffold
import com.thecourt.game.ui.components.PrimaryAction
import com.thecourt.game.ui.components.ScreenColumn
import com.thecourt.game.ui.components.SecondaryAction
import com.thecourt.game.ui.components.SectionCard
import com.thecourt.game.ui.navigation.Routes
import com.thecourt.game.ui.theme.CourtInk
import com.thecourt.game.ui.theme.CourtPaper
import com.thecourt.game.ui.viewmodel.MainViewModel

@Composable
fun NewspaperScreen(navController: NavController, viewModel: MainViewModel, caseId: Int) {
    LaunchedEffect(caseId) { viewModel.selectCase(caseId) }
    val verdict by viewModel.latestVerdict(caseId).collectAsState(initial = null)
    CourtScaffold(title = "الجريدة", navController = navController) {
        ScreenColumn {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(CourtPaper, RoundedCornerShape(12.dp))
                    .padding(18.dp)
            ) {
                androidx.compose.foundation.layout.Column {
                    Text("جريدة المدينة", color = CourtInk, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Text("طبعة المساء | ملف قضائي خاص", color = Color.DarkGray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Text(verdict?.newspaperArticle ?: "لم يصدر حكم نهائي بعد. الصحافة تنتظر قرار المحكمة.", color = CourtInk, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 14.dp))
                }
            }
            SectionCard("نص الحكم") {
                Text(verdict?.judgmentText ?: "لم يسجل حكم بعد.")
                Text("درجة الاستدلال: ${verdict?.score ?: 0}/١٠٠")
            }
            SecondaryAction("العودة إلى الملف", { navController.navigate(Routes.case(caseId)) })
            PrimaryAction("القضية التالية", { navController.navigate(Routes.Cases) })
        }
    }
}

