package com.gymmigo.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.gymmigo.app.data.model.PlanDay;
import com.gymmigo.app.data.model.PlanDayWithExercises;
import com.gymmigo.app.data.model.PlanExercise;
import com.gymmigo.app.data.model.PlanWithDays;
import com.gymmigo.app.data.model.WorkoutPlan;

import java.util.List;

/**
 * Data Access Object for WorkoutPlan and related entities.
 * Handles workout plan CRUD and nested queries.
 */
@Dao
public interface WorkoutPlanDao {

    // WorkoutPlan operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertPlan(WorkoutPlan plan);

    @Update
    void updatePlan(WorkoutPlan plan);

    @Delete
    void deletePlan(WorkoutPlan plan);

    @Query("SELECT * FROM workout_plans ORDER BY updatedAt DESC")
    LiveData<List<WorkoutPlan>> getAllPlans();

    @Query("SELECT * FROM workout_plans ORDER BY updatedAt DESC")
    List<WorkoutPlan> getAllPlansSync();

    @Query("SELECT * FROM workout_plans WHERE id = :planId")
    LiveData<WorkoutPlan> getPlanById(long planId);

    @Query("SELECT * FROM workout_plans WHERE id = :planId")
    WorkoutPlan getPlanByIdSync(long planId);

    @Query("SELECT * FROM workout_plans WHERE isActive = 1 LIMIT 1")
    LiveData<WorkoutPlan> getActivePlan();

    @Query("SELECT * FROM workout_plans WHERE isActive = 1 LIMIT 1")
    WorkoutPlan getActivePlanSync();

    @Query("UPDATE workout_plans SET isActive = 0")
    void deactivateAllPlans();

    @Query("UPDATE workout_plans SET isActive = 1 WHERE id = :planId")
    void activatePlan(long planId);

    @Transaction
    @Query("SELECT * FROM workout_plans WHERE id = :planId")
    LiveData<PlanWithDays> getPlanWithDays(long planId);

    @Transaction
    @Query("SELECT * FROM workout_plans WHERE id = :planId")
    PlanWithDays getPlanWithDaysSync(long planId);

    @Transaction
    @Query("SELECT * FROM workout_plans WHERE isActive = 1 LIMIT 1")
    LiveData<PlanWithDays> getActivePlanWithDays();

    // PlanDay operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertDay(PlanDay day);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertDays(List<PlanDay> days);

    @Update
    void updateDay(PlanDay day);

    @Delete
    void deleteDay(PlanDay day);

    @Query("SELECT * FROM plan_days WHERE planId = :planId ORDER BY dayOrder ASC")
    LiveData<List<PlanDay>> getDaysForPlan(long planId);

    @Query("SELECT * FROM plan_days WHERE planId = :planId ORDER BY dayOrder ASC")
    List<PlanDay> getDaysForPlanSync(long planId);

    @Query("SELECT * FROM plan_days WHERE id = :dayId")
    PlanDay getDayByIdSync(long dayId);

    @Transaction
    @Query("SELECT * FROM plan_days WHERE id = :dayId")
    LiveData<PlanDayWithExercises> getDayWithExercises(long dayId);

    @Transaction
    @Query("SELECT * FROM plan_days WHERE id = :dayId")
    PlanDayWithExercises getDayWithExercisesSync(long dayId);

    @Query("DELETE FROM plan_days WHERE planId = :planId")
    void deleteDaysForPlan(long planId);

    // PlanExercise operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertPlanExercise(PlanExercise exercise);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertPlanExercises(List<PlanExercise> exercises);

    @Update
    void updatePlanExercise(PlanExercise exercise);

    @Delete
    void deletePlanExercise(PlanExercise exercise);

    @Query("SELECT * FROM plan_exercises WHERE planDayId = :dayId ORDER BY orderIndex ASC")
    LiveData<List<PlanExercise>> getExercisesForDay(long dayId);

    @Query("SELECT * FROM plan_exercises WHERE planDayId = :dayId ORDER BY orderIndex ASC")
    List<PlanExercise> getExercisesForDaySync(long dayId);

    @Query("DELETE FROM plan_exercises WHERE planDayId = :dayId")
    void deleteExercisesForDay(long dayId);

    @Query("DELETE FROM workout_plans")
    void deleteAllPlans();
}
