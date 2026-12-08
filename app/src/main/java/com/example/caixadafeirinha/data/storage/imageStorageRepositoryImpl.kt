package com.example.caixadafeirinha.data.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import com.example.caixadafeirinha.domain.repository.ImageStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject

class ImageStorageRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : ImageStorage {

    override suspend fun saveFromUri(uri: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val parsedUri = Uri.parse(uri)
            val bitmap = decodeScaledBitmap(parsedUri) ?: return@runCatching null

            val dir = File(context.filesDir, "product_images").apply { mkdirs() }
            val file = File(dir, "${UUID.randomUUID()}.jpg")

            file.outputStream().use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
            }

            bitmap.recycle()
            file.absolutePath
        }.getOrNull()
    }

    override suspend fun delete(path: String) {
        withContext(Dispatchers.IO) {
            runCatching { File(path).delete() }
        }
    }

    private fun decodeScaledBitmap(uri: Uri): Bitmap? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val maxSide = maxOf(info.size.width, info.size.height)
                if (maxSide > MAX_SIDE) {
                    val scale = MAX_SIDE.toFloat() / maxSide
                    decoder.setTargetSize(
                        (info.size.width * scale).toInt(),
                        (info.size.height * scale).toInt()
                    )
                }
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input)
            }
        }
    }

    private companion object {
        const val MAX_SIDE = 1024
    }
}
