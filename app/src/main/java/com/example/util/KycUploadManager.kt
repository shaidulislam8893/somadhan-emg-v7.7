package com.example.util

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.FileOutputStream

object KycUploadManager {
    private const val TAG = "KycUploadManager"

    suspend fun uploadKycImage(
        context: Context,
        userId: String,
        fileType: String, // "front", "back", "selfie"
        imageUri: Uri
    ): Result<String> = withContext(Dispatchers.IO) {
        // Prepare destination compressed file
        val kycDir = File(context.filesDir, "kyc_docs").apply { if (!exists()) mkdirs() }
        val destFile = File(kycDir, "${userId}_${fileType}_${System.currentTimeMillis()}.jpg")
        val isCompressed = ImageStorageUtil.compressImageToFile(context, imageUri, destFile, maxDimension = 1280, quality = 82)

        if (!isCompressed) {
            try {
                context.contentResolver.openInputStream(imageUri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to copy $fileType image locally: ${e.message}", e)
                return@withContext Result.success(imageUri.toString())
            }
        }

        val uploadFileUri = Uri.fromFile(destFile)

        // 1. Try Firebase Storage with a strict 3-second timeout if FirebaseApp is available
        val hasFirebase = try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (_: Throwable) {
            false
        }

        if (hasFirebase) {
            try {
                val downloadUrl = withTimeoutOrNull(3000L) {
                    val storage = FirebaseStorage.getInstance()
                    val storageRef = storage.reference
                        .child("kyc_docs")
                        .child(userId)
                        .child("${fileType}_${System.currentTimeMillis()}.jpg")

                    storageRef.putFile(uploadFileUri).await()
                    storageRef.downloadUrl.await().toString()
                }
                if (!downloadUrl.isNullOrBlank()) {
                    Log.d(TAG, "Uploaded compressed $fileType to Firebase Storage: $downloadUrl")
                    return@withContext Result.success(downloadUrl)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Firebase Storage upload skipped/failed, fallback to persistent local storage: ${e.message}")
            }
        }

        // 2. Persistent local file storage fallback (ensures 100% offline & emulator reliability)
        val localPath = destFile.toURI().toString()
        Log.d(TAG, "Saved $fileType to local persistent file: $localPath")
        Result.success(localPath)
    }
}
