package com.learnforge.android.ui.screens.review

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.learnforge.android.data.BeatMode
import com.learnforge.android.data.BinauralBeatsPlayer
import com.learnforge.android.ui.UiState
import com.learnforge.android.ui.components.FlashCard
import com.learnforge.android.ui.theme.Background
import com.learnforge.android.ui.theme.Error
import com.learnforge.android.ui.theme.Muted
import com.learnforge.android.ui.theme.OnBackground
import com.learnforge.android.ui.theme.Outline
import com.learnforge.android.ui.theme.Primary
import com.learnforge.android.ui.theme.Secondary
import com.learnforge.android.ui.theme.Success
import com.learnforge.android.ui.theme.Warning

private val ratings = listOf(
    "again" to Error,
    "hard" to Warning,
    "good" to Success,
    "easy" to Secondary,
)
private const val PREFS_NAME = "lf_prefs"
private const val KEY_BINAURAL = "binaural_enabled"

@Composable
fun FlashcardReviewScreen(
    viewModel: FlashcardReviewViewModel,
    onDone: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var beatsOn by rememberSaveable {
        mutableStateOf(
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_BINAURAL, false)
        )
    }

    // Play/stop beats whenever the toggle or the active-study state changes.
    val isStudying = (uiState as? UiState.Success)?.data?.finished == false
    DisposableEffect(beatsOn, isStudying) {
        if (beatsOn && isStudying) BinauralBeatsPlayer.play(BeatMode.BETA)
        else BinauralBeatsPlayer.stop()
        onDispose { BinauralBeatsPlayer.stop() }
    }

    val onBeatsToggle: () -> Unit = {
        beatsOn = !beatsOn
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_BINAURAL, beatsOn).apply()
    }

    Box(modifier = Modifier.fillMaxSize().background(Background)) {
        when (val s = uiState) {
            is UiState.Loading -> Centered { CircularProgressIndicator(color = Primary) }
            is UiState.Error -> Centered {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(s.message, color = Error)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onDone, colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                        Text("Back", color = OnBackground)
                    }
                }
            }
            is UiState.Success -> {
                val content = s.data
                if (content.finished) {
                    SummaryView(content, onDone)
                } else {
                    ReviewView(
                        content = content,
                        beatsOn = beatsOn,
                        onBeatsToggle = onBeatsToggle,
                        onFlip = viewModel::flip,
                        onRate = viewModel::rate,
                        onExit = onDone,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewView(
    content: ReviewContent,
    beatsOn: Boolean,
    onBeatsToggle: () -> Unit,
    onFlip: () -> Unit,
    onRate: (String) -> Unit,
    onExit: () -> Unit,
) {
    val card = content.cards[content.current]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
    ) {
        LinearProgressIndicator(
            progress = { (content.current + 1f) / content.total },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = Primary,
            trackColor = Outline,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Card ${content.current + 1} of ${content.total}",
                style = MaterialTheme.typography.labelMedium,
                color = Muted,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBeatsToggle) {
                    Icon(
                        imageVector = Icons.Filled.Headphones,
                        contentDescription = if (beatsOn) "Disable 17 Hz binaural beats" else "Enable 17 Hz binaural beats",
                        tint = if (beatsOn) Primary else Muted,
                    )
                }
                IconButton(onClick = onExit) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Exit review",
                        tint = Muted,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            FlashCard(
                front = card.front,
                back = card.back,
                isFlipped = content.isFlipped,
                onFlip = onFlip,
                modifier = Modifier.height(280.dp),
            )
        }

        if (content.isFlipped) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ratings.forEach { (label, color) ->
                    Button(
                        onClick = { onRate(label) },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = OnBackground),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 14.dp, horizontal = 4.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            label.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        } else {
            Text(
                text = "Tap the card to reveal the answer",
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SummaryView(
    content: ReviewContent,
    onDone: () -> Unit,
) {
    val counts = content.reviews.groupingBy { it.rating }.eachCount()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Review complete", style = MaterialTheme.typography.headlineMedium, color = OnBackground)
        Text(
            "${content.total} cards reviewed",
            style = MaterialTheme.typography.bodyLarge,
            color = Muted,
            modifier = Modifier.padding(top = 8.dp, bottom = 28.dp),
        )

        ratings.forEach { (label, color) ->
            RatingRow(label = label.replaceFirstChar { it.uppercase() }, count = counts[label] ?: 0, color = color)
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onDone,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnBackground),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Done", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun RatingRow(label: String, count: Int, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = color)
        Text("$count", style = MaterialTheme.typography.titleMedium, color = OnBackground, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Centered(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}
