package com.leet.moglog.workout

import com.leet.moglog.common.enums.Equipment
import com.leet.moglog.profile.TrainingProfile
import com.leet.moglog.profile.enums.FitnessLevel
import com.leet.moglog.profile.enums.PrimaryGoal
import com.leet.moglog.profile.enums.TrainingFocus
import com.leet.moglog.profile.enums.TrainingLocation
import com.leet.moglog.profile.enums.TrainingStyle
import com.leet.moglog.workout.enums.WorkoutSplit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.util.UUID

class WorkoutTemplateRepositoryTest {

    private val repository = WorkoutTemplateRepository()

    @Test
    fun findMatchingTemplates_returnsBroSplitTemplate_forFiveDayHypertrophyProfile() {
        val matches = repository.findMatchingTemplates(
            profile(
                trainingFrequency = 5,
                trainingStyle = TrainingStyle.HYPERTROPHY
            ),
            WorkoutSplit.BRO_SPLIT
        )

        assertEquals(1, matches.size)
        assertEquals("Classic Bro Split", matches.first().name)
    }

    @Test
    fun findMatchingTemplates_returnsEmptyList_whenNoTemplateMatchesSplitAndStyle() {
        val matches = repository.findMatchingTemplates(
            profile(
                trainingFrequency = 5,
                trainingStyle = TrainingStyle.BALANCED
            ),
            WorkoutSplit.BRO_SPLIT
        )

        assertTrue(matches.isEmpty())
    }

    @Test
    fun findMatchingTemplates_treatsEmptyGoalAndLocationSetsAsWildcard() {
        val matches = repository.findMatchingTemplates(
            profile(
                trainingFrequency = 3,
                trainingStyle = TrainingStyle.BALANCED,
                primaryGoal = PrimaryGoal.ENDURANCE,
                fitnessLevel = FitnessLevel.BEGINNER,
                trainingLocation = TrainingLocation.HOME
            ),
            WorkoutSplit.FULL_BODY
        )

        assertTrue(matches.any { it.name == "Beginner Full Body" })
    }

    @Test
    fun findMatchingTemplates_filtersOutTemplates_whenRequiredEquipmentIsMissing() {
        val matches = repository.findMatchingTemplates(
            profile(
                trainingFrequency = 5,
                trainingStyle = TrainingStyle.HYPERTROPHY,
                availableEquipment = listOf(Equipment.BARBELL, Equipment.BENCH)
            ),
            WorkoutSplit.BRO_SPLIT
        )

        assertTrue(matches.isEmpty())
    }

    @Test
    fun findMatchingTemplates_matchesWhenStyleIsOneOfMultipleSupportedValues() {
        val matches = repository.findMatchingTemplates(
            profile(
                trainingFrequency = 6,
                trainingStyle = TrainingStyle.HYPERTROPHY,
                primaryGoal = PrimaryGoal.HYPERTROPHY,
                trainingFocus = TrainingFocus.UPPER_BODY
            ),
            WorkoutSplit.TORSO_LIMB_SPLIT
        )

        assertTrue(matches.any { it.name == "Balanced Torso Limb Performance" })
    }

    @Test
    fun explore_findMatchingTemplates_printsMatchesToConsole() {
        findAndPrintMatches(
            profile(
                trainingFrequency = 6,
                trainingStyle = TrainingStyle.BALANCED,
                trainingFocus = TrainingFocus.UPPER_BODY,
                fitnessLevel = FitnessLevel.INTERMEDIATE
            ),
            WorkoutSplit.TORSO_LIMB_SPLIT
        )
    }

    private fun findAndPrintMatches(
        profile: TrainingProfile,
        split: WorkoutSplit
    ): List<WorkoutPlanTemplate> {
        val matches = repository.findMatchingTemplates(profile, split)

        println("Profile: days=${profile.trainingFrequency}, style=${profile.trainingStyle}, goal=${profile.primaryGoal}, level=${profile.fitnessLevel}, location=${profile.trainingLocation}, focus=${profile.trainingFocus}")
        println("Requested split: $split")

        if (matches.isEmpty()) {
            println("No matching templates found.")
            return matches
        }

        matches.forEachIndexed { index, plan ->
            println("[${index + 1}] ${plan.name} | ${plan.description}")
            println("    days=${plan.workoutDaysPerWeek}, styles=${plan.supportedStyles}, workouts=${plan.workouts.size}")
            plan.workouts.forEach { workout ->
                val exercises = workout.exercises.joinToString(", ") { it.exerciseId }
                println("    - ${workout.name}: $exercises")
            }
        }

        return matches
    }

    private fun profile(
        trainingFrequency: Int,
        trainingStyle: TrainingStyle,
        primaryGoal: PrimaryGoal = PrimaryGoal.HYPERTROPHY,
        fitnessLevel: FitnessLevel = FitnessLevel.INTERMEDIATE,
        trainingFocus: TrainingFocus = TrainingFocus.BALANCED,
        trainingLocation: TrainingLocation = TrainingLocation.GYM,
        availableEquipment: List<Equipment> = listOf(
            Equipment.BARBELL,
            Equipment.DUMBBELL,
            Equipment.BENCH,
            Equipment.CABLE,
            Equipment.RACK,
            Equipment.MACHINE,
            Equipment.PULLUP_BAR
        )
    ): TrainingProfile {
        return TrainingProfile(
            userId = UUID.randomUUID(),
            profileName = "Template Repository Test Profile",
            primaryGoal = primaryGoal,
            fitnessLevel = fitnessLevel,
            trainingDays = trainingDays(trainingFrequency),
            sessionDuration = 75,
            trainingStyle = trainingStyle,
            trainingLocation = trainingLocation,
            trainingFocus = trainingFocus,
            availableEquipment = availableEquipment
        )
    }

    private fun trainingDays(frequency: Int): Set<DayOfWeek> =
        DayOfWeek.entries.take(frequency).toSet()
}
