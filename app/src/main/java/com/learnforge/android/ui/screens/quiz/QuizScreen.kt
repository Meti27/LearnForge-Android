package com.learnforge.android.ui.screens.quiz

import android.content.Context
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.learnforge.android.data.BeatMode
import com.learnforge.android.data.BinauralBeatsPlayer
import com.learnforge.android.ui.UiState
import com.learnforge.android.ui.components.QuizOption
import com.learnforge.android.ui.components.QuizOptionState
import com.learnforge.android.ui.theme.Background
import com.learnforge.android.ui.theme.Error
import com.learnforge.android.ui.theme.Muted
import com.learnforge.android.ui.theme.OnBackground
import com.learnforge.android.ui.theme.Outline
import com.learnforge.android.ui.theme.Primary
import com.learnforge.android.ui.theme.Success

private val optionLetters = listOf("A", "B", "C", "D")
private const val PREFS_NAME = "lf_prefs"
private const val KEY_BINAURAL = "binaural_enabled"

@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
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
        if (beatsOn && isStudying) BinauralBeatsPlayer.play(BeatMode.GAMMA)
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
                    ScoreScreen(
                        correct = content.correctCount,
                        total = content.total,
                        onDone = onDone,
                    )
                } else {
                    QuizQuestionView(
                        content = content,
                        beatsOn = beatsOn,
                        onBeatsToggle = onBeatsToggle,
                        onSelect = viewModel::selectOption,
                        onPrevious = viewModel::previous,
                        onNext = viewModel::next,
                        onFinish = viewModel::finish,
                        onExit = onDone,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizQuestionView(
    content: QuizContent,
    beatsOn: Boolean,
    onBeatsToggle: () -> Unit,
    onSelect: (Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    onExit: () -> Unit,
) {
    val question = content.questions[content.current]
    val answered = content.isCurrentAnswered
    val selected = content.selectedForCurrent
    val isLast = content.current == content.total - 1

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
                text = "Question ${content.current + 1} of ${content.total}",
                style = MaterialTheme.typography.labelMedium,
                color = Muted,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBeatsToggle) {
                    Icon(
                        imageVector = Icons.Filled.Headphones,
                        contentDescription = if (beatsOn) "Disable 40 Hz binaural beats" else "Enable 40 Hz binaural beats",
                        tint = if (beatsOn) Primary else Muted,
                    )
                }
                IconButton(onClick = onExit) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Exit quiz",
                        tint = Muted,
                    )
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFF11111C)),
        ) {
            Text(
                text = question.question,
                style = MaterialTheme.typography.titleLarge,
                color = OnBackground,
                modifier = Modifier.padding(20.dp),
            )
        }

        Spacer(Modifier.height(20.dp))

        question.options.forEachIndexed { index, optionText ->
            val state = when {
                !answered -> QuizOptionState.DEFAULT
                index == question.correct -> QuizOptionState.CORRECT
                index == selected -> QuizOptionState.WRONG
                else -> QuizOptionState.DEFAULT
            }
            QuizOption(
                letter = optionLetters.getOrElse(index) { "?" },
                text = optionText,
                state = state,
                enabled = !answered,
                onClick = { onSelect(index) },
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }

        Spacer(Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onPrevious,
                enabled = content.current > 0,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text("Previous", color = OnBackground)
            }
            if (isLast) {
                Button(
                    onClick = onFinish,
                    enabled = answered,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Success, contentColor = OnBackground),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Finish", fontWeight = FontWeight.SemiBold)
                }
            } else {
                Button(
                    onClick = onNext,
                    enabled = answered,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = OnBackground),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Next", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ScoreScreen(
    correct: Int,
    total: Int,
    onDone: () -> Unit,
) {
    val pct = if (total > 0) (correct * 100) / total else 0
    val message = when {
        pct >= 90 -> "Outstanding!"
        pct >= 70 -> "Great work!"
        pct >= 50 -> "Good effort — keep going."
        else -> "Keep practicing."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Quiz complete", style = MaterialTheme.typography.headlineMedium, color = OnBackground)
        Spacer(Modifier.height(32.dp))

        PercentRing(percent = pct)

        Spacer(Modifier.height(24.dp))
        Text("$correct / $total correct", style = MaterialTheme.typography.titleLarge, color = OnBackground)
        Text(message, style = MaterialTheme.typography.bodyLarge, color = Muted, modifier = Modifier.padding(top = 8.dp))

        Spacer(Modifier.height(40.dp))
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
private fun PercentRing(percent: Int) {
    val ringColor = when {
        percent >= 70 -> Success
        percent >= 50 -> Primary
        else -> Error
    }
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
        Canvas(modifier = Modifier.size(180.dp)) {
            val stroke = 18f
            val diameter = size.minDimension - stroke
            val topLeft = androidx.compose.ui.geometry.Offset(
                (size.width - diameter) / 2f,
                (size.height - diameter) / 2f,
            )
            val arcSize = Size(diameter, diameter)
            drawArc(
                color = Outline,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * (percent / 100f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Text("$percent%", style = MaterialTheme.typography.headlineLarge, color = OnBackground, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Centered(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
}
