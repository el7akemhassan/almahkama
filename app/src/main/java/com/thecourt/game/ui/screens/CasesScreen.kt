package com.thecourt.game.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.thecourt.game.ui.components.SectionCard
import com.thecourt.game.ui.components.StatusPill
import com.thecourt.game.ui.navigation.Routes
import com.thecourt.game.ui.viewmodel.MainViewModel

@Composable
fun CasesScreen(navController: NavController, viewModel: MainViewModel) {
    val cases by viewModel.cases.collectAsState()
    CourtScaffold(title = "أرشيف القضايا", navController = navController) {
        ScreenColumn {
            cases.forEach { case ->
                val locked = case.status == "مغلق"
                SectionCard(case.title, "${case.type} | ${case.district} | الصعوبة ${case.difficulty}/٥") {
                    Text(case.synopsis, style = MaterialTheme.typography.bodyMedium)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusPill(case.status, locked)
                        Text(case.dateText, style = MaterialTheme.typography.labelLarge)
                    }
                    PrimaryAction("فتح الملف", onClick = {
                        if (!locked) {
                            viewModel.openCase(case.id)
                            navController.navigate(Routes.case(case.id))
                        }
                    }, enabled = !locked)
                }
            }
        }
    }
}
