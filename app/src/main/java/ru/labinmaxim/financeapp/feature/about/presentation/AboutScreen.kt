package ru.labinmaxim.financeapp.feature.about.presentation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yandex.div.DivDataTag
import com.yandex.div.core.Div2Context
import com.yandex.div.core.DivConfiguration
import com.yandex.div.core.expression.variables.DivVariableController
import com.yandex.div.core.view2.Div2View
import com.yandex.div.data.DivParsingEnvironment
import com.yandex.div.data.Variable
import com.yandex.div.json.ParsingErrorLogger
import com.yandex.div2.DivData
import org.json.JSONObject
import ru.labinmaxim.financeapp.BuildConfig
import ru.labinmaxim.financeapp.R

private const val ASSET_NAME = "about_screen.json"
private const val DIV_TAG = "about"

/**
 * "About" screen rendered entirely from a DivKit (BDUI) card shipped in assets.
 *
 * All dynamic content — theme colours, localized strings and the persisted visit
 * count — is expressed as DivKit variables (`@{...}` in the card) and fed through
 * a single [DivVariableController]. New values are pushed into the *same* running
 * view from [AndroidView]'s `update`, so a theme/language switch or a new visit
 * re-renders the card in place instead of rebuilding it.
 *
 * The card's "back" button navigates back through a BDUI action (see
 * [AboutDivActionHandler]); the tap counter is pure DivKit — an in-card
 * `set_variable` action with no host involvement.
 */
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    viewModel: AboutViewModel = hiltViewModel(),
) {
    val visits by viewModel.visits.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = MaterialTheme.colorScheme
    val repoUrl = stringResource(R.string.about_repo_url)

    val strings = AboutStrings(
        title = stringResource(R.string.about_title),
        subtitle = stringResource(R.string.about_subtitle),
        visitsLabel = stringResource(R.string.about_visits_label),
        visitsHint = stringResource(R.string.about_visits_hint),
        tapButton = stringResource(R.string.about_tap_button),
        repoButton = stringResource(R.string.about_repo_button),
        backButton = stringResource(R.string.about_back_button),
    )

    // Feeds the DivKit runtime; survives recomposition so `update` mutates the
    // already-bound card rather than recreating it.
    val variableController = remember { DivVariableController() }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { viewContext ->
            val activity = viewContext.findActivity()
                ?: error("AboutScreen must be hosted in an Activity")
            variableController.putOrUpdate(*aboutVariables(strings, colors, visits))
            val configuration = DivConfiguration.Builder(NoOpDivImageLoader())
                .divVariableController(variableController)
                .actionHandler(
                    AboutDivActionHandler(
                        onBack = onBack,
                        onOpenRepo = { openUrl(activity, repoUrl) },
                    ),
                )
                .visualErrorsEnabled(BuildConfig.DEBUG)
                .build()
            val divContext = Div2Context(
                baseContext = activity,
                configuration = configuration,
                lifecycleOwner = lifecycleOwner,
            )
            Div2View(divContext).apply {
                setData(loadCard(viewContext), DivDataTag(DIV_TAG))
            }
        },
        update = { variableController.putOrUpdate(*aboutVariables(strings, colors, visits)) },
        onRelease = Div2View::cleanup,
    )
}

private data class AboutStrings(
    val title: String,
    val subtitle: String,
    val visitsLabel: String,
    val visitsHint: String,
    val tapButton: String,
    val repoButton: String,
    val backButton: String,
)

private fun aboutVariables(
    strings: AboutStrings,
    colors: ColorScheme,
    visits: Int,
): Array<Variable> = arrayOf(
    Variable.ColorVariable("bg", colors.surface.toArgb()),
    Variable.ColorVariable("surface_variant", colors.surfaceVariant.toArgb()),
    Variable.ColorVariable("text", colors.onSurface.toArgb()),
    Variable.ColorVariable("text_secondary", colors.onSurfaceVariant.toArgb()),
    Variable.ColorVariable("accent", colors.primary.toArgb()),
    Variable.ColorVariable("on_accent", colors.onPrimary.toArgb()),
    Variable.StringVariable("title", strings.title),
    Variable.StringVariable("subtitle", strings.subtitle),
    Variable.StringVariable("visits_label", strings.visitsLabel),
    Variable.StringVariable("visits_hint", strings.visitsHint),
    Variable.StringVariable("tap_button", strings.tapButton),
    Variable.StringVariable("repo_button", strings.repoButton),
    Variable.StringVariable("back_button", strings.backButton),
    Variable.IntegerVariable("visit_count", visits.toLong()),
)

private fun loadCard(context: Context): DivData {
    val raw = context.assets.open(ASSET_NAME).bufferedReader().use { it.readText() }
    val json = JSONObject(raw)
    val templates = json.optJSONObject("templates")
    val card = json.getJSONObject("card")
    val environment = DivParsingEnvironment(ParsingErrorLogger.LOG).apply {
        if (templates != null) parseTemplates(templates)
    }
    return DivData(environment, card)
}

private fun openUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
    runCatching { context.startActivity(intent) }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
