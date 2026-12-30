package io.github.kozakusek.stoneit.ui.today

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kozakusek.stoneit.R
import io.github.kozakusek.stoneit.ui.theme.StoneitShapes
import io.github.kozakusek.stoneit.ui.theme.StoneitTheme
import java.time.LocalDate

@Composable
fun TodayScreen(today: LocalDate, onNewHabit: () -> Unit, modifier: Modifier = Modifier) {
    val colors = StoneitTheme.colors
    val text = StoneitTheme.text
    Column(
        modifier
            .fillMaxSize()
            .background(colors.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 24.dp),
    ) {
        // A long day name in large text shrinks to fit instead of breaking in the middle.
        Text(
            text = dayTitle(today, LocalConfiguration.current.locales[0]),
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .semantics { heading() },
            color = colors.text,
            autoSize = TextAutoSize.StepBased(minFontSize = 16.sp, maxFontSize = text.mainTitle.fontSize),
            maxLines = 1,
            softWrap = false,
            style = text.mainTitle,
        )
        Image(
            painter = painterResource(R.drawable.line_header),
            contentDescription = null,
            modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 12.dp)
                .fillMaxWidth()
                .height(8.dp),
            contentScale = ContentScale.FillBounds,
            colorFilter = ColorFilter.tint(colors.text),
        )
        Text(
            text = stringResource(R.string.today_empty),
            modifier = Modifier.padding(horizontal = 20.dp),
            color = colors.secondaryText,
            style = text.body,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onNewHabit,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .heightIn(min = 48.dp),
            shape = StoneitShapes.button,
        ) {
            Text(stringResource(R.string.new_habit), style = text.button)
        }
    }
}

@Preview(name = "Light", widthDp = 390, heightDp = 844)
@Preview(name = "Dark", widthDp = 390, heightDp = 844, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "200% text", widthDp = 390, heightDp = 844, fontScale = 2f)
@Composable
private fun TodayPreview() {
    StoneitTheme {
        TodayScreen(today = LocalDate.of(2026, 12, 30), onNewHabit = {})
    }
}
