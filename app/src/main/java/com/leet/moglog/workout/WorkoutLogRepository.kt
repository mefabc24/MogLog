package com.leet.moglog.workout

import java.util.UUID

class WorkoutLogRepository(private val dao: WorkoutLogDao) {
    suspend fun create(log: WorkoutLog) {
        dao.insert(log)
    }

    suspend fun listForPlan(workoutPlanId: UUID): List<WorkoutLog> {
        return dao.listForPlan(workoutPlanId)
    }
}
