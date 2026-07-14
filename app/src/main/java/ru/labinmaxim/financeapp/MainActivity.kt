package ru.labinmaxim.financeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.rememberNavBackStack
import ru.labinmaxim.financeapp.core.navigation.AppBottomNavigationBar
import ru.labinmaxim.financeapp.core.navigation.AppNavHost
import ru.labinmaxim.financeapp.core.navigation.AppScreen
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme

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
        bottomBar = { AppBottomNavigationBar(backStack) },
    ) { innerPadding ->
        AppNavHost(backStack = backStack, contentPadding = innerPadding)
    }
}
