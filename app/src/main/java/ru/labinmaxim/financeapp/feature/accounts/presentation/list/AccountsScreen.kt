package ru.labinmaxim.financeapp.feature.accounts.presentation.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ru.labinmaxim.financeapp.core.designsystem.component.PeriodFilterBar

@Composable
fun AccountsScreen() {
    Column(modifier = Modifier.fillMaxSize()) {
        PeriodFilterBar(periodText = "12 июня")
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text("Экран счетов в разработке", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
