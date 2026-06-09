package com.leet.moglog.infrastructure.database.converter

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.leet.moglog.common.enums.Equipment
import com.leet.moglog.workout.Workout
import java.time.DayOfWeek

class ListConverters {
    private val gson = Gson()

    // Converter for List<Equipment>
    @TypeConverter
    fun fromEquipmentList(list: List<Equipment>?): String? {
        return gson.toJson(list)
    }

    @TypeConverter
    fun toEquipmentList(value: String?): List<Equipment> {
        if (value.isNullOrBlank()) return emptyList()

        val type = object : TypeToken<List<Equipment>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromEquipmentSet(set: Set<Equipment>?): String? {
        return gson.toJson(set)
    }

    @TypeConverter
    fun toEquipmentSet(value: String?): Set<Equipment> {
        if (value.isNullOrBlank()) return emptySet()

        val type = object : TypeToken<Set<Equipment>>() {}.type
        return gson.fromJson(value, type)
    }

    @TypeConverter
    fun fromTrainingDays(days: Set<DayOfWeek>?): String? {
        return gson.toJson(days?.map { it.name })
    }

    @TypeConverter
    fun toTrainingDays(value: String?): Set<DayOfWeek> {
        if (value.isNullOrBlank()) return emptySet()

        val type = object : TypeToken<List<String>>() {}.type
        val names: List<String> = gson.fromJson(value, type)
        return names.map { DayOfWeek.valueOf(it) }.toSet()
    }

    // Converter for List<Workout>
    @TypeConverter
    fun fromWorkoutList(list: List<Workout>?): String? {
        return gson.toJson(list)
    }

    @TypeConverter
    fun toWorkoutList(value: String?): List<Workout> {
        if (value.isNullOrBlank()) return emptyList()

        val type = object : TypeToken<List<Workout>>() {}.type
        return gson.fromJson(value, type)
    }

}
