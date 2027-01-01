package io.github.kozakusek.stoneit.ui.today

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kozakusek.stoneit.R
import io.github.kozakusek.stoneit.schedule.Period
import io.github.kozakusek.stoneit.ui.LineIcon
import io.github.kozakusek.stoneit.ui.LineIcons
import io.github.kozakusek.stoneit.ui.TextAction
import io.github.kozakusek.stoneit.ui.isLargeText
import io.github.kozakusek.stoneit.ui.theme.StoneitShapes
import io.github.kozakusek.stoneit.ui.theme.StoneitTheme
import java.time.LocalDate

/** Today with everything that opens from it: the message, "Recorded today" and the entry sheet. */
@Composable
fun TodayRoot(viewModel: TodayViewModel, modifier: Modifier = Modifier) {
    val today by viewModel.today.collectAsState()
    val state = today
    val draft = viewModel.draft
    val scroll = rememberScrollState()
    val sheetFocus = remember { FocusRequester() }
    Box(
        modifier
            // A keyboard goes straight to the sheet while it is open.
            .focusProperties { onEnter = { if (viewModel.draft != null) sheetFocus.requestFocus() } }
            .focusGroup()
            .fillMaxSize()
            .background(StoneitTheme.colors.background),
    ) {
        if (state != null) {
            // Behind the sheet, TalkBack finds nothing to land on.
            Box(if (draft == null) Modifier else Modifier.clearAndSetSemantics {}) {
                if (viewModel.isShowingEntries) {
                    BackHandler(onBack = viewModel::leaveEntries)
                    EntriesScreen(
                        entries = state.entries.filter { !it.isRemoved || it.id in viewModel.justRemoved },
                        onBack = viewModel::leaveEntries,
                        onEdit = { viewModel.edit(it.id, it.name) },
                        onRemove = { viewModel.remove(it.id) },
                        onPutBack = { viewModel.putBack(it.id) },
                    )
                } else {
                    TodayScreen(
                        state = state,
                        isTapped = viewModel.isTapped,
                        onRecord = viewModel::record,
                        onShowEntries = viewModel::showEntries,
                        // The button leads nowhere until the New habit screen exists.
                        onNewHabit = {},
                        scroll = scroll,
                    )
                    viewModel.message?.let { message ->
                        MessageBar(
                            message = message,
                            onAddNote = { viewModel.edit(message.entryId, message.name) },
                            onUndo = { viewModel.undo(message) },
                            onPutBack = { viewModel.putBack(message.entryId) },
                            onTimeout = { viewModel.messageTimedOut(message) },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .screenInsets(),
                        )
                    }
                }
            }
        }
        if (draft != null) {
            BackHandler(onBack = viewModel::closeDraft)
            EntrySheet(
                draft = draft,
                otherDay = viewModel.draftDay.takeIf { it != state?.date },
                onShift = viewModel::shiftDraft,
                onMinutesAgo = viewModel::setDraftMinutesAgo,
                onClose = viewModel::closeDraft,
                onRemove = viewModel::removeDraft,
                onSave = viewModel::saveDraft,
                focus = sheetFocus,
            )
        }
    }
}

/** Keeps clear of the bars and the camera, but not of the keyboard, which only the sheet uses. */
@Composable
fun Modifier.screenInsets(): Modifier = windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))

@Composable
fun TodayScreen(
    state: TodayState,
    isTapped: Boolean,
    onRecord: (HabitRow) -> Unit,
    onShowEntries: () -> Unit,
    onNewHabit: () -> Unit,
    modifier: Modifier = Modifier,
    scroll: ScrollState = rememberScrollState(),
) {
    val colors = StoneitTheme.colors
    val text = StoneitTheme.text
    val isEmpty = state.groups.isEmpty()
    Column(
        modifier
            .fillMaxSize()
            .screenInsets()
            .verticalScroll(scroll)
            // The space at the end lets the last row scroll clear of the message.
            .padding(top = 24.dp, bottom = if (isLargeText()) 200.dp else 96.dp),
    ) {
        Header(state, isTapped, onShowEntries.takeUnless { isEmpty })
        Image(
            painter = painterResource(R.drawable.line_header),
            contentDescription = null,
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .fillMaxWidth()
                .height(8.dp),
            contentScale = ContentScale.FillBounds,
            colorFilter = ColorFilter.tint(colors.text),
        )
        Spacer(Modifier.height(16.dp))
        if (isEmpty) {
            Text(
                text = stringResource(R.string.today_empty),
                modifier = Modifier.padding(horizontal = 20.dp),
                color = colors.secondaryText,
                style = text.body,
            )
            Spacer(Modifier.height(20.dp))
            TextAction(
                text = stringResource(R.string.new_habit),
                onClick = onNewHabit,
                modifier = Modifier.padding(horizontal = 20.dp),
                color = colors.onGoal,
                background = colors.goal,
                shape = StoneitShapes.button,
            )
        }
        val rows = state.groups.flatMap { it.rows }
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            state.groups.forEach { group ->
                Column {
                    group.name?.let {
                        Text(it, Modifier.semantics { heading() }, color = colors.text, style = text.group)
                    }
                    group.rows.forEach { row ->
                        key(row.id) {
                            HabitRowView(row, rows.indexOf(row), isTapped, onRecord = { onRecord(row) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(state: TodayState, isTapped: Boolean, onShowEntries: (() -> Unit)?) {
    val pile = pileOf(state.recorded, state.counted)
    val drawing = @Composable { modifier: Modifier -> PileDrawing(pile, isTapped, modifier) }
    val hasPile = pile.stones > 0
    if (isLargeText()) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Title(state.date, Modifier)
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Summary(state)
                    onShowEntries?.let { EntriesLink(it) }
                }
                if (hasPile) drawing(Modifier)
            }
        }
    } else {
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 134.dp)
                .padding(horizontal = 20.dp),
        ) {
            if (hasPile) {
                drawing(
                    Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = 8.dp),
                )
            }
            Column {
                // The upper stones are narrow, so the title may reach over the wide ones.
                Title(state.date, Modifier.padding(end = if (hasPile) 98.dp else 0.dp))
                Summary(state)
                onShowEntries?.let { EntriesLink(it) }
            }
        }
    }
}

@Composable
private fun Title(date: LocalDate, modifier: Modifier) {
    val style = StoneitTheme.text.mainTitle
    // A long day name in large text shrinks to fit instead of breaking in the middle.
    Text(
        text = dayTitle(date, LocalConfiguration.current.locales[0]),
        modifier = modifier.semantics { heading() },
        color = StoneitTheme.colors.text,
        autoSize = TextAutoSize.StepBased(minFontSize = 16.sp, maxFontSize = style.fontSize),
        maxLines = 1,
        softWrap = false,
        style = style,
    )
}

@Composable
private fun Summary(state: TodayState) {
    val hasGoals = state.groups.any { group -> group.rows.any { !it.isLimit } }
    val summary = when {
        state.counted > 0 -> stringResource(R.string.recorded_of, state.recorded, state.counted)
        hasGoals -> stringResource(R.string.status_nothing_planned)
        else -> return
    }
    Text(
        summary,
        Modifier.padding(top = 2.dp),
        color = StoneitTheme.colors.secondaryText,
        style = StoneitTheme.text.body,
    )
}

@Composable
private fun EntriesLink(onClick: () -> Unit) {
    Row(
        Modifier
            .padding(top = 6.dp)
            .offset(x = (-10).dp)
            .clip(StoneitShapes.choice)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LineIcon(LineIcons.pencil, 20.dp, StoneitTheme.colors.text)
        Text(
            stringResource(R.string.edit_or_remove_entries),
            color = StoneitTheme.colors.text,
            style = StoneitTheme.text.button.copy(textDecoration = TextDecoration.Underline),
        )
    }
}

private val PreviewRows = listOf(
    HabitRow(1, "Stretch", "stretch", false, 0, 1, RowStatus.RightAfter("waking")),
    HabitRow(2, "Water", "glass", false, 4, 6, RowStatus.Counted(4, 6, Period.DAY)),
    HabitRow(3, "Read", "book", false, 1, 1, RowStatus.DoneToday),
    HabitRow(4, "Coffee", "cup", true, 1, 3, RowStatus.WithinLimit(1, 3, Period.DAY)),
)

@Preview(name = "Light", widthDp = 390, heightDp = 844)
@Preview(name = "Dark", widthDp = 390, heightDp = 844, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "200% text", widthDp = 390, heightDp = 844, fontScale = 2f)
@Composable
private fun TodayPreview() {
    StoneitTheme {
        Box(Modifier.background(StoneitTheme.colors.background)) {
            TodayScreen(
                state = TodayState(
                    date = LocalDate.of(2026, 12, 30),
                    groups = listOf(RowGroup("Body", PreviewRows)),
                    recorded = 2,
                    counted = 3,
                    entries = emptyList(),
                ),
                isTapped = false,
                onRecord = {},
                onShowEntries = {},
                onNewHabit = {},
            )
        }
    }
}
