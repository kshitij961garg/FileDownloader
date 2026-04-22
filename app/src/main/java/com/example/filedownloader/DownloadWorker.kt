package com.example.filedownloader

import android.content.Context
import android.os.Environment
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

class DownloadWorker(
    private val context: Context,
    private val params: WorkerParameters
) : Worker(
    context, params
) {

    companion object {
        const val FILE_URL =
            "https://download.samplelib.com/mp4/sample-5s.mp4"
        const val FILE_NAME = "sample_video.mp4"
        const val PROGRESS = "PROGRESS"
        const val TAG = "download_worker"
    }

    override fun doWork(): Result {
        setForegroundAsync(NotificationHelper.createForegroundInfo(context, 0))
        return try {
            val url = URL(FILE_URL)
            val connection = url.openConnection() as HttpURLConnection
            connection.connect()

            val fileSize = connection.contentLength
            val folder =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(folder, "MyFile.mp4")
            val outputStream = FileOutputStream(file)
            val inputStream = connection.inputStream

            val buffer = ByteArray(8192)
            var bytesRead: Int
            var bytesDownloaded = 0L

            while (inputStream.read(buffer).also {
                    bytesRead = it
                } != -1) {

                if (isStopped) {
                    inputStream.close()
                    outputStream.close()
                    file.delete()
                    return Result.failure()
                }
                outputStream.write(buffer, 0, bytesRead)
                bytesDownloaded += bytesRead

                val progress = if (fileSize > 0) {
                    ((bytesDownloaded * 100) / fileSize).toInt()
                } else {
                    0
                }

                setForegroundAsync(NotificationHelper.createForegroundInfo(context, progress))
                setProgressAsync(workDataOf(PROGRESS to progress))
            }
            inputStream.close()
            outputStream.close()
            connection.disconnect()
            NotificationHelper.showCompletedNotification(context)
            Result.success()
        } catch (e: Exception) {
            NotificationHelper.showFailedNotification(context)
            Result.failure()
        }

    }
}