package ru.labinmaxim.financeapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import ru.labinmaxim.financeapp.core.designsystem.component.ButtonFAB
import ru.labinmaxim.financeapp.core.designsystem.component.ConnectionRestoredBanner
import ru.labinmaxim.financeapp.core.designsystem.component.OfflineBanner
import ru.labinmaxim.financeapp.core.navigation.AppBottomNavigationBar
import ru.labinmaxim.financeapp.core.navigation.AppNavHost
import ru.labinmaxim.financeapp.core.navigation.AppScreen
import ru.labinmaxim.financeapp.core.data.preferences.LanguageStore
import ru.labinmaxim.financeapp.core.locale.AppLanguage
import ru.labinmaxim.financeapp.core.locale.LocaleUpdater
import ru.labinmaxim.financeapp.core.network.ConnectivityObserver
import ru.labinmaxim.financeapp.feature.settings.presentation.LanguageViewModel
import ru.labinmaxim.financeapp.feature.security.presentation.LockScreen
import ru.labinmaxim.financeapp.feature.security.presentation.LockViewModel
import ru.labinmaxim.financeapp.feature.security.presentation.BiometricSheet
import ru.labinmaxim.financeapp.feature.security.presentation.PinSheet
import ru.labinmaxim.financeapp.feature.settings.presentation.CurrencySheet
import ru.labinmaxim.financeapp.feature.settings.presentation.SettingsItem
import ru.labinmaxim.financeapp.feature.settings.presentation.SettingsSheet
import ru.labinmaxim.financeapp.feature.settings.presentation.ThemeViewModel
import ru.labinmaxim.financeapp.ui.theme.ThemeMode
import ru.labinmaxim.financeapp.ui.theme.Shmrandroid2026maximlabinTheme
import javax.inject.Inject

private val FabExtraBottomSpacing = 6.dp
private val StatusBarSpacing = 44.dp
private const val RESTORED_BANNER_MS = 2_500L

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

    // The locale applied to this instance's resources, set in attachBaseContext.
    // When the user picks a different language we recreate() to re-apply it.
    private var appliedLanguageTag: String = AppLanguage.DEFAULT.tag

    override fun attachBaseContext(newBase: Context) {
        val language = LanguageStore.read(newBase)
        appliedLanguageTag = language.tag
        super.attachBaseContext(LocaleUpdater.wrap(newBase, language))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeViewModel: ThemeViewModel = hiltViewModel()
            val themeMode by themeViewModel.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            val languageViewModel: LanguageViewModel = hiltViewModel()
            val language by languageViewModel.language.collectAsStateWithLifecycle()
            LaunchedEffect(language) {
                if (language.tag != appliedLanguageTag) recreate()
            }

            Shmrandroid2026maximlabinTheme(darkTheme = darkTheme) {
                val lockViewModel: LockViewModel = hiltViewModel()
                val lockState by lockViewModel.uiState.collectAsStateWithLifecycle()
                if (lockState.isLocked) {
                    LockScreen(
                        state = lockState,
                        onDigit = lockViewModel::onDigit,
                        onDelete = lockViewModel::onDelete,
                    )
                } else {
                    FinanceAppRoot(
                        themeMode = themeMode,
                        onThemeModeSelected = themeViewModel::setThemeMode,
                        language = language,
                        onLanguageSelected = languageViewModel::setLanguage,
                    )
                }
            }
        }
    }
}

@Composable
private fun FinanceAppRoot(
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    language: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    connectivityViewModel: ConnectivityViewModel = hiltViewModel(),
) {
    val backStack = rememberNavBackStack(AppScreen.Expenses)
    val current = backStack.lastOrNull()
    val isTabScreen = current is AppScreen.Expenses || current is AppScreen.Income ||
        current is AppScreen.Accounts
    var showSettings by remember { mutableStateOf(false) }
    var showPin by remember { mutableStateOf(false) }
    var showCurrency by remember { mutableStateOf(false) }
    var showBiometric by remember { mutableStateOf(false) }
    val showFab = current is AppScreen.Expenses || current is AppScreen.Income ||
        current is AppScreen.Accounts
    val isOnline by connectivityViewModel.isOnline.collectAsStateWithLifecycle()
    // Let the user dismiss the offline banner; show it again next time the
    // connection drops (reset once we're back online).
    var offlineBannerDismissed by remember { mutableStateOf(false) }
    var wasOffline by remember { mutableStateOf(false) }
    var connectionRestored by remember { mutableStateOf(false) }
    LaunchedEffect(isOnline) {
        if (isOnline) {
            offlineBannerDismissed = false
            if (wasOffline) {
                wasOffline = false
                connectionRestored = true
                delay(RESTORED_BANNER_MS)
                connectionRestored = false
            }
        } else {
            wasOffline = true
            connectionRestored = false
        }
    }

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
            AppNavHost(
                backStack = backStack,
                contentPadding = innerPadding,
                onSettingsClick = { showSettings = true },
            )
            if (showSettings) {
                SettingsSheet(
                    onDismiss = { showSettings = false },
                    themeMode = themeMode,
                    onThemeModeSelected = onThemeModeSelected,
                    language = language,
                    onLanguageSelected = onLanguageSelected,
                    onItemClick = { item ->
                        showSettings = false
                        when (item) {
                            SettingsItem.ARTICLES -> backStack.add(AppScreen.Categories)
                            SettingsItem.PIN -> showPin = true
                            SettingsItem.CURRENCY -> showCurrency = true
                            SettingsItem.BIOMETRY -> showBiometric = true
                            else -> Unit
                        }
                    },
                    onAboutClick = {
                        showSettings = false
                        backStack.add(AppScreen.About)
                    },
                )
            }
            if (showPin) {
                PinSheet(onDismiss = { showPin = false })
            }
            if (showCurrency) {
                CurrencySheet(onDismiss = { showCurrency = false })
            }
            if (showBiometric) {
                BiometricSheet(onDismiss = { showBiometric = false })
            }
            OfflineBanner(
                visible = !isOnline && !offlineBannerDismissed,
                onClose = { offlineBannerDismissed = true },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = innerPadding.calculateTopPadding()),
            )
            ConnectionRestoredBanner(
                visible = connectionRestored,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = innerPadding.calculateTopPadding()),
            )
        }
    }
}
