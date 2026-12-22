package com.example.myplants.logic

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import java.io.File

// Сохраняет уменьшенную копию фото в папку приложения
// Возвращает путь к файлу или null при ошибке
fun savePhoto(context: Context, uri: Uri): String? {
    try {
        val bitmap = loadSmallBitmap(context, uri) ?: return null

        // Время в имени, чтобы имена не повторялись
        val file = File(context.filesDir, "plant_${System.currentTimeMillis()}.jpg")
        file.outputStream().use { stream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
        }
        return file.absolutePath
    } catch (e: Exception) {
        return null
    }
}

// Открывает фото в уменьшенном размере
private fun loadSmallBitmap(context: Context, uri: Uri): Bitmap? {
    // Для Android 9 и выше
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            // Уменьшаем примерно до 1000 точек
            val scale = maxOf(info.size.width, info.size.height) / 1000
            if (scale > 1) {
                decoder.setTargetSampleSize(scale)
            }
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    }

    // Для старых версий уменьшаем в 4 раза
    val options = BitmapFactory.Options()
    options.inSampleSize = 4
    return context.contentResolver.openInputStream(uri).use { stream ->
        BitmapFactory.decodeStream(stream, null, options)
    }
}

// Удаляет файл с фото
fun deletePhoto(path: String?) {
    if (path != null) {
        File(path).delete()
    }
}
