package com.learnforge.android.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.learnforge.android.ui.theme.Error
import com.learnforge.android.ui.theme.OnBackground
import com.learnforge.android.ui.theme.Outline
import com.learnforge.android.ui.theme.Success
import com.learnforge.android.ui.theme.Surface

/** Visual state of a single quiz answer row. */
enum class QuizOptionState { DEFAULT, CORRECT, WRONG }

@Composable
fun QuizOption(
    letter: String,
    text: String,
    state: QuizOptionState,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = when (state) {
        QuizOptionState.CORRECT -> Success
        QuizOptionState.WRONG -> Error
        QuizOptionState.DEFAULT -> Outline
    }
    val containerColor by animateColorAsState(
        targetValue = when (state) {
            QuizOptionState.CORRECT -> Success.copy(alpha = 0.15f)
            QuizOptionState.WRONG -> Error.copy(alpha = 0.15f)
            QuizOptionState.DEFAULT -> Surface
        },
        label = "optionBg",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor, RoundedCornerShape(12.dp))
            .border(1.dp, accent, RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(
                    if (state == QuizOptionState.DEFAULT) Outline else accent,
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = letter,
                style = MaterialTheme.typography.labelLarge,
                color = OnBackground,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (state == QuizOptionState.DEFAULT) OnBackground else accent,
        )
    }
}
