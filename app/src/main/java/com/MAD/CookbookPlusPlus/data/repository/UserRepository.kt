package com.MAD.CookbookPlusPlus.data.repository

import androidx.core.net.ParseException
import com.MAD.CookbookPlusPlus.data.model.User
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await


interface UserRepository {
    suspend fun createUser(id: String): User
    suspend fun getFavoriteRecipeIds(): List<String>

    suspend fun getFavoriteCookbookIds(): List<String>

    suspend fun toggleRecipeFavorite(recipeId: String): Boolean
    suspend fun toggleCookbookFavorite(cookbookId: String): Boolean

    suspend fun updatePassword(newPassword: String) : Boolean
}


class UserRepositoryImpl: UserRepository {
    private val coll = Firebase.firestore.collection("Users")
    override suspend fun createUser(id: String): User {
        val user = User(id = id)
        coll.document(id).set(user)
        return user
    }


    override suspend fun getFavoriteRecipeIds(): List<String> {
        val firebaseUser = FirebaseAuth.getInstance().currentUser ?:
            throw Exception("no authenticated user")

        val snapshot = coll.document(firebaseUser.uid)
            .get()
            .await()

        if (!snapshot.exists()){
            throw NoSuchElementException("user does not exist")
        }

        val user = snapshot.toObject(User::class.java)
            ?: throw Exception("could not parse user doc")

        return user.favoriteRecipeIds
    }

    override suspend fun getFavoriteCookbookIds(): List<String> {
        val firebaseUser = FirebaseAuth.getInstance().currentUser ?:
        throw Exception("no authenticated user")

        val snapshot = coll.document(firebaseUser.uid)
            .get()
            .await()

        if (!snapshot.exists()){
            throw NoSuchElementException("user does not exist")
        }

        val user = snapshot.toObject(User::class.java)
            ?: throw Exception("could not parse user doc")

        return user.favoriteCookbookIds
    }

    override suspend fun toggleRecipeFavorite(recipeId: String): Boolean {
        val firebaseUser = FirebaseAuth.getInstance().currentUser ?:
        throw Exception("no authenticated user")

        val snapshot = coll.document(firebaseUser.uid)
            .get()
            .await()

        if (!snapshot.exists()){
            throw NoSuchElementException("user does not exist")
        }

        val docRef = snapshot.reference

        val user = snapshot.toObject(User::class.java)
            ?: throw Exception("could not parse user doc")

        var isFavoriteAfterToggle: Boolean
        val cookbookIdElement = user.favoriteRecipeIds.find { it == recipeId }
        if (cookbookIdElement !=null){
            user.favoriteRecipeIds.removeIf { id -> id == recipeId }
            isFavoriteAfterToggle = false
        }
        else {
            user.favoriteRecipeIds.add(recipeId)
            isFavoriteAfterToggle = true
        }

        docRef.update("favoriteRecipeIds",user.favoriteRecipeIds).await()
        return isFavoriteAfterToggle
    }


    override suspend fun toggleCookbookFavorite(cookbookId: String): Boolean {
        val firebaseUser = FirebaseAuth.getInstance().currentUser ?:
        throw Exception("no authenticated user")

        val snapshot = coll.document(firebaseUser.uid)
            .get()
            .await()

        if (!snapshot.exists()){
            throw NoSuchElementException("user does not exist")
        }

        val docRef = snapshot.reference

        val user = snapshot.toObject(User::class.java)
            ?: throw Exception("could not parse user doc")

        var isFavoriteAfterToggle: Boolean
        val cookbookIdElement = user.favoriteCookbookIds.find { it == cookbookId}
        if (cookbookIdElement !=null){
            user.favoriteCookbookIds.removeIf { id -> id == cookbookId }
            isFavoriteAfterToggle = false
        }
        else {
            user.favoriteCookbookIds.add(cookbookId)
            isFavoriteAfterToggle = true
        }

        docRef.update("favoriteCookbookIds",user.favoriteCookbookIds).await()
        return isFavoriteAfterToggle
    }

    override suspend fun updatePassword(newPassword: String): Boolean {
        val firebaseUser = FirebaseAuth.getInstance().currentUser ?:
        throw Exception("no authenticated user")
        return try {
            firebaseUser.updatePassword(newPassword).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}