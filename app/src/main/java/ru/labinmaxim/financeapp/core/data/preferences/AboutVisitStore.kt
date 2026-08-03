package ru.labinmaxim.financeapp.core.data.preferences

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persists how many times the "About" screen has been opened. Backed by
 * [android.content.SharedPreferences] so the count survives process death and
 * app restarts, and mirrored as a [StateFlow] for the UI. Single writer (this
 * app), so the in-memory flow and the store never diverge.
 */
@Singleton
class AboutVisitStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _visits = MutableStateFlow(prefs.getInt(KEY_VISITS, 0))
    val visits: StateFlow<Int> = _visits.asStateFlow()

    /** Records one more visit and returns the new total. */
    fun recordVisit(): Int {
        val next = _visits.value + 1
        prefs.edit { putInt(KEY_VISITS, next) }
        _visits.value = next
        return next
    }

    private companion object {
        const val PREFS_NAME = "app_settings"
        const val KEY_VISITS = "about_visit_count"
    }
}
