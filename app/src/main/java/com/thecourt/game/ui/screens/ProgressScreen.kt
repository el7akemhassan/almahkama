package com.thecourt.game.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.thecourt.game.ui.components.CourtScaffold
import com.thecourt.game.ui.components.ScreenColumn
import com.thecourt.game.ui.components.SectionCard
import com.thecourt.game.ui.components.StatBar
import com.thecourt.game.ui.theme.CourtGold
import com.thecourt.game.ui.viewmodel.MainViewModel

@Composable
fun ProgressScreen(navController: NavController, viewModel: MainViewModel) {
    val state by viewModel.playerState.collectAsState()
    val achievements by viewModel.achievements.collectAsState()
    CourtScaffold(title = "التقدم والأوسمة", navController = navController) {
        ScreenColumn {
            SectionCard("الملف المهني") {
                Text("الرتبة: ${state?.rank ?: "قيد التحميل"}")
                Text("المستوى: ${state?.level ?: 1}")
                Text("الخبرة: ${state?.xp ?: 0}")
                state?.let {
                    StatBar("هيبة القاضي", it.judgeReputation)
                    StatBar("ثقة المحامين", it.lawyerTrust)
                    StatBar("ثقة الإعلام", it.mediaReputation)
                }
            }
            achievements.forEach { achievement ->
                SectionCard(achievement.title, "${achievement.category} | ${achievement.xpReward} خبرة") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(achievement.description, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = if (achievement.isUnlocked) CourtGold else CourtGold.copy(alpha = 0.25f))
                    }
                    Text(if (achievement.isUnlocked) "مفتوح" else "مغلق")
                }
            }
        }
    }
}
