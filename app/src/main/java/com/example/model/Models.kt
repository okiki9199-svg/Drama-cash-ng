package com.example.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val balance: Double = 0.0,
    val totalEarnings: Double = 0.0,
    val pendingRewards: Double = 0.0,
    val totalWithdrawals: Double = 0.0,
    val isAdmin: Boolean = false,
    val createdAt: Timestamp? = null
)

@IgnoreExtraProperties
data class Drama(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Romance",
    val thumbnailUrl: String = "",
    val seasonCount: Int = 1,
    val createdAt: Timestamp? = null
)

@IgnoreExtraProperties
data class Episode(
    @DocumentId val id: String = "",
    val dramaId: String = "",
    val seasonNumber: Int = 1,
    val episodeNumber: Int = 1,
    val title: String = "",
    val durationSeconds: Int = 300,
    val videoUrl: String = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
    val rewardAmount: Double = 150.0
)

@IgnoreExtraProperties
data class WatchHistory(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dramaId: String = "",
    val episodeId: String = "",
    val progressSeconds: Int = 0,
    val durationSeconds: Int = 300,
    val completed: Boolean = false,
    val rewardClaimed: Boolean = false,
    val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class Transaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "REWARD", // "REWARD", "WITHDRAWAL"
    val amount: Double = 0.0,
    val status: String = "SUCCESS",
    val reference: String = "",
    val description: String = "",
    val createdAt: Timestamp? = null
)

@IgnoreExtraProperties
data class Withdrawal(
    @DocumentId val id: String = "",
    val userId: String = "",
    val amount: Double = 0.0,
    val bankName: String = "",
    val accountNumber: String = "",
    val accountName: String = "",
    val status: String = "SUCCESS", // "PENDING", "SUCCESS", "FAILED"
    val reference: String = "",
    val createdAt: Timestamp? = null
)
