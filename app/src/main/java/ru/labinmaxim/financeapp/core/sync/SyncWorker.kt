package ru.labinmaxim.financeapp.core.sync

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException
import java.time.LocalDate

/**
 * Background sync: first drains the offline mutation queue (retries on network
 * failure), then pulls fresh server data into Room. Scheduled periodically and
 * on-connectivity by [SyncManager].
 *
 * Failures are logged (never silently swallowed) so it's possible to see whether
 * the worker ran and why it retried; [CancellationException] is rethrown so a
 * cancelled run isn't mistaken for a failure.
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val remoteSync: RemoteSync,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        Log.d(TAG, "Sync started (attempt ${runAttemptCount + 1})")

        val drained = try {
            remoteSync.drainPendingOperations()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Draining the offline queue failed; will retry", e)
            return Result.retry()
        }
        if (!drained) {
            Log.w(TAG, "Offline queue not fully drained (network/server error); will retry")
            return Result.retry()
        }

        return try {
            val today = LocalDate.now()
            remoteSync.pullAll(
                startDate = today.withDayOfMonth(1).toString(),
                endDate = today.toString(),
            )
            Log.d(TAG, "Sync succeeded")
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Pulling fresh data failed; will retry", e)
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "SyncWorker"
        const val UNIQUE_PERIODIC = "finance_periodic_sync"
        const val UNIQUE_ONE_TIME = "finance_one_time_sync"
    }
}
