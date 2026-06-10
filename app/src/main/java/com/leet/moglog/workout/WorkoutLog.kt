package com.leet.moglog.workout

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "workout_logs",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutPlan::class,
            parentColumns = ["id"],
            childColumns = ["workoutPlanId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("workoutPlanId")]
)
data class WorkoutLog(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    val workoutPlanId: UUID,
    val workoutName: String,
    val completedAtEpochMillis: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,
    val completedSets: Int = 0,
    val totalSets: Int = 0,
    val completedExercises: Int = 0,
    val totalExercises: Int = 0,
    val cycleIndex: Int = 1
)
