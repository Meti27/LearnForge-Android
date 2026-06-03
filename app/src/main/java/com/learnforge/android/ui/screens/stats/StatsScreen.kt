package com.learnforge.android.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.learnforge.android.ui.UiState
import com.learnforge.android.ui.components.StatCard
import com.learnforge.android.ui.theme.Background
import com.learnforge.android.ui.theme.Error
import com.learnforge.android.ui.theme.Muted
import com.learnforge.android.ui.theme.OnBackground
import com.learnforge.android.ui.theme.Outline
import com.learnforge.android.ui.theme.Primary
import com.learnforge.android.ui.theme.Secondary
import com.learnforge.android.ui.theme.Success
import com.learnforge.android.ui.theme.Surface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: StatsViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = { Text("Stats", color = OnBackground, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Background,
                    titleContentColor = OnBackground,
                ),
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val s = uiState) {
                is UiState.Loading -> Center { CircularProgressIndicator(color = Primary) }
                is UiState.Error -> Center { Text(s.message, color = Error) }
                is UiState.Success -> StatsContent(s.data)
            }
        }
    }
}

@Composable
private fun StatsContent(data: StatsData) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatCard("Sessions", "${data.totalSessions}", accent = Primary, modifier = Modifier.weight(1f))
            StatCard("Flashcards", "${data.totalFlashcards}", accent = Secondary, modifier = Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatCard("Quiz accuracy", "${data.accuracyPct}%", accent = Success, modifier = Modifier.weight(1f))
            StatCard("Day streak", "${data.streak}", accent = Error, modifier = Modifier.weight(1f))
        }

        SectionCard(title = "Last 30 days") {
            ActivityGrid(activity = data.activity)
        }

        SectionCard(title = "Top domains") {
            if (data.topDomains.isEmpty()) {
                Text("No sessions yet", color = Muted, style = MaterialTheme.typography.bodyMedium)
            } else {
                data.topDomains.forEachIndexed { index, (domain, count) ->
                    DomainRow(rank = index + 1, domain = domain, count = count)
                    if (index < data.topDomains.lastIndex) {
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 8.dp))
                    }
                }
            }
        }

        androidx.compose.foundation.layout.Spacer(Modifier.padding(bottom = 16.dp))
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, Outline),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = OnBackground)
            androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 6.dp))
            content()
        }
    }
}

@Composable
private fun ActivityGrid(activity: List<Boolean>) {
    // Fixed 10-column grid built manually (a LazyVerticalGrid can't live inside a
    // verticalScroll parent). 30 days -> 3 rows of 10.
    val columns = 10
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        activity.chunked(columns).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                week.forEach { active ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .background(
                                color = if (active) Primary else Outline,
                                shape = RoundedCornerShape(4.dp),
                            ),
                    )
                }
                // Pad the final partial row so squares stay aligned to the grid.
                repeat(columns - week.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DomainRow(rank: Int, domain: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("$rank.", color = Muted, style = MaterialTheme.typography.bodyMedium)
            androidx.compose.foundation.layout.Spacer(Modifier.padding(start = 8.dp))
            Text(domain, color = OnBackground, style = MaterialTheme.typography.bodyLarge)
        }
        Text(
            "$count",
            color = Secondary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun Center(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}
