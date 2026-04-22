package com.example.filedownloader

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager


@Composable
fun FileDownloader() {

    val context = LocalContext.current

    val workInfo by WorkManager.getInstance(context)
        .getWorkInfosByTagLiveData(DownloadWorker.TAG)
        .observeAsState()

    val info = workInfo?.firstOrNull()
    val progress = info?.progress?.getInt(DownloadWorker.PROGRESS, 0) ?: 0

    val status = when (info?.state) {
        WorkInfo.State.RUNNING -> "Downloading"
        WorkInfo.State.SUCCEEDED -> "Download Complete ✅"
        WorkInfo.State.FAILED -> "Download Failed ❌"
        WorkInfo.State.CANCELLED -> "Download Cancelled"
        WorkInfo.State.ENQUEUED -> "Queued..."
        else -> "Ready to Download"
    }

    val isDownloading = info?.state == WorkInfo.State.RUNNING

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "File Downloader",
            color = Color.Blue,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "File: ${DownloadWorker.FILE_NAME}",
            fontSize = 20.sp,
            color = Color.Blue
        )

        Spacer(modifier = Modifier.height(20.dp))

        LinearProgressIndicator(
            progress = {
                progress / 100f
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "$progress%")

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = status)

        Spacer(modifier = Modifier.height(32.dp))


        Button(
            onClick = {
                startDownload(context)
            },
            enabled = !isDownloading
        ) {
            Text(
                text = if (isDownloading) "Downloading ..." else "Download",
                fontSize = 20.sp,
                color = Color.Blue
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isDownloading) {
            Button(
                onClick = {
                    WorkManager.getInstance(context)
                        .cancelAllWorkByTag(DownloadWorker.TAG)
                }
            ) {
                Text("Cancel", textAlign = TextAlign.Center)
            }
        }
    }
}

private fun startDownload(context: Context) {
   val constraints = Constraints.Builder()
       .setRequiredNetworkType(NetworkType.CONNECTED)
       .build()
    val workRequest = OneTimeWorkRequestBuilder<DownloadWorker>()
        .setConstraints(constraints)
        .addTag(DownloadWorker.TAG)
        .build()

    WorkManager.getInstance(context).enqueue(workRequest)
}