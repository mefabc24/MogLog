package com.leet.moglog.infrastructure.database.converter

import androidx.room.TypeConverter
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.UUID

class CommonConverters {
    // LocalDate Converter
    @TypeConverter fun fromDate(date: LocalDate?): String? = date?.toString()
    @TypeConverter fun toDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    @TypeConverter fun fromUuid(uuid: UUID?): String? = uuid?.toString()
    @TypeConverter fun toUuid(value: String?): UUID? = value?.let { UUID.fromString(it) }

    @TypeConverter fun fromDayOfWeek(day: DayOfWeek?): String? = day?.name
    @TypeConverter fun toDayOfWeek(value: String?): DayOfWeek? = value?.let { DayOfWeek.valueOf(it) }
}
