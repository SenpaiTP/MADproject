package com.MAD.CookbookPlusPlus.data.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.MAD.CookbookPlusPlus.data.model.Recipe
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage
import kotlinx.coroutines.tasks.await

interface RecipeRepository {
    suspend fun getRecipesForCookbook(cookbookId: String): List<Recipe>
    suspend fun getRecipe(id: String): Recipe?

    suspend fun getRecipesByIds(ids: List<String>): List<Recipe>
    suspend fun incrementLikes(cookbookId: String)
    suspend fun decrementLikes(cookbookId: String)
}

class RecipeRepositoryImpl : RecipeRepository {
    private val coll = Firebase.firestore.collection("Recipes")
    private val imageStorage = Firebase.storage.reference

    private suspend fun resolveImage(fileNameOrUrl: String, id: String): Bitmap? {
        try {
            val url = if (fileNameOrUrl.isBlank()) {
                null
            } else if (fileNameOrUrl.startsWith("http")) {
                fileNameOrUrl
            } else {
                try {
                    imageStorage.child("recipe_images/$fileNameOrUrl").downloadUrl.await().toString()
                } catch (e: Exception) {
                    // fallback
                    try {
                        imageStorage.child("recipe_images/$id.jpg").downloadUrl.await().toString()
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

    override suspend fun getRecipesForCookbook(cookbookId: String): List<Recipe> {
        val snapshot = coll.whereEqualTo("cookbookId", cookbookId)
            .get()
            .await()
        val recipes: List<Recipe> = snapshot.documents.mapNotNull { doc ->
            doc.toObject(Recipe::class.java)?.copy(id = doc.id)
        }
        return recipes.map { recipe ->
            val resolved = resolveImage(recipe.imageUrl, recipe.id)
            recipe.copy(imageBit = resolved)
        }
    }

    override suspend fun getRecipe(id: String): Recipe? {
        val snapshot = coll.document(id)
            .get()
            .await()
        val recipe = snapshot.toObject(Recipe::class.java)?.copy(id = snapshot.id) ?: return null
        val resolved = resolveImage(recipe.imageUrl, recipe.id)
        return recipe.copy(imageBit = resolved)
    }

    override suspend fun getRecipesByIds(ids: List<String>): List<Recipe> {
        if (ids.isEmpty()) return emptyList()

        val snapshot = coll.whereIn(FieldPath.documentId(), ids)
            .get()
            .await()
        val recipes: List<Recipe> = snapshot.documents.mapNotNull { doc ->
            doc.toObject(Recipe::class.java)?.copy(id = doc.id)
        }
        return recipes.map { recipe ->
            val resolved = resolveImage(recipe.imageUrl, recipe.id)
            recipe.copy(imageBit = resolved)
        }
    }

    override suspend fun incrementLikes(recipeId: String) {
        coll.document(recipeId).update("favoritesNo", FieldValue.increment(1)).await()
    }

    override suspend fun decrementLikes(recipeId: String) {
        coll.document(recipeId).update("favoritesNo", FieldValue.increment(-1)).await()
    }
}
