package com.aiphoto.mentor.domain.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

object ImageProcessor {

    private const val MAX_DIMENSION = 512
    private const val COMPRESS_QUALITY = 85
    private const val TAG = "ImageProcessor"

    /**
     * Resizes an image to max 512x512 while maintaining aspect ratio.
     * No letterboxing - the largest dimension is scaled to 512.
     *
     * @param context Application context
     * @param imageUri URI of the source image
     * @return File path of the processed image, or null if processing failed
     */
    suspend fun resizeImage(context: Context, imageUri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            // Decode bounds first to get dimensions without loading full bitmap
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            context.contentResolver.openInputStream(imageUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, options)
            }

            val originalWidth = options.outWidth
            val originalHeight = options.outHeight

            if (originalWidth <= 0 || originalHeight <= 0) {
                Log.e(TAG, "Invalid image dimensions: $originalWidth x $originalHeight")
                return@withContext null
            }

            Log.d(TAG, "Original dimensions: $originalWidth x $originalHeight")

            // Calculate scale factor to fit within MAX_DIMENSION while maintaining aspect ratio
            val scaleFactor = calculateScaleFactor(originalWidth, originalHeight)

            val newWidth = (originalWidth / scaleFactor).toInt()
            val newHeight = (originalHeight / scaleFactor).toInt()

            Log.d(TAG, "Target dimensions: $newWidth x $newHeight")

            // Decode the actual bitmap with calculated sample size
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = kotlin.math.ceil(scaleFactor).toInt().coerceAtLeast(1)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }

            val bitmap = context.contentResolver.openInputStream(imageUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: run {
                Log.e(TAG, "Failed to decode bitmap")
                return@withContext null
            }

            // If the sampled bitmap is still larger than needed, resize it
            val processedBitmap = if (bitmap.width > MAX_DIMENSION || bitmap.height > MAX_DIMENSION) {
                val finalScale = min(
                    MAX_DIMENSION.toFloat() / bitmap.width,
                    MAX_DIMENSION.toFloat() / bitmap.height
                )
                val finalWidth = (bitmap.width * finalScale).toInt()
                val finalHeight = (bitmap.height * finalScale).toInt()

                Bitmap.createScaledBitmap(bitmap, finalWidth, finalHeight, true).also {
                    if (it != bitmap) {
                        bitmap.recycle()
                    }
                }
            } else {
                bitmap
            }

            // Save to cache directory
            val outputFile = File(
                context.cacheDir,
                "resized_${System.currentTimeMillis()}.jpg"
            )

            FileOutputStream(outputFile).use { out ->
                processedBitmap.compress(Bitmap.CompressFormat.JPEG, COMPRESS_QUALITY, out)
            }

            // Recycle bitmap to free memory
            processedBitmap.recycle()

            Log.d(TAG, "Processed image saved to: ${outputFile.absolutePath}")
            Log.d(TAG, "File size: ${outputFile.length() / 1024} KB")

            outputFile.absolutePath

        } catch (e: Exception) {
            Log.e(TAG, "Image processing failed", e)
            null
        }
    }

    /**
     * Alternative method that takes a file path directly (for camera captures)
     */
    suspend fun resizeImage(context: Context, filePath: String): String? = withContext(Dispatchers.IO) {
        try {
            val file = File(filePath)
            if (!file.exists()) {
                Log.e(TAG, "File does not exist: $filePath")
                return@withContext null
            }

            // Decode bounds
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(filePath, options)

            val originalWidth = options.outWidth
            val originalHeight = options.outHeight

            if (originalWidth <= 0 || originalHeight <= 0) {
                Log.e(TAG, "Invalid image dimensions")
                return@withContext null
            }

            Log.d(TAG, "Original file size: ${file.length() / 1024} KB")
            Log.d(TAG, "Original dimensions: $originalWidth x $originalHeight")

            // Calculate new dimensions
            val scaleFactor = calculateScaleFactor(originalWidth, originalHeight)
            val newWidth = (originalWidth / scaleFactor).toInt()
            val newHeight = (originalHeight / scaleFactor).toInt()

            // Decode with scaling - use ceil for proper sample size calculation
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = kotlin.math.ceil(scaleFactor).toInt().coerceAtLeast(1)
            }

            val bitmap = BitmapFactory.decodeFile(filePath, decodeOptions)
                ?: return@withContext null

            // Final resize if needed
            val processedBitmap = if (bitmap.width > MAX_DIMENSION || bitmap.height > MAX_DIMENSION) {
                val finalScale = min(
                    MAX_DIMENSION.toFloat() / bitmap.width,
                    MAX_DIMENSION.toFloat() / bitmap.height
                )
                val finalWidth = (bitmap.width * finalScale).toInt()
                val finalHeight = (bitmap.height * finalScale).toInt()

                Bitmap.createScaledBitmap(bitmap, finalWidth, finalHeight, true).also {
                    if (it != bitmap) bitmap.recycle()
                }
            } else {
                bitmap
            }

            // Save processed image
            val outputFile = File(
                context.cacheDir,
                "resized_${System.currentTimeMillis()}.jpg"
            )

            FileOutputStream(outputFile).use { out ->
                processedBitmap.compress(Bitmap.CompressFormat.JPEG, COMPRESS_QUALITY, out)
            }

            processedBitmap.recycle()

            Log.d(TAG, "Processed: ${processedBitmap.width}x${processedBitmap.height}, " +
                    "File size: ${outputFile.length() / 1024} KB")

            outputFile.absolutePath

        } catch (e: Exception) {
            Log.e(TAG, "Image processing failed", e)
            null
        }
    }

    /**
     * Calculate scale factor so that the larger dimension fits within MAX_DIMENSION
     */
    private fun calculateScaleFactor(width: Int, height: Int): Float {
        val maxDim = max(width, height)
        return if (maxDim > MAX_DIMENSION) {
            maxDim.toFloat() / MAX_DIMENSION
        } else {
            1f
        }
    }

    /**
     * Clean up old processed images from cache
     */
    fun cleanupCache(context: Context) {
        try {
            context.cacheDir.listFiles { file ->
                file.name.startsWith("resized_") || file.name.startsWith("captured_")
            }?.forEach { it.delete() }
        } catch (e: Exception) {
            Log.e(TAG, "Cache cleanup failed", e)
        }
    }
}
