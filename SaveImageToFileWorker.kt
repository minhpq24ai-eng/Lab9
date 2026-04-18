package com.example.myapplication.workers

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.myapplication.DELAY_TIME_MILLIS
import com.example.myapplication.KEY_IMAGE_URI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "SaveImageToFileWorker"

class SaveImageToFileWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    private val title = "Blurred Image"
    private val dateFormatter = SimpleDateFormat(
        "yyyy.MM.dd 'at' HH:mm:ss z",
        Locale.getDefault()
    )

    override suspend fun doWork(): Result {
        makeStatusNotification("Saving image", applicationContext)

        return withContext(Dispatchers.IO) {
            try {
                delay(DELAY_TIME_MILLIS)
                val resourceUri = inputData.getString(KEY_IMAGE_URI)
                val resolver = applicationContext.contentResolver
                val bitmap = BitmapFactory.decodeStream(
                    resolver.openInputStream(Uri.parse(resourceUri))
                )
                val imageUrl = MediaStore.Images.Media.insertImage(
                    resolver, bitmap, title, dateFormatter.format(Date())
                )
                if (!imageUrl.isNullOrEmpty()) {
                    val outputData = workDataOf(KEY_IMAGE_URI to imageUrl)

                    Result.success(outputData)
                } else {
                    Log.e(TAG, "Writing to MediaStore failed")
                    Result.failure()
                }
            } catch (exception: Exception) {
                Log.e(TAG, "Unable to save image to Gallery", exception)
                Result.failure()
            }
        }
    }
}
