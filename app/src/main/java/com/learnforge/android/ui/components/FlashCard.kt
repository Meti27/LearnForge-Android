package com.learnforge.android.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.learnforge.android.ui.theme.Muted
import com.learnforge.android.ui.theme.OnBackground
import com.learnforge.android.ui.theme.Outline
import com.learnforge.android.ui.theme.Primary
import com.learnforge.android.ui.theme.Surface

/**
 * A flashcard that flips on tap using a real Y-axis rotation (graphicsLayer
 * rotationY) — not a visibility toggle. The back face is counter-rotated so its
 * text reads correctly after the 180° turn.
 */
@Composable
fun FlashCard(
    front: String,
    back: String,
    isFlipped: Boolean,
    onFlip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 450),
        label = "cardFlip",
    )
    val showingFront = rotation <= 90f

    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable(onClick = onFlip),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = BorderStroke(1.dp, if (showingFront) Outline else Primary),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (showingFront) {
                FaceContent(label = "tap to flip", text = front)
            } else {
                // Counter-rotate the back so its content isn't mirrored.
                Box(modifier = Modifier.graphicsLayer { rotationY = 180f }) {
                    FaceContent(label = "tap to see front", text = back)
                }
            }
        }
    }
}

@Composable
private fun FaceContent(label: String, text: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Muted,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.headlineMedium,
            color = OnBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}
