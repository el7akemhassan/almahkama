package com.thecourt.game.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.thecourt.game.ui.components.ChoiceChip
import com.thecourt.game.ui.components.CourtScaffold
import com.thecourt.game.ui.components.ScreenColumn
import com.thecourt.game.ui.components.SectionCard
import com.thecourt.game.ui.viewmodel.MainViewModel

@Composable
fun SettingsScreen(navController: NavController, viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsState()
    CourtScaffold(title = "الإعدادات", navController = navController) {
        ScreenColumn {
            SectionCard("الصوت") {
                SettingSwitch("الموسيقى", settings.musicEnabled) { viewModel.setMusic(it) }
                SettingSwitch("المؤثرات", settings.soundEnabled) { viewModel.setSound(it) }
            }
            SectionCard("العرض") {
                SettingSwitch("الوضع الداكن", settings.darkMode) { viewModel.setDarkMode(it) }
                SettingSwitch("ألوان الجهاز", settings.materialYou) { viewModel.setMaterialYou(it) }
                Text("السطوع داخل اللعبة")
                Slider(value = settings.brightness, onValueChange = { viewModel.setBrightness(it) }, valueRange = 0.25f..1f)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("اقتصادي", "متوازن", "عالٍ").forEach { ChoiceChip(it, settings.graphics == it) { viewModel.setGraphics(it) } }
                }
            }
            SectionCard("إتاحة وتنبيهات") {
                SettingSwitch("نصوص أكبر وتباين أعلى", settings.accessibility) { viewModel.setAccessibility(it) }
                SettingSwitch("تنبيهات يومية", settings.notifications) { viewModel.setNotifications(it) }
                Text("اللغة: العربية")
                Text("اتجاه الواجهة: من اليمين إلى اليسار")
            }
        }
    }
}

@Composable
private fun SettingSwitch(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Switch(checked = value, onCheckedChange = onChange)
    }
}
