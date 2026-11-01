package com.littlebridge.nudgey.auth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.domain.profile.ProfileAvatarStore
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

/**
 * Copies a picked photo into app storage, keyed by account. Google accounts
 * keep their remote Firebase photo until the user sets a custom image.
 */
class AndroidProfileAvatarStore(
    context: Context,
    private val dispatchers: AppDispatchers,
) : ProfileAvatarStore {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val revision = MutableStateFlow(0L)
    private val directory = File(appContext.filesDir, DIRECTORY_NAME)

    override fun observe(userId: String): Flow<String?> =
        revision.map { prefs.getString(key(userId), null) }
            .flowOn(dispatchers.io)

    override suspend fun save(userId: String, uri: String): String? = withContext(dispatchers.io) {
        val bitmap = runCatching {
            ImageDecoder.decodeBitmap(
                ImageDecoder.createSource(appContext.contentResolver, Uri.parse(uri)),
            ) { decoder, _, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        }.getOrNull() ?: return@withContext null

        val scaled = bitmap.scaledForAvatar()
        if (scaled !== bitmap) bitmap.recycle()
        val file = fileFor(userId)
        directory.mkdirs()
        runCatching {
            file.outputStream().use { output ->
                scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
            }
        }.onFailure {
            scaled.recycle()
            return@withContext null
        }
        scaled.recycle()
        prefs.edit().putString(key(userId), file.absolutePath).apply()
        revision.update { it + 1 }
        file.absolutePath
    }

    override suspend fun clear(userId: String) = withContext(dispatchers.io) {
        fileFor(userId).delete()
        prefs.edit().remove(key(userId)).apply()
        revision.update { it + 1 }
    }

    private fun Bitmap.scaledForAvatar(): Bitmap {
        val longest = maxOf(width, height)
        if (longest <= MAX_AVATAR_PX) return this
        val ratio = MAX_AVATAR_PX.toFloat() / longest
        return Bitmap.createScaledBitmap(
            this,
            (width * ratio).toInt().coerceAtLeast(1),
            (height * ratio).toInt().coerceAtLeast(1),
            true,
        )
    }

    private fun fileFor(userId: String): File =
        File(directory, userId.replace(Regex("[^A-Za-z0-9._-]"), "_") + ".jpg")

    private fun key(userId: String): String = "avatar_$userId"

    private companion object {
        const val PREFS_NAME = "nudgey_profile_avatars"
        const val DIRECTORY_NAME = "profile_avatars"
        const val MAX_AVATAR_PX = 512
        const val JPEG_QUALITY = 88
    }
}
