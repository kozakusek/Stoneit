package io.github.kozakusek.stoneit.data

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Opens a database made from each saved version with today's code. */
class UpgradeTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val file = instrumentation.targetContext.getDatabasePath("upgrade-test.db")

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation = instrumentation,
        file = file,
        driver = AndroidSQLiteDriver(),
        databaseClass = StoneitDatabase::class,
    )

    @Test
    fun opensVersion1() = runBlocking {
        helper.createDatabase(1).close()
        val database = androidx.room3.Room
            .databaseBuilder(instrumentation.targetContext, StoneitDatabase::class.java, file.name).build()
        assertEquals(emptyList<Habit>(), database.habits().habits().first())
        database.close()
    }
}
