package com.example.data

import android.content.Context
import android.util.Log
import com.example.model.Transaction
import com.example.model.UserProfile
import com.example.model.WatchHistory
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class UserRepository(private val context: Context) {
    private val db = FirebaseFirestoreInstance.getDb(context)
    private val TAG = "UserRepository"

    suspend fun getOrCreateUserProfile(uid: String, email: String, displayName: String, photoUrl: String): UserProfile {
        return try {
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                snapshot.toObject(UserProfile::class.java) ?: UserProfile(uid = uid, email = email, displayName = displayName)
            } else {
                val profile = UserProfile(
                    uid = uid,
                    email = email,
                    displayName = if (displayName.isBlank()) "Drama Fan" else displayName,
                    photoUrl = photoUrl,
                    balance = 500.0, // Welcome bonus of ₦500
                    totalEarnings = 500.0,
                    pendingRewards = 0.0,
                    totalWithdrawals = 0.0,
                    isAdmin = email.contains("admin", ignoreCase = true),
                    createdAt = Timestamp.now()
                )
                docRef.set(profile).await()
                // Record welcome bonus transaction
                val txRef = docRef.collection("transactions").document()
                val tx = Transaction(
                    id = txRef.id,
                    userId = uid,
                    type = "REWARD",
                    amount = 500.0,
                    status = "SUCCESS",
                    reference = "WELCOME-BONUS-${System.currentTimeMillis()}",
                    description = "Welcome Bonus for joining Drama Cash NG",
                    createdAt = Timestamp.now()
                )
                txRef.set(tx).await()
                profile
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user profile", e)
            UserProfile(uid = uid, email = email, displayName = displayName)
        }
    }

    suspend fun getUserProfile(uid: String): UserProfile? {
        return try {
            val snapshot = db.collection("users").document(uid).get().await()
            snapshot.toObject(UserProfile::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching user profile", e)
            null
        }
    }

    suspend fun completeEpisodeAndReward(uid: String, dramaId: String, episodeId: String, rewardAmount: Double): Result<Unit> {
        return try {
            val userRef = db.collection("users").document(uid)
            val historyRef = userRef.collection("watch_history").document("${dramaId}_${episodeId}")

            val historySnapshot = historyRef.get().await()
            val alreadyRewarded = if (historySnapshot.exists()) {
                historySnapshot.getBoolean("rewardClaimed") == true
            } else {
                false
            }

            if (alreadyRewarded) {
                return Result.success(Unit) // Already rewarded for this episode
            }

            // Update watch history
            val history = WatchHistory(
                id = "${dramaId}_${episodeId}",
                userId = uid,
                dramaId = dramaId,
                episodeId = episodeId,
                progressSeconds = 300,
                durationSeconds = 300,
                completed = true,
                rewardClaimed = true,
                updatedAt = Timestamp.now()
            )
            historyRef.set(history).await()

            // Credit user wallet
            userRef.update(
                mapOf(
                    "balance" to FieldValue.increment(rewardAmount),
                    "totalEarnings" to FieldValue.increment(rewardAmount)
                )
            ).await()

            // Record transaction
            val txRef = userRef.collection("transactions").document()
            val tx = Transaction(
                id = txRef.id,
                userId = uid,
                type = "REWARD",
                amount = rewardAmount,
                status = "SUCCESS",
                reference = "REW-${System.currentTimeMillis()}",
                description = "Watch Reward for completing episode",
                createdAt = Timestamp.now()
            )
            txRef.set(tx).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error completing episode & reward", e)
            Result.failure(e)
        }
    }

    suspend fun getTransactions(uid: String): List<Transaction> {
        return try {
            val snapshot = db.collection("users").document(uid).collection("transactions")
                .get().await()
            snapshot.documents.mapNotNull { it.toObject(Transaction::class.java) }
                .sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching transactions", e)
            emptyList()
        }
    }

    suspend fun getWithdrawals(uid: String): List<com.example.model.Withdrawal> {
        return try {
            val snapshot = db.collection("users").document(uid).collection("withdrawals")
                .get().await()
            snapshot.documents.mapNotNull { it.toObject(com.example.model.Withdrawal::class.java) }
                .sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching withdrawals", e)
            emptyList()
        }
    }
}
