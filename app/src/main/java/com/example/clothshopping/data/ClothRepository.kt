package com.example.clothshopping.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ClothRepository {
    // Get an instance of Firestore
    private val db = FirebaseFirestore.getInstance()
    // Reference to the 'clothes' collection in Firestore
    private val clothesRef = db.collection("clothes")

    /**
     * Fetches all clothes from the Firestore 'clothes' collection in real time.
     * Uses a snapshot listener to listen for any changes in the collection.
     * Whenever the data changes, the listener is triggered and the latest list is sent to the UI.
     *
     * @return A Flow that emits the latest list of ClothItem objects from Firestore.
     */
    fun getAllClothes(): Flow<List<ClothItem>> = callbackFlow {
        // Listen for real-time updates from Firestore
        val listener = clothesRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            // Map each Firestore document to a ClothItem data class
            val clothes = snapshot?.documents?.mapNotNull { it.toObject<ClothItem>()?.copy(id = it.id) } ?: emptyList()
            trySend(clothes)
        }
        // Remove the listener when no longer needed
        awaitClose { listener.remove() }
    }

    /**
     * Adds a new clothing item to the Firestore 'clothes' collection.
     * Generates a new document with a unique ID and saves the item.
     *
     * @param clothItem The item to add (the ID will be set automatically).
     */
    suspend fun addClothItem(clothItem: ClothItem) {
        val docRef = clothesRef.document() // generates a new document with a unique ID
        docRef.set(clothItem.copy(id = docRef.id)).await()
    }

    /**
     * Updates an existing clothing item in Firestore by its ID.
     *
     * @param clothItem The item to update (must have a valid ID).
     */
    suspend fun updateClothItem(clothItem: ClothItem) {
        clothesRef.document(clothItem.id).set(clothItem).await()
    }

    /**
     * Deletes a clothing item from Firestore by its ID.
     *
     * @param clothId The ID of the item to delete.
     */
    suspend fun deleteClothItem(clothId: String) {
        clothesRef.document(clothId).delete().await()
    }
} 