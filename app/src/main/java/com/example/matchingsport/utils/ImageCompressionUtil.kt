package com.example.matchingsport.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.content.Context
import java.io.File
import java.io.FileOutputStream

/**
 * Utility for compressing images before upload.
 * Reduces file size while maintaining acceptable quality.
 */
object ImageCompressionUtil {

    /**
     * Compresses an image from URI.
     *
     * @param context Application context
     * @param uri Image URI from gallery/camera
     * @param quality JPEG quality (0-100, default 80)
     * @param maxWidth Maximum width in pixels (default 1080)
     * @param maxHeight Maximum height in pixels (default 1080)
     * @return Compressed file
     */
    fun compressImage(
        context: Context,
        uri: Uri,
        quality: Int = 80,
        maxWidth: Int = 1080,
        maxHeight: Int = 1080
    ): File {
        // Read and decode bitmap with inSampleSize to reduce memory
        val bitmap = decodeSampledBitmapFromUri(context, uri, maxWidth, maxHeight)

        // Create compressed file
        val compressedFile = File(context.cacheDir, "compressed_${System.currentTimeMillis()}.jpg")

        // Compress and write to file
        FileOutputStream(compressedFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, fos)
        }

        bitmap.recycle()
        return compressedFile
    }

    /**
     * Decodes bitmap with inSampleSize to reduce memory usage.
     */
    private fun decodeSampledBitmapFromUri(
        context: Context,
        uri: Uri,
        reqWidth: Int,
        reqHeight: Int
    ): Bitmap {
        val inputStream = context.contentResolver.openInputStream(uri)!!

        // First decode with inJustDecodeBounds=true to check dimensions
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeStream(inputStream, null, options)
        inputStream.close()

        // Calculate inSampleSize
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)

        // Decode bitmap with inSampleSize set
        val input2 = context.contentResolver.openInputStream(uri)!!
        options.inJustDecodeBounds = false
        val bitmap = BitmapFactory.decodeStream(input2, null, options)!!
        input2.close()

        return bitmap
    }

    /**
     * Calculates the appropriate inSampleSize for bitmap downsampling.
     */
    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2

            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    /**
     * Gets file size in MB.
     */
    fun getFileSizeInMB(file: File): Double {
        return file.length() / (1024.0 * 1024.0)
    }
}

