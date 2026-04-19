package com.ims.app.data.firebase

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class FirebaseStorageService(
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    suspend fun uploadProfilePhoto(uid: String, uri: Uri): String {
        val reference = storage.reference
            .child(FirebaseCollections.STORAGE_PROFILE_PHOTOS)
            .child(uid)
            .child("profile.jpg")

        reference.putFile(uri).await()
        return reference.downloadUrl.await().toString()
    }

    suspend fun uploadAttachment(folder: String, fileName: String, uri: Uri): String {
        val reference = storage.reference
            .child(folder.trim().ifBlank { FirebaseCollections.STORAGE_ATTACHMENTS })
            .child(fileName)

        reference.putFile(uri).await()
        return reference.downloadUrl.await().toString()
    }
}
