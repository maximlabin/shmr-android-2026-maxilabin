package ru.labinmaxim.financeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.rememberNavBackStack
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import ru.labinmaxim.financeapp.core.designsystem.component.ButtonFAB
import ru.labinmaxim.financeapp.core.designsystem.component.OfflineBanner
import ru.labinmaxim.financeapp.core.navigation.AppBottomNavigationBar
import ru.labinmaxim.financeapp.core.navigation.AppNavHost
import ru.labinmaxim.financeapp.core.navigation.AppScreen
import ru.labinmaxim.financeapp.core.network.ConnectivityObserver
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme
import javax.inject.Inject

private val FabExtraBottomSpacing = 6.dp
private val StatusBarSpacing = 44.dp

/** Exposes connectivity to Compose so the Scaffold can surface an offline banner. */
@HiltViewModel
class ConnectivityViewModel @Inject constructor(
    observer: ConnectivityObserver,
) : ViewModel() {
    val isOnline: StateFlow<Boolean> = observer.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), true)

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Shmrandroid2026maximlabinTheme {
                FinanceAppRoot()
            }
        }
    }
}

@Composable
private fun FinanceAppRoot(
    connectivityViewModel: ConnectivityViewModel = hiltViewModel(),
) {
    val backStack = rememberNavBackStack(AppScreen.Expenses)
    val current = backStack.lastOrNull()
    val isTabScreen = current is AppScreen.Expenses || current is AppScreen.Income ||
        current is AppScreen.Accounts || current is AppScreen.Settings
    val showFab = current is AppScreen.Expenses || current is AppScreen.Income ||
        current is AppScreen.Accounts
    val isOnline by connectivityViewModel.isOnline.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(top = StatusBarSpacing),
        bottomBar = {
            if (isTabScreen) {
                AppBottomNavigationBar(backStack)
            }
        },
        floatingActionButton = {
            if (showFab) {
                ButtonFAB(
                    onClick = {
                        when (current) {
                            is AppScreen.Income ->
                                backStack.add(AppScreen.TransactionEdit(isIncome = true))
                            is AppScreen.Accounts ->
                                backStack.add(AppScreen.AccountEdit())
                            else ->
                                backStack.add(AppScreen.TransactionEdit(isIncome = false))
                        }
                    },
                    modifier = Modifier.padding(bottom = FabExtraBottomSpacing),
                )
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            AppNavHost(backStack = backStack, contentPadding = innerPadding)
            OfflineBanner(
                visible = !isOnline,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = innerPadding.calculateTopPadding()),
            )
        }
    }
}
