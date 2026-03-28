package com.gymmigo.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.gymmigo.app.data.model.ExerciseSet;
import com.gymmigo.app.data.model.SessionExercise;
import com.gymmigo.app.data.model.SessionExerciseWithSets;
import com.gymmigo.app.data.model.WorkoutSession;
import com.gymmigo.app.data.model.WorkoutWithExercises;

import java.util.List;

/**
 * Data Access Object for WorkoutSession and related entities.
 * Handles workout tracking database operations.
 */
@Dao
public interface WorkoutSessionDao {

        // WorkoutSession operations
        @Insert(onConflict = OnConflictStrategy.REPLACE)
        long insertSession(WorkoutSession session);

        @Update
        void updateSession(WorkoutSession session);

        @Delete
        void deleteSession(WorkoutSession session);

        @Query("SELECT * FROM workout_sessions ORDER BY startTime DESC")
        LiveData<List<WorkoutSession>> getAllSessions();

        @Query("SELECT * FROM workout_sessions ORDER BY startTime DESC LIMIT :limit")
        LiveData<List<WorkoutSession>> getRecentSessions(int limit);

        @Query("SELECT * FROM workout_sessions ORDER BY startTime DESC LIMIT :limit")
        List<WorkoutSession> getRecentSessionsSync(int limit);

        @Query("SELECT * FROM workout_sessions WHERE id = :sessionId")
        LiveData<WorkoutSession> getSessionById(long sessionId);

        @Query("SELECT * FROM workout_sessions WHERE id = :sessionId")
        WorkoutSession getSessionByIdSync(long sessionId);

        @Query("SELECT * FROM workout_sessions WHERE isInProgress = 1 LIMIT 1")
        LiveData<WorkoutSession> getInProgressSession();

        @Query("SELECT * FROM workout_sessions WHERE isInProgress = 1 LIMIT 1")
        WorkoutSession getInProgressSessionSync();

        @Transaction
        @Query("SELECT * FROM workout_sessions WHERE id = :sessionId")
        LiveData<WorkoutWithExercises> getSessionWithExercises(long sessionId);

        @Transaction
        @Query("SELECT * FROM workout_sessions WHERE id = :sessionId")
        WorkoutWithExercises getSessionWithExercisesSync(long sessionId);

        @Transaction
        @Query("SELECT * FROM workout_sessions WHERE isInProgress = 1 LIMIT 1")
        LiveData<WorkoutWithExercises> getInProgressSessionWithExercises();

        @Transaction
        @Query("SELECT * FROM workout_sessions ORDER BY startTime DESC")
        LiveData<List<WorkoutWithExercises>> getAllSessionsWithExercises();

        // Date range queries for analytics
        @Query("SELECT * FROM workout_sessions WHERE startTime >= :startDate AND startTime <= :endDate ORDER BY startTime DESC")
        LiveData<List<WorkoutSession>> getSessionsInRange(long startDate, long endDate);

        @Query("SELECT * FROM workout_sessions WHERE startTime >= :startDate AND startTime <= :endDate ORDER BY startTime DESC")
        List<WorkoutSession> getSessionsInRangeSync(long startDate, long endDate);

        @Query("SELECT COUNT(*) FROM workout_sessions WHERE isCompleted = 1")
        LiveData<Integer> getCompletedWorkoutCount();

        @Query("SELECT COUNT(*) FROM workout_sessions WHERE startTime >= :startDate AND startTime <= :endDate AND isCompleted = 1")
        int getWorkoutCountInRange(long startDate, long endDate);

        @Query("SELECT SUM(totalVolume) FROM workout_sessions WHERE startTime >= :startDate AND startTime <= :endDate AND isCompleted = 1")
        float getTotalVolumeInRange(long startDate, long endDate);

        // SessionExercise operations
        @Insert(onConflict = OnConflictStrategy.REPLACE)
        long insertSessionExercise(SessionExercise exercise);

        @Update
        void updateSessionExercise(SessionExercise exercise);

        @Delete
        void deleteSessionExercise(SessionExercise exercise);

        @Query("SELECT * FROM session_exercises WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
        LiveData<List<SessionExercise>> getExercisesForSession(long sessionId);

        @Query("SELECT * FROM session_exercises WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
        List<SessionExercise> getExercisesForSessionSync(long sessionId);

        @Transaction
        @Query("SELECT * FROM session_exercises WHERE id = :sessionExerciseId")
        LiveData<SessionExerciseWithSets> getSessionExerciseWithSets(long sessionExerciseId);

        @Transaction
        @Query("SELECT * FROM session_exercises WHERE id = :sessionExerciseId")
        SessionExerciseWithSets getSessionExerciseWithSetsSync(long sessionExerciseId);

        @Transaction
        @Query("SELECT * FROM session_exercises WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
        LiveData<List<SessionExerciseWithSets>> getExercisesWithSetsForSession(long sessionId);

        @Transaction
        @Query("SELECT * FROM session_exercises WHERE sessionId = :sessionId ORDER BY orderIndex ASC")
        List<SessionExerciseWithSets> getExercisesWithSetsForSessionSync(long sessionId);

        // ExerciseSet operations
        @Insert(onConflict = OnConflictStrategy.REPLACE)
        long insertSet(ExerciseSet set);

        @Update
        void updateSet(ExerciseSet set);

        @Delete
        void deleteSet(ExerciseSet set);

        @Query("SELECT * FROM exercise_sets WHERE sessionExerciseId = :sessionExerciseId ORDER BY setNumber ASC")
        LiveData<List<ExerciseSet>> getSetsForExercise(long sessionExerciseId);

        @Query("SELECT * FROM exercise_sets WHERE sessionExerciseId = :sessionExerciseId ORDER BY setNumber ASC")
        List<ExerciseSet> getSetsForExerciseSync(long sessionExerciseId);

        @Query("DELETE FROM exercise_sets WHERE sessionExerciseId = :sessionExerciseId")
        void deleteSetsForExercise(long sessionExerciseId);

        // Personal Records
        @Query("SELECT MAX(weight) FROM exercise_sets es " +
                        "INNER JOIN session_exercises se ON es.sessionExerciseId = se.id " +
                        "WHERE se.exerciseId = :exerciseId AND es.isCompleted = 1")
        float getMaxWeightForExercise(long exerciseId);

        @Query("SELECT MAX(reps) FROM exercise_sets es " +
                        "INNER JOIN session_exercises se ON es.sessionExerciseId = se.id " +
                        "WHERE se.exerciseId = :exerciseId AND es.isCompleted = 1")
        int getMaxRepsForExercise(long exerciseId);

        @Query("DELETE FROM workout_sessions")
        void deleteAllSessions();
}
