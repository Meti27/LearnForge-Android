package com.learnforge.android.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.learnforge.android.data.models.Session
import com.learnforge.android.ui.UiState
import com.learnforge.android.ui.components.StatCard
import com.learnforge.android.ui.theme.Background
import com.learnforge.android.ui.theme.Error
import com.learnforge.android.ui.theme.Muted
import com.learnforge.android.ui.theme.OnBackground
import com.learnforge.android.ui.theme.Primary
import com.learnforge.android.ui.theme.Secondary
import com.learnforge.android.ui.theme.Success

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDetailScreen(
    viewModel: SessionDetailViewModel,
    onBack: () -> Unit,
    onTakeQuiz: () -> Unit,
    onReviewCards: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = { Text("Session", color = OnBackground) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = OnBackground)
                    }
                },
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
                is UiState.Success -> DetailContent(s.data, onTakeQuiz, onReviewCards)
            }
        }
    }
}

@Composable
private fun DetailContent(
    session: Session,
    onTakeQuiz: () -> Unit,
    onReviewCards: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = session.title.ifBlank { "Untitled session" },
            style = MaterialTheme.typography.headlineMedium,
            color = OnBackground,
            fontWeight = FontWeight.Bold,
        )

        if (session.url.isNotBlank()) {
            Text(
                text = session.url,
                style = MaterialTheme.typography.bodyMedium,
                color = Secondary,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .clickable { runCatching { uriHandler.openUri(session.url) } },
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ActionButton(
                label = "Take Quiz",
                icon = Icons.Filled.Quiz,
                container = Primary,
                enabled = session.quiz.isNotEmpty(),
                onClick = onTakeQuiz,
                modifier = Modifier.weight(1f),
            )
            ActionButton(
                label = "Review Cards",
                icon = Icons.Filled.Style,
                container = Secondary,
                enabled = session.flashcards.isNotEmpty(),
                onClick = onReviewCards,
                modifier = Modifier.weight(1f),
            )
        }

        // Stats grid (2x2)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatCard(label = "Flashcards", value = "${session.flashcards.size}", accent = Primary, modifier = Modifier.weight(1f))
            StatCard(label = "Questions", value = "${session.quiz.size}", accent = Secondary, modifier = Modifier.weight(1f))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatCard(label = "Cards reviewed", value = "${session.cardsReviewed.size}", modifier = Modifier.weight(1f))
            StatCard(label = "Added to Anki", value = "${session.addedToAnki}", modifier = Modifier.weight(1f))
        }

        val results = session.quizResults
        if (results != null && results.completed && results.total > 0) {
            val pct = (results.correct * 100) / results.total
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .background(Success.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
            ) {
                Text(
                    text = "Last quiz score: ${results.correct}/${results.total}  ($pct%)",
                    style = MaterialTheme.typography.titleMedium,
                    color = Success,
                )
            }
        }
    }
}

@Composable
private fun ActionButton(
    label: String,
    icon: ImageVector,
    container: androidx.compose.ui.graphics.Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = OnBackground),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 18.dp),
        modifier = modifier,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = OnBackground, modifier = Modifier.size(24.dp))
            Text(label, modifier = Modifier.padding(top = 6.dp), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun Center(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}
