package com.learnforge.android.ui.screens.groups

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.learnforge.android.data.models.GroupDetail
import com.learnforge.android.data.models.GroupMember
import com.learnforge.android.data.models.LeaderboardEntry
import com.learnforge.android.data.models.Session
import com.learnforge.android.data.models.SharedSession
import com.learnforge.android.ui.UiState
import com.learnforge.android.ui.theme.Background
import com.learnforge.android.ui.theme.Error
import com.learnforge.android.ui.theme.Muted
import com.learnforge.android.ui.theme.OnBackground
import com.learnforge.android.ui.theme.Outline
import com.learnforge.android.ui.theme.Primary
import com.learnforge.android.ui.theme.Secondary
import com.learnforge.android.ui.theme.Success
import com.learnforge.android.ui.theme.Surface
import com.learnforge.android.ui.theme.Warning

private val Gold   = Color(0xFFFFD700)
private val Silver = Color(0xFFB0B8C1)
private val Bronze = Color(0xFFCD7F32)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailScreen(
    viewModel: GroupDetailViewModel,
    onBack: () -> Unit,
    onSessionClick: (sessionId: String) -> Unit,
) {
    val detailState by viewModel.detailState.collectAsStateWithLifecycle()
    val sharedSessions by viewModel.sharedSessions.collectAsStateWithLifecycle()
    val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()
    val mySessions by viewModel.mySessions.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showSharePicker by remember { mutableStateOf(false) }
    var showLeaveConfirm by remember { mutableStateOf(false) }
    var shareError by remember { mutableStateOf("") }

    val clipboardManager = LocalClipboardManager.current

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = {
                    val name = (detailState as? UiState.Success)?.data?.group?.name ?: ""
                    Text(name, color = OnBackground, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = OnBackground)
                    }
                },
                actions = {
                    IconButton(onClick = { showLeaveConfirm = true }) {
                        Icon(Icons.Filled.ExitToApp, contentDescription = "Leave group", tint = Muted)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background),
            )
        },
    ) { padding ->
        when (val s = detailState) {
            is UiState.Loading -> CenterBox { CircularProgressIndicator(color = Primary) }
            is UiState.Error -> CenterBox {
                Text(s.message, color = Error, textAlign = TextAlign.Center, modifier = Modifier.padding(24.dp))
            }
            is UiState.Success -> {
                val detail = s.data

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                ) {
                    // Invite code card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Surface),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text("Invite code", style = MaterialTheme.typography.labelSmall, color = Muted)
                                Text(
                                    detail.group.inviteCode,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Primary,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 4.sp,
                                )
                            }
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(detail.group.inviteCode))
                                },
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy code", tint = Muted)
                            }
                        }
                    }

                    // Tab row
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Background,
                        contentColor = OnBackground,
                        indicator = { tabPositions ->
                            SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = Primary,
                            )
                        },
                    ) {
                        listOf(
                            "Members" to Icons.Filled.Group,
                            "Sessions" to Icons.Filled.MenuBook,
                            "Leaderboard" to Icons.Filled.BarChart,
                        ).forEachIndexed { i, (label, icon) ->
                            Tab(
                                selected = selectedTab == i,
                                onClick = { selectedTab = i },
                                icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                text = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                selectedContentColor = Primary,
                                unselectedContentColor = Muted,
                            )
                        }
                    }

                    when (selectedTab) {
                        0 -> MembersTab(members = detail.members)
                        1 -> SessionsTab(
                            state = sharedSessions,
                            currentUserId = detail.currentUserId,
                            onSessionClick = onSessionClick,
                            onUnshare = viewModel::unshareSession,
                            onShareNew = {
                                viewModel.loadMySessions()
                                shareError = ""
                                showSharePicker = true
                            },
                        )
                        2 -> LeaderboardTab(
                            state = leaderboard,
                            currentUserId = detail.currentUserId,
                            onRefresh = viewModel::refreshLeaderboard,
                        )
                    }
                }
            }
        }
    }

    // Share session picker bottom sheet
    if (showSharePicker) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSharePicker = false },
            sheetState = sheetState,
            containerColor = Surface,
        ) {
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                Text(
                    "Share a Session",
                    style = MaterialTheme.typography.titleMedium,
                    color = OnBackground,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
                if (shareError.isNotBlank()) {
                    Text(shareError, color = Error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 20.dp))
                }
                if (mySessions.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Primary, modifier = Modifier.size(28.dp))
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                        items(mySessions, key = { it.id }) { session ->
                            SessionPickerRow(
                                session = session,
                                onClick = {
                                    viewModel.shareSession(session.id) { shareError = it }
                                    showSharePicker = false
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    // Leave group confirmation
    if (showLeaveConfirm) {
        AlertDialog(
            onDismissRequest = { showLeaveConfirm = false },
            containerColor = Surface,
            title = { Text("Leave group?", color = OnBackground) },
            text = { Text("You will lose access to this group's shared sessions and leaderboard.", color = Muted) },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaveConfirm = false
                        viewModel.leaveGroup(onSuccess = onBack, onError = {})
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Error, contentColor = OnBackground),
                ) { Text("Leave") }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveConfirm = false }) { Text("Cancel", color = Muted) }
            },
        )
    }
}

// ---- Tab content composables -----------------------------------------------

@Composable
private fun MembersTab(members: List<GroupMember>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(members, key = { it.userId }) { member ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Surface),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Outline, RoundedCornerShape(100.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = Muted, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        member.profiles?.displayName?.ifBlank { "User" } ?: "User",
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnBackground,
                        modifier = Modifier.weight(1f),
                    )
                    RoleBadge(role = member.role)
                }
            }
        }
    }
}

@Composable
private fun SessionsTab(
    state: UiState<List<SharedSession>>,
    currentUserId: String,
    onSessionClick: (String) -> Unit,
    onUnshare: (String) -> Unit,
    onShareNew: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Button(
            onClick = onShareNew,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnBackground),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Text("Share a Session", modifier = Modifier.padding(start = 8.dp))
        }

        when (val s = state) {
            is UiState.Loading -> CenterBox { CircularProgressIndicator(color = Primary) }
            is UiState.Error -> CenterBox { Text(s.message, color = Error, textAlign = TextAlign.Center) }
            is UiState.Success -> {
                if (s.data.isEmpty()) {
                    CenterBox {
                        Text("No sessions shared yet.\nTap \"Share a Session\" to add one.", color = Muted, textAlign = TextAlign.Center)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(s.data, key = { it.id }) { shared ->
                            SharedSessionCard(
                                shared = shared,
                                isOwner = shared.sharedBy == currentUserId,
                                onClick = { onSessionClick(shared.sessionId) },
                                onUnshare = { onUnshare(shared.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SharedSessionCard(
    shared: SharedSession,
    isOwner: Boolean,
    onClick: () -> Unit,
    onUnshare: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    shared.sessions?.title?.ifBlank { "Untitled" } ?: "Untitled",
                    style = MaterialTheme.typography.bodyLarge,
                    color = OnBackground,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    shared.sessions?.domain ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    modifier = Modifier.padding(top = 2.dp),
                )
                Text(
                    "Shared by ${shared.profiles?.displayName?.ifBlank { "a member" } ?: "a member"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Secondary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            if (isOwner) {
                IconButton(onClick = onUnshare, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.ExitToApp, contentDescription = "Remove from group", tint = Error, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun LeaderboardTab(
    state: UiState<List<LeaderboardEntry>>,
    currentUserId: String,
    onRefresh: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        when (val s = state) {
            is UiState.Loading -> CenterBox { CircularProgressIndicator(color = Primary) }
            is UiState.Error -> CenterBox {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(s.message, color = Error, textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp))
                    Button(onClick = onRefresh, colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                        Text("Retry", color = OnBackground)
                    }
                }
            }
            is UiState.Success -> {
                if (s.data.isEmpty()) {
                    CenterBox { Text("No study activity yet. Start studying to appear here!", color = Muted, textAlign = TextAlign.Center, modifier = Modifier.padding(24.dp)) }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        itemsIndexed(s.data, key = { _, e -> e.userId }) { index, entry ->
                            LeaderboardRow(
                                rank = index + 1,
                                entry = entry,
                                isCurrentUser = entry.userId == currentUserId,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRow(rank: Int, entry: LeaderboardEntry, isCurrentUser: Boolean) {
    val rankColor = when (rank) {
        1 -> Gold
        2 -> Silver
        3 -> Bronze
        else -> Muted
    }
    val cardColor = if (isCurrentUser) Primary.copy(alpha = 0.12f) else Surface
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "#$rank",
                style = MaterialTheme.typography.titleMedium,
                color = rankColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.size(32.dp).padding(top = 4.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        entry.displayName.ifBlank { "User" },
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnBackground,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (isCurrentUser) {
                        Text(" (you)", style = MaterialTheme.typography.bodySmall, color = Primary)
                    }
                }
                Text(
                    "Quiz: ${entry.quizCorrect}/${entry.quizTotal} · Cards: ${entry.cardsDone}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${entry.score}",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (rank <= 3) rankColor else OnBackground,
                    fontWeight = FontWeight.Bold,
                )
                Text("pts", style = MaterialTheme.typography.labelSmall, color = Muted)
            }
        }
    }
}

@Composable
private fun SessionPickerRow(session: Session, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Background),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                session.title.ifBlank { "Untitled" },
                style = MaterialTheme.typography.bodyLarge,
                color = OnBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(session.domain, style = MaterialTheme.typography.bodySmall, color = Muted, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
private fun RoleBadge(role: String) {
    val (label, color) = if (role == "admin") "Admin" to Primary else "Member" to Muted
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(100.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CenterBox(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}

private val Int.sp get() = androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp)
