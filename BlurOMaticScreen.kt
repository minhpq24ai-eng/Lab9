package com.example.myapplication.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import coil.compose.AsyncImage
import com.example.myapplication.R

import com.example.myapplication.KEY_IMAGE_URI

@Composable
fun BlurOMaticScreen(
    modifier: Modifier = Modifier,
    blurViewModel: BlurViewModel = viewModel(factory = BlurViewModel.Factory)
) {
    val blurLevel by blurViewModel.blurLevel.collectAsState()
    val workInfo by blurViewModel.outputWorkInfo.collectAsState()
    val progressInfo by blurViewModel.progressWorkInfo.collectAsState()

    // Ưu tiên lấy URI từ SaveImageToFileWorker (outputWorkInfo), 
    // nếu chưa có hoặc Save bị lỗi thì lấy từ BlurWorker (progressWorkInfo)
    val outputUri = workInfo?.outputData?.getString(KEY_IMAGE_URI)
        ?: progressInfo?.outputData?.getString(KEY_IMAGE_URI)

    val imageModel = outputUri ?: "https://d28clw9klscyzj.cloudfront.net/legacy/assets/2016-01-31/files/1045.jpg"

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.blur_image),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Hiển thị trạng thái lỗi nếu có
        if (workInfo?.state == androidx.work.WorkInfo.State.FAILED) {
            Text(
                text = "Failed to save image to gallery, showing temporary blurred image.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Hiển thị ảnh (ảnh gốc hoặc ảnh đã mờ nếu có)
        AsyncImage(
            model = imageModel,
            contentDescription = null,
            modifier = Modifier
                .size(300.dp)
                .padding(bottom = 16.dp),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = stringResource(R.string.select_blur_amount),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            BlurLevelOptions(
                selectedLevel = blurLevel,
                onLevelSelected = { blurViewModel.updateBlurLevel(it) }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (workInfo?.state?.isFinished == false) {
                Button(
                    onClick = { blurViewModel.cancelWork() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.cancel))
                }
                Spacer(modifier = Modifier.width(8.dp))
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else {
                Button(
                    onClick = { blurViewModel.applyBlur() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.go))
                }
            }

            if (workInfo?.state == androidx.work.WorkInfo.State.SUCCEEDED) {
                Button(
                    onClick = { /* TODO: open file */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.see_file))
                }
            }
        }
    }
}

@Composable
fun BlurLevelOptions(
    selectedLevel: Int,
    onLevelSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val levels = listOf(
        1 to R.string.blur_lv_1,
        2 to R.string.blur_lv_2,
        3 to R.string.blur_lv_3
    )
    Column(modifier = modifier.selectableGroup()) {
        levels.forEach { (level, stringRes) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (level == selectedLevel),
                        onClick = { onLevelSelected(level) },
                        role = Role.RadioButton
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (level == selectedLevel),
                    onClick = null
                )
                Text(
                    text = stringResource(stringRes),
                    modifier = Modifier.padding(start = 16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
