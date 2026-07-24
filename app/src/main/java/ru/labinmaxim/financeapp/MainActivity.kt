package ru.labinmaxim.financeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.rememberNavBackStack
import ru.labinmaxim.financeapp.core.designsystem.component.AddTransactionSheet
import ru.labinmaxim.financeapp.core.designsystem.component.ButtonFAB
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import ru.labinmaxim.financeapp.core.navigation.AppBottomNavigationBar
import ru.labinmaxim.financeapp.core.navigation.AppNavHost
import ru.labinmaxim.financeapp.core.navigation.AppScreen
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val FabExtraBottomSpacing = 6.dp
private val StatusBarSpacing = 44.dp

private val DateFormatter = DateTimeFormatter.ofPattern("d MMMM", Locale("ru"))
private val TimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Shmrandroid2026maximlabinTheme {
                FinanceApp()
            }
        }
    }
}

@Composable
private fun FinanceApp() {
    val backStack = rememberNavBackStack(AppScreen.Expenses)
    val isAnalytics = backStack.lastOrNull() == AppScreen.Analytics

    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    var amount by rememberSaveable { mutableStateOf("") }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(top = StatusBarSpacing),
        bottomBar = {
            if (!isAnalytics) {
                AppBottomNavigationBar(backStack)
            }
        },
        floatingActionButton = {
            if (!isAnalytics) {
                ButtonFAB(
                    onClick = { showAddSheet = true },
                    modifier = Modifier.padding(bottom = FabExtraBottomSpacing),
                )
            }
        },
    ) { innerPadding ->
        AppNavHost(backStack = backStack, contentPadding = innerPadding)
    }

    if (showAddSheet) {
        val notSelected = stringResource(R.string.add_transaction_not_selected)
        AddTransactionSheet(
            amount = amount,
            onAmountChange = { amount = it },
            categoryText = notSelected,
            dateText = LocalDate.now().format(DateFormatter),
            timeText = LocalTime.now().format(TimeFormatter),
            accountText = notSelected,
            onConfirm = {
                showAddSheet = false
                amount = ""
            },
            onDismiss = { showAddSheet = false },
        )
    }
}
