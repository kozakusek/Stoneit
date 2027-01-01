package io.github.kozakusek.stoneit.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.kozakusek.stoneit.ui.theme.StoneitShapes
import io.github.kozakusek.stoneit.ui.theme.StoneitTheme

/** With large text, things that sit side by side move below each other. */
@Composable
@ReadOnlyComposable
fun isLargeText(): Boolean = LocalDensity.current.fontScale >= 1.3f

/** A button that grows with its text. [label] is what TalkBack reads when the text alone is not enough. */
@Composable
fun TextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    color: Color = StoneitTheme.colors.text,
    background: Color = Color.Transparent,
    border: BorderStroke? = null,
    shape: Shape = StoneitShapes.choice,
    style: TextStyle = StoneitTheme.text.button,
    minHeight: Dp = 48.dp,
    padding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
) {
    Box(
        modifier
            .clip(shape)
            .background(background)
            .then(if (border == null) Modifier else Modifier.border(border, shape))
            .clickable(role = Role.Button, onClick = onClick)
            .then(if (label == null) Modifier else Modifier.semantics { contentDescription = label })
            .defaultMinSize(minWidth = 48.dp, minHeight = minHeight)
            .padding(padding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            // The label replaces the text, so TalkBack does not read both.
            if (label == null) Modifier else Modifier.clearAndSetSemantics {},
            color = color,
            style = style,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun IconAction(icon: LineIcon, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(48.dp)
            .clip(StoneitShapes.choice)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        LineIcon(icon, 24.dp, StoneitTheme.colors.text)
    }
}
