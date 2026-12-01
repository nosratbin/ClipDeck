package com.clipdeck.app.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** A stored clip image, decoded off the main thread and downsampled to about [maxPx] on its long side. */
@Composable
fun ClipImage(
    path: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    maxPx: Int = 1440,
    contentScale: ContentScale = ContentScale.Fit,
) {
    val bitmap by produceState<ImageBitmap?>(null, path, maxPx) {
        value = withContext(Dispatchers.IO) { decodeSampled(path, maxPx)?.asImageBitmap() }
    }
    bitmap?.let { Image(it, contentDescription, modifier, contentScale = contentScale) }
}

private fun decodeSampled(path: String, maxPx: Int) = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxPx) sample *= 2
    BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
}.getOrNull()
