package com.example.myapplication.data

import android.content.Context
import android.net.Uri
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.myapplication.KEY_BLUR_LEVEL
import com.example.myapplication.KEY_IMAGE_URI
import com.example.myapplication.TAG_OUTPUT
import com.example.myapplication.TAG_PROGRESS
import com.example.myapplication.workers.BlurWorker
import com.example.myapplication.workers.CleanupWorker
import com.example.myapplication.workers.SaveImageToFileWorker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface BlurRepository {
    val outputWorkInfo: Flow<WorkInfo?>
    val progressWorkInfo: Flow<WorkInfo?>
    fun applyBlur(blurLevel: Int)
    fun cancelWork()
}

class WorkManagerBlurRepository(context: Context) : BlurRepository {
    private var imageUri: Uri = Uri.parse("https://d28clw9klscyzj.cloudfront.net/legacy/assets/2016-01-31/files/1045.jpg")
    private val workManager = WorkManager.getInstance(context)

    override val outputWorkInfo: Flow<WorkInfo?> = workManager.getWorkInfosByTagFlow(TAG_OUTPUT)
        .map { it.firstOrNull() }

    override val progressWorkInfo: Flow<WorkInfo?> = workManager.getWorkInfosByTagFlow(TAG_PROGRESS)
        .map { it.firstOrNull() }

    override fun applyBlur(blurLevel: Int) {
        // Add WorkRequest to Cleanup temporary images
        var continuation = workManager
            .beginUniqueWork(
                "IMAGE_MANIPULATION_WORK_NAME",
                ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequest.from(CleanupWorker::class.java)
            )

        // Add WorkRequest to blur the image
        val blurRequest = OneTimeWorkRequestBuilder<BlurWorker>()
            .setInputData(createInputDataForWorkRequest(blurLevel, imageUri))
            .addTag(TAG_PROGRESS) // Thêm tag để UI có thể lấy output trung gian
            .build()

        continuation = continuation.then(blurRequest)

        // Add WorkRequest to save the image to the filesystem
        val save = OneTimeWorkRequestBuilder<SaveImageToFileWorker>()
            .addTag(TAG_OUTPUT)
            .build()

        continuation = continuation.then(save)

        // Start the work
        continuation.enqueue()
    }

    override fun cancelWork() {
        workManager.cancelUniqueWork("IMAGE_MANIPULATION_WORK_NAME")
    }

    private fun createInputDataForWorkRequest(blurLevel: Int, imageUri: Uri): Data {
        val builder = Data.Builder()
        builder.putString(KEY_IMAGE_URI, imageUri.toString())
        builder.putInt(KEY_BLUR_LEVEL, blurLevel)
        return builder.build()
    }
}
