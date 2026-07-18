package ru.labinmaxim.financeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.rememberNavBackStack
import ru.labinmaxim.financeapp.core.designsystem.component.ButtonFAB
import ru.labinmaxim.financeapp.core.navigation.AppBottomNavigationBar
import ru.labinmaxim.financeapp.core.navigation.AppNavHost
import ru.labinmaxim.financeapp.core.navigation.AppScreen
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

private val FabExtraBottomSpacing = 6.dp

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
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            AppBottomNavigationBar(backStack)
        },
        floatingActionButton = {
            // Scaffold сам добавляет 16dp над bottom bar (104dp); +6dp даёт 126dp до нижнего края по макету
            ButtonFAB(
                onClick = {},
                modifier = Modifier.padding(bottom = FabExtraBottomSpacing),
            )
        },
    ) { innerPadding ->
        AppNavHost(backStack = backStack, contentPadding = innerPadding)
    }
}
