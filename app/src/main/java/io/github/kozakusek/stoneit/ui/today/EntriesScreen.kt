package io.github.kozakusek.stoneit.ui.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import io.github.kozakusek.stoneit.R
import io.github.kozakusek.stoneit.ui.IconAction
import io.github.kozakusek.stoneit.ui.LineIcons
import io.github.kozakusek.stoneit.ui.TextAction
import io.github.kozakusek.stoneit.ui.isLargeText
import io.github.kozakusek.stoneit.ui.theme.StoneitTheme
import io.github.kozakusek.stoneit.ui.timeFormat

/** "Recorded today". A removed entry stays in place with "Put back". */
@Composable
fun EntriesScreen(
    entries: List<RecordedEntry>,
    onBack: () -> Unit,
    onEdit: (RecordedEntry) -> Unit,
    onRemove: (RecordedEntry) -> Unit,
    onPutBack: (RecordedEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = StoneitTheme.colors
    val title = stringResource(R.string.recorded_today)
    Column(
        modifier
            .fillMaxSize()
            .semantics { paneTitle = title }
            .screenInsets()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(
            Modifier
                .offset(x = (-12).dp)
                .heightIn(min = 52.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconAction(LineIcons.back, stringResource(R.string.back_to_today), onBack)
            Text(title, Modifier.semantics { heading() }, color = colors.text, style = StoneitTheme.text.pageTitle)
        }
        if (entries.isEmpty()) {
            Text(
                stringResource(R.string.nothing_recorded_today),
                Modifier.padding(top = 16.dp),
                color = colors.secondaryText,
                style = StoneitTheme.text.body,
            )
        }
        entries.forEach { entry ->
            key(entry.id) {
                EntryRow(entry, { onEdit(entry) }, { onRemove(entry) }, { onPutBack(entry) })
                HorizontalDivider(color = colors.line)
            }
        }
    }
}

@Composable
private fun EntryRow(entry: RecordedEntry, onEdit: () -> Unit, onRemove: () -> Unit, onPutBack: () -> Unit) {
    val time = timeFormat(LocalContext.current).format(entry.at)
    val arrangement = Arrangement.spacedBy(10.dp)
    if (isLargeText()) {
        Column(Modifier.padding(vertical = 12.dp)) {
            EntryText(entry, time, Modifier.fillMaxWidth())
            Row(Modifier.align(Alignment.End), arrangement, Alignment.CenterVertically) {
                EntryActions(entry, time, onEdit, onRemove, onPutBack)
            }
        }
    } else {
        Row(Modifier.heightIn(min = 74.dp), arrangement, Alignment.CenterVertically) {
            EntryText(entry, time, Modifier.weight(1f))
            EntryActions(entry, time, onEdit, onRemove, onPutBack)
        }
    }
}

@Composable
private fun EntryText(entry: RecordedEntry, time: String, modifier: Modifier) {
    val colors = StoneitTheme.colors
    val text = StoneitTheme.text
    val detail = if (entry.isRemoved) stringResource(R.string.removed) else entry.note
    val sentence = if (detail == null) {
        stringResource(R.string.habit_and_time, entry.name, time)
    } else {
        stringResource(R.string.entry_sentence, entry.name, time, detail)
    }
    val line = if (entry.isRemoved) TextDecoration.LineThrough else null
    Row(
        modifier
            .padding(vertical = 6.dp)
            .clearAndSetSemantics { contentDescription = sentence },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            time,
            Modifier.widthIn(min = 48.dp),
            color = colors.secondaryText,
            style = text.body.copy(textDecoration = line, fontFeatureSettings = "tnum"),
            maxLines = 1,
        )
        Column {
            Text(
                entry.name,
                color = if (entry.isRemoved) colors.secondaryText else colors.text,
                style = text.rowName.copy(textDecoration = line, lineHeight = 1.2.em),
            )
            detail?.let { Text(it, color = colors.secondaryText, style = text.small.copy(lineHeight = 1.25.em)) }
        }
    }
}

@Composable
private fun EntryActions(
    entry: RecordedEntry,
    time: String,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
    onPutBack: () -> Unit,
) {
    val colors = StoneitTheme.colors
    if (entry.isRemoved) {
        TextAction(
            text = stringResource(R.string.put_back),
            onClick = onPutBack,
            label = stringResource(R.string.put_back_entry_label, entry.name, time),
            background = colors.quietGoal,
            style = StoneitTheme.text.button.copy(fontWeight = FontWeight.Bold),
        )
    } else {
        TextAction(
            text = stringResource(R.string.edit),
            onClick = onEdit,
            label = stringResource(R.string.edit_entry_label, entry.name, time),
            padding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        )
        TextAction(
            text = stringResource(R.string.remove),
            onClick = onRemove,
            label = stringResource(R.string.remove_entry_label, entry.name, time),
            border = BorderStroke(1.5.dp, colors.secondaryText),
        )
    }
}
