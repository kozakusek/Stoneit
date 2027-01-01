package io.github.kozakusek.stoneit.ui.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kozakusek.stoneit.R
import io.github.kozakusek.stoneit.ui.IconAction
import io.github.kozakusek.stoneit.ui.LineIcons
import io.github.kozakusek.stoneit.ui.TextAction
import io.github.kozakusek.stoneit.ui.isLargeText
import io.github.kozakusek.stoneit.ui.rise
import io.github.kozakusek.stoneit.ui.theme.StoneitShapes
import io.github.kozakusek.stoneit.ui.theme.StoneitTheme
import io.github.kozakusek.stoneit.ui.timeFormat
import java.time.LocalDate

/** Changes one entry. [otherDay] is the day it will count for, when that is not today. */
@Composable
fun EntrySheet(
    draft: EntryDraft,
    otherDay: LocalDate?,
    onShift: (Long) -> Unit,
    onMinutesAgo: (Long) -> Unit,
    onClose: () -> Unit,
    onRemove: () -> Unit,
    onSave: (note: String) -> Unit,
    focus: FocusRequester,
    modifier: Modifier = Modifier,
) {
    val colors = StoneitTheme.colors
    val text = StoneitTheme.text
    val pane = stringResource(R.string.edit_entry)
    val note = rememberTextFieldState(draft.savedNote)
    val inputMode = LocalInputModeManager.current
    LaunchedEffect(Unit) {
        // By touch this would open the keyboard for the note, which nobody asked for.
        if (inputMode.inputMode == InputMode.Keyboard) focus.requestFocus()
    }
    Box(
        modifier
            .fillMaxSize()
            .background(colors.scrim)
            // Taps outside do nothing, so a note is never lost by accident.
            .pointerInput(Unit) { detectTapGestures {} }
            .statusBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            Modifier
                .semantics { paneTitle = pane }
                .focusRequester(focus)
                .focusProperties { onExit = { cancelFocusChange() } }
                .focusGroup()
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .rise("sheet ${draft.id}")
                .clip(StoneitShapes.sheet)
                .background(colors.panel)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    draft.name,
                    Modifier
                        .weight(1f)
                        .semantics { heading() },
                    color = colors.text,
                    style = text.pageTitle.copy(fontSize = 26.sp),
                )
                IconAction(LineIcons.close, stringResource(R.string.close), onClose, Modifier.offset(x = 8.dp))
            }
            TimeControls(draft, onShift)
            dayOrLimitText(draft, otherDay)?.let {
                Text(
                    it,
                    Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    color = colors.secondaryText,
                    style = text.small,
                )
            }
            Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(8.dp)) {
                QuickTime(stringResource(R.string.now)) { onMinutesAgo(0) }
                QuickTime(stringResource(R.string.fifteen_minutes_ago)) { onMinutesAgo(15) }
                QuickTime(stringResource(R.string.one_hour_ago)) { onMinutesAgo(60) }
            }
            NoteField(note)
            Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(10.dp)) {
                // With large text both buttons get the same room, so "Remove" stays in one piece.
                TextAction(
                    text = stringResource(R.string.remove),
                    onClick = onRemove,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    border = BorderStroke(1.5.dp, colors.secondaryText),
                    shape = StoneitShapes.button,
                    minHeight = 56.dp,
                )
                TextAction(
                    text = stringResource(R.string.save),
                    onClick = { onSave(note.text.toString()) },
                    modifier = Modifier
                        .weight(if (isLargeText()) 1f else 1.6f)
                        .fillMaxHeight(),
                    color = colors.onGoal,
                    background = colors.goal,
                    shape = StoneitShapes.button,
                    style = text.rowName.copy(fontWeight = FontWeight.Bold),
                    minHeight = 56.dp,
                )
            }
        }
    }
}

@Composable
private fun dayOrLimitText(draft: EntryDraft, otherDay: LocalDate?): String? = when {
    otherDay != null -> stringResource(
        R.string.counts_for_another_day,
        dayTitle(otherDay, LocalConfiguration.current.locales[0]),
    )
    draft.isHeldAtNow -> stringResource(R.string.not_later_than_now)
    else -> null
}

@Composable
private fun TimeControls(draft: EntryDraft, onShift: (Long) -> Unit) {
    val colors = StoneitTheme.colors
    val style = StoneitTheme.text.button.copy(
        fontSize = 36.sp,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = "tnum",
    )
    Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(8.dp)) {
        ShiftButton(stringResource(R.string.minus_five), stringResource(R.string.five_minutes_earlier)) { onShift(-5) }
        // Becomes a button when the clock exists.
        Box(
            Modifier
                .weight(1f)
                .heightIn(min = 66.dp)
                .border(2.dp, colors.secondaryText, StoneitShapes.choice)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                timeFormat(LocalContext.current).format(draft.at),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                color = colors.text,
                autoSize = TextAutoSize.StepBased(minFontSize = 16.sp, maxFontSize = style.fontSize),
                maxLines = 1,
                softWrap = false,
                style = style,
            )
        }
        ShiftButton(stringResource(R.string.plus_five), stringResource(R.string.five_minutes_later)) { onShift(5) }
    }
}

@Composable
private fun ShiftButton(text: String, label: String, onClick: () -> Unit) = TextAction(
    text = text,
    onClick = onClick,
    modifier = Modifier
        .width(62.dp)
        .fillMaxHeight(),
    label = label,
    background = StoneitTheme.colors.background,
    minHeight = 66.dp,
    padding = PaddingValues(4.dp),
)

@Composable
private fun RowScope.QuickTime(text: String, onClick: () -> Unit) = TextAction(
    text = text,
    onClick = onClick,
    modifier = Modifier
        .weight(1f)
        .fillMaxHeight(),
    border = BorderStroke(1.5.dp, StoneitTheme.colors.line),
    style = StoneitTheme.text.small.copy(fontWeight = FontWeight.SemiBold),
    padding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
)

@Composable
private fun NoteField(note: TextFieldState) {
    val colors = StoneitTheme.colors
    val label = stringResource(R.string.note_label)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // The field itself carries the label, so it is not read twice.
        Text(
            label,
            Modifier.clearAndSetSemantics {},
            color = colors.text,
            style = StoneitTheme.text.small.copy(fontWeight = FontWeight.SemiBold),
        )
        BasicTextField(
            state = note,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = label },
            textStyle = StoneitTheme.text.body.copy(color = colors.text),
            cursorBrush = SolidColor(colors.goal),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 5),
            decorator = { field ->
                Box(
                    Modifier
                        .border(1.5.dp, colors.secondaryText, StoneitShapes.choice)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) { field() }
            },
        )
    }
}
