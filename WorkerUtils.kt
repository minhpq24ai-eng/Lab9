package com.example.myapplication.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.myapplication.CHANNEL_ID
import com.example.myapplication.NOTIFICATION_ID
import com.example.myapplication.NOTIFICATION_TITLE
import com.example.myapplication.R
import com.example.myapplication.VERBOSE_NOTIFICATION_CHANNEL_DESCRIPTION
import com.example.myapplication.VERBOSE_NOTIFICATION_CHANNEL_NAME
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

fun makeStatusNotification(message: String, context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val name = VERBOSE_NOTIFICATION_CHANNEL_NAME
        val description = VERBOSE_NOTIFICATION_CHANNEL_DESCRIPTION
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(CHANNEL_ID, name, importance)
        channel.description = description

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager?
        notificationManager?.createNotificationChannel(channel)
    }

    val builder = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setContentTitle(NOTIFICATION_TITLE)
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setVibrate(LongArray(0))

    // Check permission for Android 13+
    try {
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
    } catch (e: SecurityException) {
        // Handle missing permission
    }
}

/**
 * Làm mờ Bitmap bằng RenderScript
 */
fun blurBitmap(bitmap: Bitmap, blurLevel: Int, context: Context): Bitmap {
    val input = Bitmap.createScaledBitmap(bitmap, bitmap.width, bitmap.height, false)
    val output = Bitmap.createBitmap(input)

    val rs = RenderScript.create(context)
    val intrinsicBlur = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs))
    val allocationIn = Allocation.createFromBitmap(rs, input)
    val allocationOut = Allocation.createFromBitmap(rs, output)

    // Thiết lập độ mờ (1f đến 25f). Chúng ta nhân level (1,2,3) với 8 để thấy rõ hiệu ứng.
    val radius = (blurLevel * 8f).coerceIn(1f, 25f)
    intrinsicBlur.setRadius(radius)
    intrinsicBlur.setInput(allocationIn)
    intrinsicBlur.forEach(allocationOut)
    allocationOut.copyTo(output)

    rs.destroy()
    return output
}

fun writeBitmapToFile(applicationContext: Context, bitmap: Bitmap): Uri {
    val name = String.format("blur-filter-output-%s.png", UUID.randomUUID().toString())
    val outputDir = File(applicationContext.filesDir, "blur_filter_outputs")
    if (!outputDir.exists()) {
        outputDir.mkdirs()
    }
    val outputFile = File(outputDir, name)
    var out: FileOutputStream? = null
    try {
        out = FileOutputStream(outputFile)
        bitmap.compress(Bitmap.CompressFormat.PNG, 0 /* ignored for PNG */, out)
    } finally {
        out?.let {
            try {
                it.close()
            } catch (ignore: Exception) {
            }
        }
    }
    return Uri.fromFile(outputFile)
}
