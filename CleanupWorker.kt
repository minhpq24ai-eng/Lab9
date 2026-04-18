package com.example.myapplication.workers

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.myapplication.DELAY_TIME_MILLIS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

private const val TAG = "CleanupWorker"

class CleanupWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        makeStatusNotification("Cleaning up temporary files", applicationContext)

        return withContext(Dispatchers.IO) {
            try {
                delay(DELAY_TIME_MILLIS)

                val outputDir = File(applicationContext.filesDir, "blur_filter_outputs")
                if (outputDir.exists()) {
                    val entries = outputDir.listFiles()
                    if (entries != null) {
                        for (entry in entries) {
                            val name = entry.name
                            if (name.isNotEmpty() && name.endsWith(".png")) {
                                val deleted = entry.delete()
                                Log.i(TAG, "Deleted $name - $deleted")
                            }
                        }
                    }
                }
                Result.success()
            } catch (exception: Exception) {
                Log.e(TAG, "Error cleaning up temporary files", exception)
                Result.failure()
            }
        }
    }
}
