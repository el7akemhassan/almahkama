package com.thecourt.game.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import com.thecourt.game.ui.components.ChoiceChip
import com.thecourt.game.ui.components.CourtScaffold
import com.thecourt.game.ui.components.PrimaryAction
import com.thecourt.game.ui.components.ScreenColumn
import com.thecourt.game.ui.components.SectionCard
import com.thecourt.game.ui.navigation.Routes
import com.thecourt.game.ui.viewmodel.MainViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VerdictScreen(navController: NavController, viewModel: MainViewModel, caseId: Int) {
    LaunchedEffect(caseId) { viewModel.selectCase(caseId) }
    val case by viewModel.selectedCase.collectAsState()
    val suspects by viewModel.suspects(caseId).collectAsState(initial = emptyList())
    val evidence by viewModel.evidence(caseId).collectAsState(initial = emptyList())
    val motives = listOf("الانتقام من ابتزاز قديم", "إخفاء اختلاس مالي", "السيطرة على ميراث كبير", "منع كشف علاقة سرية", "تصفية شريك تجاري", "إسكات شاهد في قضية سابقة", "طمس تزوير مستندات", case?.correctMotive ?: "دافع غير محدد").distinct()
    val weapons = (evidence.map { it.title.removePrefix("أثر مرتبط بـ") } + listOf(case?.correctWeapon ?: "أداة غير محددة")).distinct()
    val timelines = listOf("بين الثامنة وعشر دقائق والثامنة وخمس وثلاثين مساءً", "بعد إطفاء كاميرات الطابق الثالث بسبع دقائق", "خلال انقطاع الكهرباء القصير", case?.correctTimeline ?: "توقيت غير محدد").distinct()
    var verdictType by remember { mutableStateOf("إدانة") }
    var suspectId by remember { mutableStateOf("") }
    var motive by remember { mutableStateOf("") }
    var weapon by remember { mutableStateOf("") }
    var timeline by remember { mutableStateOf("") }
    LaunchedEffect(suspects) { if (suspectId.isBlank() && suspects.isNotEmpty()) suspectId = suspects.first().id }
    CourtScaffold(title = "منصة الحكم", navController = navController) {
        ScreenColumn {
            SectionCard("نوع القرار") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("إدانة", "إخلاء سبيل", "تأجيل الحكم", "استمرار التحقيق").forEach { ChoiceChip(it, verdictType == it) { verdictType = it } }
                }
            }
            SectionCard("اختيار المتهم") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    suspects.forEach { ChoiceChip(it.name, suspectId == it.id) { suspectId = it.id } }
                }
            }
            SectionCard("الدافع") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { motives.forEach { ChoiceChip(it, motive == it) { motive = it } } }
            }
            SectionCard("الأداة") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { weapons.forEach { ChoiceChip(it, weapon == it) { weapon = it } } }
            }
            SectionCard("الخط الزمني") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { timelines.forEach { ChoiceChip(it, timeline == it) { timeline = it } } }
            }
            SectionCard("مبدأ اليقين") {
                Text("لا يكفي الشك وحده للإدانة. اربط المتهم والدافع والأداة والزمن بدليل مادي أو رقمي قبل إصدار الحكم.", style = MaterialTheme.typography.bodyLarge)
            }
            PrimaryAction("إصدار الحكم", {
                viewModel.submitVerdict(caseId, verdictType, suspectId, motive, weapon, timeline)
                navController.navigate(Routes.newspaper(caseId))
            }, enabled = suspectId.isNotBlank() && motive.isNotBlank() && weapon.isNotBlank() && timeline.isNotBlank())
        }
    }
}

