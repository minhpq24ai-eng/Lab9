package com.example.myapplication.workers

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.myapplication.DELAY_TIME_MILLIS
import com.example.myapplication.KEY_BLUR_LEVEL
import com.example.myapplication.KEY_IMAGE_URI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private const val TAG = "BlurWorker"

class BlurWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        val resourceUri = inputData.getString(KEY_IMAGE_URI)
        val blurLevel = inputData.getInt(KEY_BLUR_LEVEL, 1)

        makeStatusNotification("Blurring image", applicationContext)

        return withContext(Dispatchers.IO) {
            try {
                // Add a delay to see the notifications
                delay(DELAY_TIME_MILLIS)

                if (resourceUri.isNullOrEmpty()) {
                    Log.e(TAG, "Invalid input uri")
                    throw IllegalArgumentException("Invalid input uri")
                }

                val bitmap = if (resourceUri.startsWith("http")) {
                    // Tải ảnh từ URL
                    val url = URL(resourceUri)
                    val connection = url.openConnection() as HttpURLConnection
                    connection.doInput = true
                    connection.connect()
                    val input = connection.inputStream
                    BitmapFactory.decodeStream(input)
                } else {
                    // Đọc ảnh từ URI nội bộ
                    val resolver = applicationContext.contentResolver
                    BitmapFactory.decodeStream(
                        resolver.openInputStream(Uri.parse(resourceUri))
                    )
                }

                if (bitmap == null) {
                    Log.e(TAG, "Failed to decode bitmap")
                    return@withContext Result.failure()
                }

                // Thực hiện làm mờ thật sự
                val output = blurBitmap(bitmap, blurLevel, applicationContext)

                // Write bitmap to a temp file
                val outputUri = writeBitmapToFile(applicationContext, output)

                val outputData = workDataOf(KEY_IMAGE_URI to outputUri.toString())

                Result.success(outputData)
            } catch (throwable: Throwable) {
                Log.e(TAG, "Error applying blur", throwable)
                Result.failure()
            }
        }
    }
}
