package ru.labinmaxim.financeapp.core.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** Schedules background synchronization via WorkManager. */
interface SyncManager {
    /** Enqueues a one-time sync that runs as soon as the network is available. */
    fun requestSync()

    /** Ensures the every-2-hours periodic sync is scheduled (call at app start). */
    fun schedulePeriodicSync()
}

@Singleton
class SyncManagerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : SyncManager {

    private val workManager get() = WorkManager.getInstance(context)

    private val connectedConstraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    override fun requestSync() {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(connectedConstraints)
            .build()
        workManager.enqueueUniqueWork(
            SyncWorker.UNIQUE_ONE_TIME,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    override fun schedulePeriodicSync() {
        val request = PeriodicWorkRequestBuilder<SyncWorker>(SYNC_INTERVAL_HOURS, TimeUnit.HOURS)
            .setConstraints(connectedConstraints)
            .build()
        workManager.enqueueUniquePeriodicWork(
            SyncWorker.UNIQUE_PERIODIC,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    private companion object {
        const val SYNC_INTERVAL_HOURS = 2L
    }
}
