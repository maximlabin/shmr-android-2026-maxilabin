package ru.labinmaxim.financeapp.feature.about.presentation

import com.yandex.div.core.DivActionHandler
import com.yandex.div.core.DivViewFacade
import com.yandex.div.json.expressions.ExpressionResolver
import com.yandex.div2.DivAction

/**
 * Bridges DivKit (BDUI) actions fired from the "About" card back into the host
 * app. The card's buttons carry custom `finance-app://…` action URLs; this
 * handler intercepts them — most importantly `finance-app://back`, which pops the
 * navigation stack, so "back" navigation is driven entirely by a BDUI action.
 * Any other action (e.g. the in-card `div-action://set_variable` tap counter) is
 * left to DivKit's default handling via [super].
 */
class AboutDivActionHandler(
    private val onBack: () -> Unit,
    private val onOpenRepo: () -> Unit,
) : DivActionHandler() {

    override fun handleAction(
        action: DivAction,
        view: DivViewFacade,
        resolver: ExpressionResolver,
    ): Boolean {
        val uri = action.url?.evaluate(resolver)
        if (uri != null && uri.scheme == SCHEME) {
            when (uri.host) {
                HOST_BACK -> onBack()
                HOST_OPEN_REPO -> onOpenRepo()
                else -> return super.handleAction(action, view, resolver)
            }
            return true
        }
        return super.handleAction(action, view, resolver)
    }

    private companion object {
        const val SCHEME = "finance-app"
        const val HOST_BACK = "back"
        const val HOST_OPEN_REPO = "open-repo"
    }
}
