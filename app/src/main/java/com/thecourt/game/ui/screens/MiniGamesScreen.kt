package com.thecourt.game.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.thecourt.game.ui.components.ChoiceChip
import com.thecourt.game.ui.components.CourtScaffold
import com.thecourt.game.ui.components.PrimaryAction
import com.thecourt.game.ui.components.ScreenColumn
import com.thecourt.game.ui.components.SectionCard
import com.thecourt.game.ui.viewmodel.MainViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MiniGamesScreen(navController: NavController, _viewModel: MainViewModel) {
    var mode by remember { mutableStateOf("مطابقة البصمات") }
    var score by remember { mutableIntStateOf(0) }
    val modes = listOf("مطابقة البصمات", "فتح الخزنة", "استعادة كلمة مرور", "مقارنة صوت", "ترميم صورة", "إعادة بناء مستند", "توصيل أسلاك", "فرز أدلة")
    CourtScaffold(title = "تدريبات الأدلة", navController = navController) {
        ScreenColumn {
            SectionCard("اختر التدريب") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    modes.forEach { ChoiceChip(it, mode == it) { mode = it } }
                }
            }
            when (mode) {
                "مطابقة البصمات" -> FingerprintGame { score += it }
                "فتح الخزنة" -> SafeGame { score += it }
                "استعادة كلمة مرور" -> PasswordGame { score += it }
                "مقارنة صوت" -> VoiceGame { score += it }
                "ترميم صورة" -> RestoreGame { score += it }
                "إعادة بناء مستند" -> DocumentGame { score += it }
                "توصيل أسلاك" -> WireGame { score += it }
                else -> SortingGame { score += it }
            }
            SectionCard("نتيجة التدريب") { Text("النقاط: $score") }
        }
    }
}

@Composable
private fun FingerprintGame(onScore: (Int) -> Unit) {
    var selected by remember { mutableStateOf("") }
    SectionCard("مطابقة البصمات", "اختر النموذج الذي يطابق البصمة المرفوعة من المقبض.") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("قوس مزدوج", "حلقة يسرى", "دوامة كاملة").forEach { ChoiceChip(it, selected == it) { selected = it } }
        }
        PrimaryAction("فحص المطابقة", { onScore(if (selected == "حلقة يسرى") 15 else -3) }, selected.isNotBlank())
    }
}

@Composable
private fun SafeGame(onScore: (Int) -> Unit) {
    var code by remember { mutableStateOf("") }
    SectionCard("فتح الخزنة", "التلميح: سنة محضر القضية الافتراضي.") {
        OutlinedTextField(value = code, onValueChange = { code = it.take(4) }, label = { Text("الرمز") }, modifier = Modifier.fillMaxWidth())
        PrimaryAction("تجربة الرمز", { onScore(if (code == "2026") 20 else -4) })
    }
}

@Composable
private fun PasswordGame(onScore: (Int) -> Unit) {
    var answer by remember { mutableStateOf("") }
    SectionCard("استعادة كلمة مرور", "القرائن: اسم المحكمة + رقم أول قضية. اكتب: المحكمة1") {
        OutlinedTextField(value = answer, onValueChange = { answer = it }, label = { Text("كلمة المرور") }, modifier = Modifier.fillMaxWidth())
        PrimaryAction("استعادة", { onScore(if (answer.trim() == "المحكمة1") 18 else -3) })
    }
}

@Composable
private fun VoiceGame(onScore: (Int) -> Unit) {
    var pitch by remember { mutableStateOf("متوسط") }
    SectionCard("مقارنة صوت", "العينة الأصلية نبرة متوسطة مع ارتجاف خفيف.") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("حاد", "متوسط", "غليظ").forEach { ChoiceChip(it, pitch == it) { pitch = it } }
        }
        PrimaryAction("تأكيد المقارنة", { onScore(if (pitch == "متوسط") 12 else -2) })
    }
}

@Composable
private fun RestoreGame(onScore: (Int) -> Unit) {
    var clean by remember { mutableIntStateOf(0) }
    SectionCard("ترميم صورة", "ارفع الوضوح تدريجياً دون مبالغة حتى تظهر اللوحة.") {
        Text("الوضوح: $clean٪")
        PrimaryAction("زيادة الوضوح", { clean = (clean + 25).coerceAtMost(100) })
        AnimatedVisibility(clean >= 75) { Text("ظهرت حافة لوحة سيارة بجانب المدخل.") }
        PrimaryAction("اعتماد النتيجة", { onScore(if (clean in 75..100) 14 else -2) })
    }
}

@Composable
private fun DocumentGame(onScore: (Int) -> Unit) {
    var first by remember { mutableStateOf("خاتمة") }
    SectionCard("إعادة بناء مستند", "رتب بداية المستند القانونية.") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("تمهيد", "خاتمة", "توقيع").forEach { ChoiceChip(it, first == it) { first = it } }
        }
        PrimaryAction("اعتماد الترتيب", { onScore(if (first == "تمهيد") 16 else -3) })
    }
}

@Composable
private fun WireGame(onScore: (Int) -> Unit) {
    var wire by remember { mutableStateOf("أحمر") }
    SectionCard("توصيل أسلاك", "استعد تسجيل الكاميرا دون حذف الذاكرة. السلك الآمن أزرق.") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("أحمر", "أزرق", "أسود").forEach { ChoiceChip(it, wire == it) { wire = it } }
        }
        PrimaryAction("توصيل", { onScore(if (wire == "أزرق") 20 else -5) })
    }
}

@Composable
private fun SortingGame(onScore: (Int) -> Unit) {
    var kind by remember { mutableStateOf("مادي") }
    SectionCard("فرز أدلة", "سجل موقع الهاتف يصنف كدليل رقمي.") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("مادي", "رقمي", "شهادة").forEach { ChoiceChip(it, kind == it) { kind = it } }
        }
        PrimaryAction("فرز", { onScore(if (kind == "رقمي") 12 else -2) })
    }
}
