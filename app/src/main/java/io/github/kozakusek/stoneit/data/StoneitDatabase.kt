package io.github.kozakusek.stoneit.data

import android.content.Context
import androidx.room3.ColumnTypeConverter
import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import io.github.kozakusek.stoneit.schedule.Rule
import java.time.Instant
import java.time.LocalDate

/** Every change to the tables needs a new version and an upgrade test. */
@Database(entities = [Group::class, Habit::class, HabitSchedule::class, Entry::class], version = 1)
@ColumnTypeConverters(Converters::class)
abstract class StoneitDatabase : RoomDatabase() {
    abstract fun habits(): HabitDao
    abstract fun entries(): EntryDao

    companion object {
        const val FILE_NAME = "stoneit.db"

        fun open(context: Context): StoneitDatabase =
            Room.databaseBuilder(context.applicationContext, StoneitDatabase::class.java, FILE_NAME).build()
    }
}

class Converters {
    @ColumnTypeConverter
    fun instantToMillis(value: Instant?): Long? = value?.toEpochMilli()

    @ColumnTypeConverter
    fun millisToInstant(value: Long?): Instant? = value?.let(Instant::ofEpochMilli)

    @ColumnTypeConverter
    fun dateToText(value: LocalDate?): String? = value?.toString()

    @ColumnTypeConverter
    fun textToDate(value: String?): LocalDate? = value?.let(LocalDate::parse)

    @ColumnTypeConverter
    fun ruleToText(value: Rule): String = value.toText()

    @ColumnTypeConverter
    fun textToRule(value: String): Rule = ruleFromText(value)
}
