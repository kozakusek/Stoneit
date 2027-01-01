package io.github.kozakusek.stoneit.ui.today

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.room3.Room
import androidx.test.platform.app.InstrumentationRegistry
import io.github.kozakusek.stoneit.data.EntrySource
import io.github.kozakusek.stoneit.data.HabitStore
import io.github.kozakusek.stoneit.data.StoneitDatabase
import io.github.kozakusek.stoneit.schedule.Period
import io.github.kozakusek.stoneit.schedule.Rule
import io.github.kozakusek.stoneit.ui.theme.StoneitTheme
import io.github.kozakusek.stoneit.ui.timeFormat
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule as TestRule
import org.junit.Test

class RecordingTest {
    @get:TestRule
    val compose = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val database = Room.inMemoryDatabaseBuilder(context, StoneitDatabase::class.java).build()
    private var now = Instant.parse("2026-12-30T12:20:00Z") // 13:20 in Warsaw, a Wednesday.
    private val clock = { Clock.fixed(now, ZoneId.of("Europe/Warsaw")) }
    private val dayEnd = suspend { LocalTime.MIDNIGHT }
    private val store = HabitStore(database, clock, dayEnd)
    private var fontScale by mutableStateOf(1f)
    private lateinit var viewModel: TodayViewModel

    @After
    fun close() {
        InstrumentationRegistry.getInstrumentation().setInTouchMode(true)
        database.close()
    }

    private fun addWater(goal: Int = 2) = runBlocking {
        store.addHabit("Water", "glass", Rule.AtLeast(goal, Period.DAY))
    }

    private fun open() {
        viewModel = TodayViewModel(database, store, clock, dayEnd, DayOfWeek.MONDAY)
        viewModel.refreshToday()
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                StoneitTheme { TodayRoot(viewModel) }
            }
        }
    }

    private fun time(text: String) = timeFormat(context).format(LocalTime.parse(text))
    private fun entries() = runBlocking { database.entries().onDay(LocalDate.parse("2026-12-30")).first() }

    private fun waitForLabel(label: String) =
        compose.waitUntil(5_000) { compose.onAllNodes(hasContentDescription(label)).fetchSemanticsNodes().size == 1 }

    private fun waitForText(text: String) =
        compose.waitUntil(5_000) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().size == 1 }

    private fun tap(text: String) {
        waitForText(text)
        compose.onNodeWithText(text).performClick()
    }

    private fun tapLabel(label: String) {
        waitForLabel(label)
        compose.onNodeWithContentDescription(label).performClick()
    }

    private fun record() {
        tapLabel("Record Water now")
        waitForText("Undo")
    }

    @Test
    fun oneTapRecordsAndTheRowReadsAsOneSentence() {
        addWater()
        open()
        waitForLabel("Water, 0 of 2 today")
        compose.onNodeWithText("0 of 1 recorded").assertIsDisplayed()
        record()
        waitForLabel("Water, 1 of 2 today")
        compose.onNodeWithText("1 of 1 recorded").assertIsDisplayed()
        compose.onNodeWithText("Water, ${time("13:20")}").assertIsDisplayed()
        tapLabel("Record Water now")
        waitForLabel("Water, 2 today, goal met")
        assertEquals(listOf(EntrySource.APP, EntrySource.APP), entries().map { it.source })
    }

    @Test
    fun undoMarksTheEntryAsRemoved() {
        addWater()
        open()
        record()
        tap("Undo")
        waitForLabel("Water, 0 of 2 today")
        compose.onAllNodesWithText("Undo").assertCountEquals(0)
        assertNotNull(entries().single().removedAt)
    }

    @Test
    fun theMessageStaysForTenSeconds() {
        addWater()
        open()
        record()
        compose.mainClock.advanceTimeBy(9_000)
        compose.onNodeWithText("Undo").assertIsDisplayed()
        compose.mainClock.advanceTimeBy(1_500)
        compose.onAllNodesWithText("Undo").assertCountEquals(0)
        assertEquals(1, entries().size)
    }

    @Test
    fun theSheetChangesTheTimeAndTheNote() {
        addWater()
        open()
        record()
        tap("Add note")
        tapLabel("5 minutes earlier")
        compose.onNodeWithText(time("13:15")).assertIsDisplayed()
        tap("15 min ago")
        compose.onNodeWithText(time("13:05")).assertIsDisplayed()
        compose.onNode(hasSetTextAction()).performTextReplacement("Big glass")
        tap("Save")
        compose.waitUntil(5_000) { entries().single().note == "Big glass" }
        assertEquals("13:05", entries().single().at.toLocalTime().toString())
    }

    @Test
    fun closingTheSheetKeepsTheEntryAsItWas() {
        addWater()
        open()
        record()
        tap("Add note")
        tapLabel("5 minutes earlier")
        compose.onNode(hasSetTextAction()).performTextReplacement("Big glass")
        tapLabel("Close")
        compose.onAllNodesWithText("Save").assertCountEquals(0)
        compose.waitForIdle()
        assertNull(entries().single().note)
        assertEquals("13:20", entries().single().at.toLocalTime().toString())
    }

    @Test
    fun theSheetNeverGoesPastNow() {
        addWater()
        open()
        record()
        tap("Add note")
        tapLabel("5 minutes later")
        compose.onNodeWithText(time("13:20")).assertIsDisplayed()
        compose.onNodeWithText("The time can’t be later than now").assertIsDisplayed()
    }

    @Test
    fun theSheetSaysWhenAnEntryMovesToTheDayBefore() {
        now = Instant.parse("2026-12-29T23:20:00Z") // 00:20 on Wednesday.
        addWater()
        open()
        record()
        tap("Add note")
        compose.onAllNodesWithText("Counts for Tuesday, not today").assertCountEquals(0)
        tap("1 hour ago")
        compose.onNodeWithText("Counts for Tuesday, not today").assertIsDisplayed()
        tap("Save")
        waitForLabel("Water, 0 of 2 today")
    }

    @Test
    fun theRestOfTheScreenIsOutOfReachBehindTheSheet() {
        addWater()
        open()
        record()
        tap("Add note")
        waitForText("Save")
        compose.onAllNodesWithContentDescription("Record Water now").assertCountEquals(0)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun aKeyboardStaysInsideTheSheet() {
        addWater()
        open()
        record()
        tap("Add note")
        waitForText("Save")
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        compose.waitForIdle()
        fun press(key: Key, shift: Boolean = false) {
            compose.onRoot().performKeyInput {
                if (shift) withKeyDown(Key.ShiftLeft) { pressKey(key) } else pressKey(key)
            }
            // Focus on something behind the sheet would not be found here.
            compose.onNode(isFocused()).assertExists()
        }
        repeat(4) { press(Key.Tab) }
        repeat(8) { press(Key.Tab, shift = true) }
        compose.onNodeWithContentDescription("Close").assertIsFocused()
    }

    @Test
    fun removingFromTheSheetCanBeTakenBack() {
        addWater()
        open()
        record()
        tap("Add note")
        tap("Remove")
        waitForText("Water removed")
        waitForLabel("Water, 0 of 2 today")
        tap("Put back")
        waitForLabel("Water, 1 of 2 today")
    }

    @Test
    fun aRemovedEntryStaysInPlaceUntilTheScreenIsLeft() {
        addWater()
        open()
        record()
        tap("Edit or remove entries")
        val at = time("13:20")
        tapLabel("Remove Water, $at")
        waitForLabel("Water, $at, Removed")
        tapLabel("Put back Water, $at")
        waitForLabel("Water, $at")
        tapLabel("Remove Water, $at")
        waitForLabel("Water, $at, Removed")
        tapLabel("Back to Today")
        waitForLabel("Water, 0 of 2 today")
        tap("Edit or remove entries")
        waitForText("Nothing recorded today")
    }

    @Test
    fun todayChangesWhenTheDayEnds() {
        addWater()
        open()
        record()
        waitForLabel("Water, 1 of 2 today")
        compose.onNodeWithText("Wednesday").assertIsDisplayed()
        now = Instant.parse("2026-12-30T23:00:00Z")
        compose.runOnIdle { viewModel.refreshToday() }
        waitForText("Thursday")
        waitForLabel("Water, 0 of 2 today")
    }

    @Test
    fun everythingThatCanBeTappedIsLargeEnough() {
        addWater()
        open()
        listOf(1f, 2f).forEach { scale ->
            fontScale = scale
            record()
            checkTouchTargets()
            tap("Add note")
            waitForText("Save")
            checkTouchTargets()
            compose.onNodeWithText("Save").performScrollTo().assertIsDisplayed()
            tapLabel("Close")
            tap("Edit or remove entries")
            waitForText("Recorded today")
            checkTouchTargets()
            tapLabel("Back to Today")
        }
    }

    private fun checkTouchTargets() {
        val nodes = compose.onAllNodes(hasClickAction())
        val count = nodes.fetchSemanticsNodes().size
        assertTrue(count > 0)
        repeat(count) { nodes[it].assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp) }
    }
}
