// kotlin
package com.MAD.CookbookPlusPlus.data.repository

import android.media.Image
import com.MAD.CookbookPlusPlus.data.model.Cookbook
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage
import kotlinx.coroutines.tasks.await
import android.graphics.Bitmap
import android.graphics.BitmapFactory

import java.io.File

interface CookbookRepository {
    suspend fun getCookbooks(): List<Cookbook>
    suspend fun getCookbook(id: String): Cookbook?
    suspend fun getCookbooksByIds(ids: List<String>): List<Cookbook>

    // New function for SRP
    suspend fun incrementLikes(cookbookId: String)
    suspend fun decrementLikes(cookbookId: String)
}

class CookbookRepositoryImpl: CookbookRepository {
    private val coll = Firebase.firestore.collection("Cookbooks")
    private val imageStorage = Firebase.storage.reference

    private suspend fun resolveImage(fileNameOrUrl: String, id: String): Bitmap? {
        try {
            val url = if (fileNameOrUrl.isBlank()) {
                null
            } else if (fileNameOrUrl.startsWith("http")) {
                fileNameOrUrl
            } else {
                try {
                    imageStorage.child("cookbook_images/$fileNameOrUrl").downloadUrl.await().toString()
                } catch (e: Exception) {
                    // fallback
                    try {
                        imageStorage.child("cookbook_images/$id.jpg").downloadUrl.await().toString()
                    } catch (e2: Exception) {
                        null
                    }
                }
            }

            url ?: return null

            // Download the image bytes and convert to Bitmap
            val bytes = imageStorage.storage.getReferenceFromUrl(url).getBytes(5 * 1024 * 1024).await()
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }


    override suspend fun getCookbooks(): List<Cookbook> {
        val snapshot = coll.get().await()
        val cookbooks: List<Cookbook> = snapshot.documents.mapNotNull { doc ->
            doc.toObject(Cookbook::class.java)?.copy(id = doc.id)
        }
        return cookbooks.map { cookbook ->
            val resolved = resolveImage(cookbook.imageUrl, cookbook.id)
            cookbook.copy(imageBit = resolved)
        }
    }

    override suspend fun getCookbook(id: String): Cookbook? {
        val snapshot = coll.document(id).get().await()
        val cookbook = snapshot.toObject(Cookbook::class.java)?.copy(id = snapshot.id) ?: return null
        val resolved = resolveImage(cookbook.imageUrl, cookbook.id)
        return cookbook.copy(imageBit = resolved)
    }

    override suspend fun getCookbooksByIds(ids: List<String>): List<Cookbook> {
        if (ids.isEmpty()) return emptyList()
        val snapshot = coll.whereIn(FieldPath.documentId(), ids).get().await()
        val cookbooks: List<Cookbook> = snapshot.documents.mapNotNull { doc ->
            doc.toObject(Cookbook::class.java)?.copy(id = doc.id)
        }
        return cookbooks.map { cookbook ->
            val resolved = resolveImage(cookbook.imageUrl, cookbook.id)
            cookbook.copy(imageBit = resolved)
        }
    }

    override suspend fun incrementLikes(cookbookId: String) {
        coll.document(cookbookId).update("favoritesNo", FieldValue.increment(1)).await()
    }

    override suspend fun decrementLikes(cookbookId: String) {
        coll.document(cookbookId).update("favoritesNo", FieldValue.increment(-1)).await()
    }
}
