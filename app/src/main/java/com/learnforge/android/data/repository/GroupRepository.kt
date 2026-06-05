package com.learnforge.android.data.repository

import com.learnforge.android.data.SupabaseProvider
import com.learnforge.android.data.models.GroupMember
import com.learnforge.android.data.models.LeaderboardEntry
import com.learnforge.android.data.models.SharedSession
import com.learnforge.android.data.models.StudyGroup
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class GroupRepository(
    private val client: SupabaseClient = SupabaseProvider.client,
) {

    fun currentUserId(): String? = client.auth.currentUserOrNull()?.id

    // ---- Groups ---------------------------------------------------------------

    suspend fun getMyGroups(): List<StudyGroup> =
        client.from("study_groups")
            .select { order("created_at", Order.DESCENDING) }
            .decodeList()

    suspend fun getGroup(groupId: String): StudyGroup =
        client.from("study_groups")
            .select { filter { eq("id", groupId) } }
            .decodeSingle()

    /** Creates the group and adds the caller as admin — one atomic transaction via RPC. */
    suspend fun createGroup(name: String, description: String?): StudyGroup =
        client.postgrest.rpc(
            "create_group",
            buildJsonObject {
                put("p_name", name)
                description?.let { put("p_description", it) }
            },
        ).decodeSingle()

    /** Finds a group by invite code and inserts a membership row for the caller. */
    suspend fun joinGroupByCode(code: String): StudyGroup =
        client.postgrest.rpc(
            "join_group_by_code",
            buildJsonObject { put("p_code", code.trim().uppercase()) },
        ).decodeSingle()

    suspend fun leaveGroup(groupId: String) {
        val userId = currentUserId() ?: error("Not signed in")
        client.from("group_members").delete {
            filter {
                eq("group_id", groupId)
                eq("user_id", userId)
            }
        }
    }

    // ---- Members ---------------------------------------------------------------

    /** Returns all members of a group with their profiles joined. */
    suspend fun getGroupMembers(groupId: String): List<GroupMember> =
        client.from("group_members")
            .select(Columns.raw("*, profiles(id, display_name, avatar_url)")) {
                filter { eq("group_id", groupId) }
            }
            .decodeList()

    // ---- Shared sessions -------------------------------------------------------

    /**
     * Returns sessions shared to a group, with the session preview and the
     * sharer's profile joined. Uses explicit FK hints (!column) to avoid
     * ambiguity between the two FK columns on group_shared_sessions.
     */
    suspend fun getSharedSessions(groupId: String): List<SharedSession> =
        client.from("group_shared_sessions")
            .select(
                Columns.raw(
                    "*, sessions!session_id(id, title, domain, timestamp), profiles!shared_by(id, display_name)",
                ),
            ) {
                filter { eq("group_id", groupId) }
                order("shared_at", Order.DESCENDING)
            }
            .decodeList()

    suspend fun shareSession(groupId: String, sessionId: String) {
        val userId = currentUserId() ?: error("Not signed in")
        client.from("group_shared_sessions").insert(
            buildJsonObject {
                put("group_id", groupId)
                put("session_id", sessionId)
                put("shared_by", userId)
            },
        )
    }

    suspend fun unshareSession(sharedId: String) {
        client.from("group_shared_sessions").delete {
            filter { eq("id", sharedId) }
        }
    }

    // ---- Leaderboard -----------------------------------------------------------

    suspend fun getLeaderboard(groupId: String): List<LeaderboardEntry> =
        client.postgrest.rpc(
            "get_group_leaderboard",
            buildJsonObject { put("p_group_id", groupId) },
        ).decodeList()
}
