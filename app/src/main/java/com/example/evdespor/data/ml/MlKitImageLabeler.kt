package com.example.evdespor.data.ml

import android.content.Context
import androidx.core.net.toUri
import com.example.evdespor.domain.model.ImageLabel
import com.example.evdespor.domain.repository.ImageLabeler
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Google ML Kit görüntü etiketleme (uygulamaya gömülü model).
 * İnternet gerektirmez; fotoğraf cihazdan dışarı çıkmaz.
 */
class MlKitImageLabeler(context: Context) : ImageLabeler {

    private val appContext = context.applicationContext

    private val labeler by lazy {
        ImageLabeling.getClient(
            ImageLabelerOptions.Builder()
                .setConfidenceThreshold(0.3f)
                .build()
        )
    }

    override suspend fun label(imageUri: String): List<ImageLabel> {
        val image = withContext(Dispatchers.IO) {
            InputImage.fromFilePath(appContext, imageUri.toUri())
        }
        return suspendCancellableCoroutine { continuation ->
            labeler.process(image)
                .addOnSuccessListener { labels ->
                    continuation.resume(labels.map { ImageLabel(it.text, it.confidence) })
                }
                .addOnFailureListener { error -> continuation.resumeWithException(error) }
        }
    }
}
