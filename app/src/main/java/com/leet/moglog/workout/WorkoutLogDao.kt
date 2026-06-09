package com.leet.moglog.workout

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import java.util.UUID

@Dao
interface WorkoutLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(workoutLog: WorkoutLog)

    @Query("SELECT * FROM workout_logs WHERE workoutPlanId = :workoutPlanId ORDER BY completedAtEpochMillis DESC")
    suspend fun listForPlan(workoutPlanId: UUID): List<WorkoutLog>
}
