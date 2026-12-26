package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.example.model.Drama
import com.example.model.Episode
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class DramaRepository(context: Context) {
    private val db = FirebaseFirestoreInstance.getDb(context)
    private val TAG = "DramaRepository"

    suspend fun getDramas(): List<Drama> {
        return try {
            val snapshot = db.collection("dramas").get().await()
            val list = snapshot.documents.mapNotNull { it.toObject(Drama::class.java) }
            if (list.isEmpty()) {
                seedInitialDramas()
                getDramas()
            } else {
                list
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching dramas", e)
            emptyList()
        }
    }

    suspend fun getEpisodes(dramaId: String): List<Episode> {
        return try {
            val snapshot = db.collection("dramas").document(dramaId).collection("episodes").get().await()
            val list = snapshot.documents.mapNotNull { it.toObject(Episode::class.java) }
            if (list.isEmpty()) {
                seedEpisodesForDrama(dramaId)
                getEpisodes(dramaId)
            } else {
                list.sortedBy { it.episodeNumber }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching episodes", e)
            emptyList()
        }
    }

    suspend fun addDrama(title: String, description: String, category: String, thumbnailUrl: String, seasonCount: Int): Result<String> {
        return try {
            val docRef = db.collection("dramas").document()
            val drama = Drama(
                id = docRef.id,
                title = title,
                description = description,
                category = category,
                thumbnailUrl = thumbnailUrl,
                seasonCount = seasonCount,
                createdAt = Timestamp.now()
            )
            docRef.set(drama).await()
            // Add default episodes 1 to 5
            for (i in 1..5) {
                val epRef = docRef.collection("episodes").document()
                val episode = Episode(
                    id = epRef.id,
                    dramaId = docRef.id,
                    seasonNumber = 1,
                    episodeNumber = i,
                    title = "Episode $i: The Journey Continues",
                    durationSeconds = 300,
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                    rewardAmount = 150.0
                )
                epRef.set(episode).await()
            }
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun generateAiDramaDescription(prompt: String): String {
        return try {
            val model = Firebase.ai.generativeModel("gemini-3.5-flash-lite")
            val response = model.generateContent("Write a captivating 2-sentence movie synopsis and catchy title for a drama about: $prompt")
            response.text ?: "A thrilling cinematic journey full of twists, romance, and emotion."
        } catch (e: Exception) {
            Log.e(TAG, "AI generation failed", e)
            "An enthralling drama series capturing the hearts of millions across Nigeria and beyond."
        }
    }

    private suspend fun seedInitialDramas() {
        val initialDramas = listOf(
            Drama("drama_1", "Lagos Governor's Bride", "A high-stakes romance set in the heart of Lagos elite society where love clashes with political ambition.", "Nigerian Movies", "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=800", 2, Timestamp.now()),
            Drama("drama_2", "Seoul Heartbeat", "Two rival K-Pop trainees find themselves bound by an unexpected melody and forbidden romance.", "Korean Dramas", "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=800", 1, Timestamp.now()),
            Drama("drama_3", "Dynasty of the Jade Empire", "An epic martial arts thriller of revenge, honor, and imperial intrigue in ancient China.", "Chinese Dramas", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=800", 3, Timestamp.now()),
            Drama("drama_4", "Accra Nights & Romance", "Laughter, heartbreak, and vibrant nightlife in the bustling capital of Ghana.", "African Dramas", "https://images.unsplash.com/photo-1516450360452-9312f5e86fc7?w=800", 1, Timestamp.now()),
            Drama("drama_5", "Shadows of Deception", "An elite FBI investigator uncovers a massive conspiracy that hits too close to home.", "Thriller", "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=800", 2, Timestamp.now()),
            Drama("drama_6", "Comedy Central: Lekki Wives", "Hilarious misadventures of four friends navigating marriage, money, and Lagos traffic.", "Comedy", "https://images.unsplash.com/photo-1522869635100-9f4c5e86aa37?w=800", 1, Timestamp.now())
        )

        for (drama in initialDramas) {
            db.collection("dramas").document(drama.id).set(drama).await()
            seedEpisodesForDrama(drama.id)
        }
    }

    private suspend fun seedEpisodesForDrama(dramaId: String) {
        val sampleUrls = listOf(
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
        )
        for (i in 1..4) {
            val epRef = db.collection("dramas").document(dramaId).collection("episodes").document("${dramaId}_ep_$i")
            val episode = Episode(
                id = "${dramaId}_ep_$i",
                dramaId = dramaId,
                seasonNumber = 1,
                episodeNumber = i,
                title = "Episode $i: Unfolding Drama",
                durationSeconds = 300,
                videoUrl = sampleUrls[(i - 1) % sampleUrls.size],
                rewardAmount = 150.0
            )
            epRef.set(episode).await()
        }
    }
}
