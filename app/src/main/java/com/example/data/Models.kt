package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val childName: String = "",
    val avatarId: String = "hero",
    val avatarSkin: Int = 0,
    val avatarHair: Int = 0,
    val avatarShirt: Int = 0,
    val avatarAccessory: String = "",
    val ownedAccessories: List<String> = emptyList(),
    val totalStars: Int = 0,
    val coins: Int = 0,
    val currentStage: Int = 1,
    val streakDays: Int = 1,
    val niveauIndex: Int = 2,
    val activeMode: String = "enfants",
    val soundEnabled: Boolean = true,
    val profileCompleted: Boolean = false,
    val unlockedBadges: List<String> = emptyList(),
    val visitedWorlds: List<String> = emptyList(),
    val acquiredSkills: List<String> = emptyList(),
    val playSeconds: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StageProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mode: String = "enfants",
    val worldId: String = "",
    val completed: Boolean = false,
    val stars: Int = 0,
    val bestScore: Int = 0,
    val runs: Int = 0,
    val perfect: Boolean = false,
    val adaptiveLevel: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
