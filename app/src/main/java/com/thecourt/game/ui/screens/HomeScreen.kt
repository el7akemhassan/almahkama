package com.thecourt.game.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.thecourt.game.ui.components.CourtScaffold
import com.thecourt.game.ui.components.PrimaryAction
import com.thecourt.game.ui.components.ScreenColumn
import com.thecourt.game.ui.components.SecondaryAction
import com.thecourt.game.ui.components.SectionCard
import com.thecourt.game.ui.components.StatBar
import com.thecourt.game.ui.navigation.Routes
import com.thecourt.game.ui.viewmodel.MainViewModel

@Composable
fun HomeScreen(navController: NavController, viewModel: MainViewModel) {
    val state by viewModel.playerState.collectAsState()
    val cases by viewModel.cases.collectAsState()
    val activeCase = cases.firstOrNull { it.id == state?.activeCaseId } ?: cases.firstOrNull { it.status != "مغلق" }
    CourtScaffold(title = "المحكمة") {
        ScreenColumn {
            SectionCard("غرفة القاضي المحقق", "أنت مسؤول عن التحقيق والحكم. أي قرار خاطئ يترك أثراً دائماً على السمعة والثقة.") {
                Text("الرتبة: ${state?.rank ?: "قيد التحميل"}", style = MaterialTheme.typography.titleMedium)
                Text("الخبرة: ${state?.xp ?: 0} نقطة | المستوى ${state?.level ?: 1}")
                PrimaryAction("متابعة الملف النشط", onClick = {
                    activeCase?.let { navController.navigate(Routes.case(it.id)) }
                }, enabled = activeCase != null)
                SecondaryAction("فتح أرشيف القضايا", { navController.navigate(Routes.Cases) })
            }
            SectionCard("مؤشرات السمعة") {
                state?.let {
                    StatBar("هيبة القاضي", it.judgeReputation)
                    StatBar("ثقة الشرطة", it.policeReputation)
                    StatBar("الرأي العام", it.publicTrust)
                    StatBar("ثقة أسر الضحايا", it.victimFamilyTrust)
                }
            }
            SectionCard("مركز العمليات") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = { navController.navigate(Routes.Progress) }, label = { Text("الأوسمة") }, leadingIcon = { Icon(Icons.Default.MilitaryTech, null) })
                    AssistChip(onClick = { navController.navigate(Routes.MiniGames) }, label = { Text("الألغاز") }, leadingIcon = { Icon(Icons.Default.Games, null) })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = { navController.navigate(Routes.Saves) }, label = { Text("الحفظ") }, leadingIcon = { Icon(Icons.Default.Save, null) })
                    AssistChip(onClick = { navController.navigate(Routes.Settings) }, label = { Text("الإعدادات") }, leadingIcon = { Icon(Icons.Default.Settings, null) })
                }
            }
            SectionCard("آخر ملفات متاحة") {
                cases.filter { it.status != "مغلق" }.take(3).forEach { case ->
                    SecondaryAction("${case.title} — ${case.type}", { navController.navigate(Routes.case(case.id)) })
                }
            }
        }
    }
}
