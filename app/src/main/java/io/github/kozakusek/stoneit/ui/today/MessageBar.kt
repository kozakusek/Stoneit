package io.github.kozakusek.stoneit.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.kozakusek.stoneit.R
import io.github.kozakusek.stoneit.ui.TextAction
import io.github.kozakusek.stoneit.ui.rise
import io.github.kozakusek.stoneit.ui.theme.StoneitShapes
import io.github.kozakusek.stoneit.ui.theme.StoneitTheme
import io.github.kozakusek.stoneit.ui.timeFormat
import kotlinx.coroutines.delay

private const val MESSAGE_MILLIS = 10_000L

/** Says what was just recorded or removed, and offers to take it back. */
@Composable
fun MessageBar(
    message: Message,
    onAddNote: () -> Unit,
    onUndo: () -> Unit,
    onPutBack: () -> Unit,
    onTimeout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = StoneitTheme.colors
    val accessibility = LocalAccessibilityManager.current
    LaunchedEffect(message) {
        // Longer if the phone is set to give more time.
        delay(
            accessibility?.calculateRecommendedTimeoutMillis(
                MESSAGE_MILLIS,
                containsIcons = false,
                containsText = true,
                containsControls = true,
            ) ?: MESSAGE_MILLIS,
        )
        onTimeout()
    }
    FlowRow(
        modifier
            .padding(14.dp)
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .rise("${message.entryId} ${message.isNew}")
            .clip(StoneitShapes.button)
            .background(colors.text)
            // A tap beside the buttons must not reach the row behind.
            .pointerInput(Unit) {}
            .heightIn(min = 58.dp)
            .padding(start = 18.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.Center,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (message.isNew) {
                val time = timeFormat(LocalContext.current).format(message.at)
                stringResource(R.string.habit_and_time, message.name, time)
            } else {
                stringResource(R.string.habit_removed, message.name)
            },
            modifier = Modifier
                .padding(vertical = 8.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            color = colors.background,
            style = StoneitTheme.text.body,
        )
        Row {
            if (message.isNew) {
                MessageAction(stringResource(R.string.add_note), onAddNote)
                MessageAction(stringResource(R.string.undo), onUndo)
            } else {
                MessageAction(stringResource(R.string.put_back), onPutBack)
            }
        }
    }
}

@Composable
private fun MessageAction(text: String, onClick: () -> Unit) = TextAction(
    text = text,
    onClick = onClick,
    color = StoneitTheme.colors.background,
    style = StoneitTheme.text.button.copy(fontWeight = FontWeight.Bold),
)
