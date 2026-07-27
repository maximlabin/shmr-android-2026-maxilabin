package ru.labinmaxim.financeapp.core.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate

/**
 * Background sync: first drains the offline mutation queue (retries on network
 * failure), then pulls fresh server data into Room. Scheduled periodically and
 * on-connectivity by [SyncManager].
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val remoteSync: RemoteSync,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val drained = try {
            remoteSync.drainPendingOperations()
        } catch (e: Exception) {
            return Result.retry()
        }
        if (!drained) return Result.retry()

        return try {
            val today = LocalDate.now()
            remoteSync.pullAll(
                startDate = today.withDayOfMonth(1).toString(),
                endDate = today.toString(),
            )
            Result.success()
        } catch (e: Exception) {
            // Queue is already flushed; a failed pull can just wait for next run.
            Result.retry()
        }
    }

    companion object {
        const val UNIQUE_PERIODIC = "finance_periodic_sync"
        const val UNIQUE_ONE_TIME = "finance_one_time_sync"
    }
}
