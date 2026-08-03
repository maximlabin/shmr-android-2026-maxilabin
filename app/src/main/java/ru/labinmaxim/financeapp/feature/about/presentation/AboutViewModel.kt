package ru.labinmaxim.financeapp.feature.about.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ru.labinmaxim.financeapp.core.data.preferences.AboutVisitStore
import ru.labinmaxim.financeapp.di.IoDispatcher
import javax.inject.Inject

/**
 * Counts one visit per navigation to the "About" screen (the ViewModel is
 * created once per nav entry) and exposes the persisted running total, which
 * survives app restarts via [AboutVisitStore]. The write happens on the IO
 * dispatcher, off the main thread.
 */
@HiltViewModel
class AboutViewModel @Inject constructor(
    store: AboutVisitStore,
    @IoDispatcher ioDispatcher: CoroutineDispatcher,
) : ViewModel() {

    val visits: StateFlow<Int> = store.visits

    init {
        viewModelScope.launch(ioDispatcher) { store.recordVisit() }
    }
}
