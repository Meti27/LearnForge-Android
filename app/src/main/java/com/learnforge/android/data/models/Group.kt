package com.learnforge.android.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StudyGroup(
    val id: String,
    val name: String,
    val description: String? = null,
    @SerialName("created_by") val createdBy: String,
    @SerialName("invite_code") val inviteCode: String,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class Profile(
    val id: String,
    @SerialName("display_name") val displayName: String = "",
    @SerialName("avatar_url") val avatarUrl: String? = null,
)

@Serializable
data class GroupMember(
    @SerialName("group_id") val groupId: String,
    @SerialName("user_id") val userId: String,
    val role: String = "member",
    @SerialName("joined_at") val joinedAt: String? = null,
    // PostgREST embeds the joined profiles row under the table name "profiles"
    val profiles: Profile? = null,
)

@Serializable
data class SessionPreview(
    val id: String,
    val title: String = "",
    val domain: String = "",
    val timestamp: Long = 0L,
)

@Serializable
data class SharedSession(
    val id: String,
    @SerialName("group_id") val groupId: String,
    @SerialName("session_id") val sessionId: String,
    @SerialName("shared_by") val sharedBy: String,
    @SerialName("shared_at") val sharedAt: String? = null,
    // Joined via session_id FK
    val sessions: SessionPreview? = null,
    // Joined via shared_by FK
    val profiles: Profile? = null,
)

@Serializable
data class LeaderboardEntry(
    @SerialName("user_id") val userId: String,
    @SerialName("display_name") val displayName: String = "",
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("quiz_correct") val quizCorrect: Long = 0,
    @SerialName("quiz_total") val quizTotal: Long = 0,
    @SerialName("cards_done") val cardsDone: Long = 0,
    val score: Long = 0,
)

data class GroupDetail(
    val group: StudyGroup,
    val members: List<GroupMember>,
    val currentUserId: String,
) {
    val isAdmin: Boolean
        get() = members.any { it.userId == currentUserId && it.role == "admin" }
}
