package com.thecourt.game.ui.screens

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import com.thecourt.game.ui.components.CourtScaffold
import com.thecourt.game.ui.components.PrimaryAction
import com.thecourt.game.ui.components.ScreenColumn
import com.thecourt.game.ui.components.SectionCard
import com.thecourt.game.ui.viewmodel.MainViewModel

@Composable
fun SavesScreen(navController: NavController, viewModel: MainViewModel) {
    val slots by viewModel.saveSlots.collectAsState()
    val formatter = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("ar", "EG"))
    CourtScaffold(title = "نظام الحفظ", navController = navController) {
        ScreenColumn {
            (1..3).forEach { slot ->
                val data = slots.firstOrNull { it.slot == slot }
                SectionCard("فتحة حفظ $slot", data?.summary ?: "لا يوجد حفظ مسجل في هذه الفتحة.") {
                    data?.let { Text("آخر حفظ: ${formatter.format(Date(it.savedAt))}") }
                    PrimaryAction("حفظ يدوي هنا", { viewModel.save(slot) })
                }
            }
            SectionCard("الحفظ التلقائي") {
                Text("يتم حفظ التقدم محلياً عبر قاعدة البيانات فور جمع الأدلة، تحليلها، إنشاء الروابط، أو إصدار الحكم. البنية جاهزة لإضافة مزامنة سحابية دون تغيير واجهة المستخدم.")
            }
        }
    }
}
