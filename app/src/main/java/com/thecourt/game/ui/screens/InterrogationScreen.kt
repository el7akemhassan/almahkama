package com.thecourt.game.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
fun InterrogationScreen(navController: NavController, viewModel: MainViewModel, caseId: Int) {
    LaunchedEffect(caseId) { viewModel.selectCase(caseId) }
    val suspects by viewModel.suspects(caseId).collectAsState(initial = emptyList())
    val witnesses by viewModel.witnesses(caseId).collectAsState(initial = emptyList())
    val dialogues by viewModel.dialogues(caseId).collectAsState(initial = emptyList())
    var pressure by remember { mutableStateOf(false) }
    var selectedCharacterId by remember { mutableStateOf<String?>(null) }
    CourtScaffold(title = "غرفة الاستجواب", navController = navController) {
        ScreenColumn {
            SectionCard("أسلوب السؤال") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (pressure) "ضغط محسوب" else "سؤال هادئ")
                    Switch(checked = pressure, onCheckedChange = { pressure = it })
                }
            }
            SectionCard("المشتبه بهم") {
                suspects.forEach { suspect ->
                    SecondaryAction("${suspect.name} — ${suspect.occupation}", { selectedCharacterId = suspect.id })
                    AnimatedVisibility(selectedCharacterId == suspect.id) {
                        SectionCard("ملف الشخصية") {
                            Text("العلاقة: ${suspect.relationship}")
                            Text("الحجة: ${suspect.alibi}")
                            Text("لغة الجسد: ${suspect.bodyLanguage}")
                            StatBar("الضغط", suspect.stress)
                            StatBar("الثقة", suspect.confidence)
                            StatBar("الخوف", suspect.fear)
                            dialogues.filter { it.characterId == suspect.id }.forEach { d ->
                                SectionCard(d.question) {
                                    Text(if (pressure) d.pressureAnswer else d.neutralAnswer, style = MaterialTheme.typography.bodyLarge)
                                    Text("مفتاح التناقض: ${d.contradictionHint}", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
            SectionCard("الشهود") {
                witnesses.forEach { witness ->
                    AssistChip(onClick = { selectedCharacterId = witness.id }, label = { Text(witness.name) })
                    AnimatedVisibility(selectedCharacterId == witness.id) {
                        SectionCard("إفادة ${witness.name}") {
                            Text(witness.statement)
                            Text("المهنة: ${witness.occupation}")
                            Text("تفصيل مخفي: ${witness.hiddenDetail}")
                            StatBar("موثوقية الشهادة", witness.reliability)
                            StatBar("الخوف", witness.fear)
                            dialogues.filter { it.characterId == witness.id }.forEach { d ->
                                Text("س: ${d.question}")
                                Text("ج: ${if (pressure) d.pressureAnswer else d.neutralAnswer}")
                            }
                        }
                    }
                }
            }
            PrimaryAction("فتح لوحة الربط", { navController.navigate(Routes.board(caseId)) })
        }
    }
}

