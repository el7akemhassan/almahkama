package com.thecourt.game.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import com.thecourt.game.ui.components.CourtScaffold
import com.thecourt.game.ui.components.EmptyState
import com.thecourt.game.ui.components.PrimaryAction
import com.thecourt.game.ui.components.ScreenColumn
import com.thecourt.game.ui.components.SecondaryAction
import com.thecourt.game.ui.components.SectionCard
import com.thecourt.game.ui.navigation.Routes
import com.thecourt.game.ui.viewmodel.MainViewModel

@Composable
fun CaseDetailScreen(navController: NavController, viewModel: MainViewModel, caseId: Int) {
    val case by viewModel.selectedCase.collectAsState()
    LaunchedEffect(caseId) { viewModel.selectCase(caseId) }
    CourtScaffold(title = case?.title ?: "ملف القضية", navController = navController) {
        ScreenColumn {
            val item = case
            if (item == null) {
                EmptyState("الملف غير جاهز", "تتم قراءة بيانات القضية من قاعدة البيانات المحلية.")
            } else {
                SectionCard("تقرير الشرطة", "${item.policeStation} | ${item.court}") {
                    Text(item.policeReport, style = MaterialTheme.typography.bodyLarge)
                }
                SectionCard("ملخص الواقعة") {
                    Text("المجني عليه: ${item.victimName}")
                    Text("نوع الجريمة: ${item.type}")
                    Text("المكان: ${item.district}")
                    Text("التاريخ: ${item.dateText}")
                }
                SectionCard("مسار التحقيق") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = { navController.navigate(Routes.scene(item.id)) }, label = { Text("المسرح") }, leadingIcon = { Icon(Icons.Default.LocationOn, null) })
                        AssistChip(onClick = { navController.navigate(Routes.evidence(item.id)) }, label = { Text("الأدلة") }, leadingIcon = { Icon(Icons.Default.Description, null) })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = { navController.navigate(Routes.lab(item.id)) }, label = { Text("المعمل") }, leadingIcon = { Icon(Icons.Default.Science, null) })
                        AssistChip(onClick = { navController.navigate(Routes.interrogation(item.id)) }, label = { Text("الاستجواب") })
                    }
                    SecondaryAction("لوحة الربط والتحليل", { navController.navigate(Routes.board(item.id)) })
                    PrimaryAction("الانتقال إلى منصة الحكم", { navController.navigate(Routes.verdict(item.id)) })
                }
            }
        }
    }
}
