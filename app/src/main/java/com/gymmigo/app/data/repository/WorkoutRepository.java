package com.gymmigo.app.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.gymmigo.app.data.local.AppDatabase;
import com.gymmigo.app.data.local.WorkoutSessionDao;
import com.gymmigo.app.data.model.ExerciseSet;
import com.gymmigo.app.data.model.SessionExercise;
import com.gymmigo.app.data.model.SessionExerciseWithSets;
import com.gymmigo.app.data.model.WorkoutSession;
import com.gymmigo.app.data.model.WorkoutWithExercises;

import java.util.List;

/**
 * Repository for Workout session operations.
 * Handles workout tracking, history, and analytics data.
 */
public class WorkoutRepository {

    private final WorkoutSessionDao workoutSessionDao;

    public WorkoutRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        this.workoutSessionDao = database.workoutSessionDao();
    }

    public WorkoutRepository(WorkoutSessionDao workoutSessionDao) {
        this.workoutSessionDao = workoutSessionDao;
    }

    // WorkoutSession operations
    public void insertSession(WorkoutSession session, OnSessionInsertedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = workoutSessionDao.insertSession(session);
            if (callback != null) {
                callback.onSessionInserted(id);
            }
        });
    }

    public void updateSession(WorkoutSession session) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            workoutSessionDao.updateSession(session);
        });
    }

    public void deleteSession(WorkoutSession session) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            workoutSessionDao.deleteSession(session);
        });
    }

    public LiveData<List<WorkoutSession>> getAllSessions() {
        return workoutSessionDao.getAllSessions();
    }

    public LiveData<List<WorkoutSession>> getRecentSessions(int limit) {
        return workoutSessionDao.getRecentSessions(limit);
    }

    public LiveData<WorkoutSession> getSessionById(long sessionId) {
        return workoutSessionDao.getSessionById(sessionId);
    }

    public LiveData<WorkoutSession> getInProgressSession() {
        return workoutSessionDao.getInProgressSession();
    }

    public void getInProgressSessionSync(OnSessionLoadedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            WorkoutSession session = workoutSessionDao.getInProgressSessionSync();
            if (callback != null) {
                callback.onSessionLoaded(session);
            }
        });
    }

    public LiveData<WorkoutWithExercises> getSessionWithExercises(long sessionId) {
        return workoutSessionDao.getSessionWithExercises(sessionId);
    }

    public LiveData<WorkoutWithExercises> getInProgressSessionWithExercises() {
        return workoutSessionDao.getInProgressSessionWithExercises();
    }

    public LiveData<List<WorkoutWithExercises>> getAllSessionsWithExercises() {
        return workoutSessionDao.getAllSessionsWithExercises();
    }

    public LiveData<List<WorkoutSession>> getSessionsInRange(long startDate, long endDate) {
        return workoutSessionDao.getSessionsInRange(startDate, endDate);
    }

    public void getSessionsInRangeSync(long startDate, long endDate, OnSessionsLoadedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<WorkoutSession> sessions = workoutSessionDao.getSessionsInRangeSync(startDate, endDate);
            if (callback != null) {
                callback.onSessionsLoaded(sessions);
            }
        });
    }

    public LiveData<Integer> getCompletedWorkoutCount() {
        return workoutSessionDao.getCompletedWorkoutCount();
    }

    public void getWorkoutCountInRange(long startDate, long endDate, OnIntResultCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int count = workoutSessionDao.getWorkoutCountInRange(startDate, endDate);
            if (callback != null) {
                callback.onResult(count);
            }
        });
    }

    public void getTotalVolumeInRange(long startDate, long endDate, OnFloatResultCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            float volume = workoutSessionDao.getTotalVolumeInRange(startDate, endDate);
            if (callback != null) {
                callback.onResult(volume);
            }
        });
    }

    // SessionExercise operations
    public void insertSessionExercise(SessionExercise exercise, OnExerciseInsertedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = workoutSessionDao.insertSessionExercise(exercise);
            if (callback != null) {
                callback.onExerciseInserted(id);
            }
        });
    }

    public void updateSessionExercise(SessionExercise exercise) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            workoutSessionDao.updateSessionExercise(exercise);
        });
    }

    public void deleteSessionExercise(SessionExercise exercise) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            workoutSessionDao.deleteSessionExercise(exercise);
        });
    }

    public LiveData<List<SessionExercise>> getExercisesForSession(long sessionId) {
        return workoutSessionDao.getExercisesForSession(sessionId);
    }

    public LiveData<List<SessionExerciseWithSets>> getExercisesWithSetsForSession(long sessionId) {
        return workoutSessionDao.getExercisesWithSetsForSession(sessionId);
    }

    public void getExercisesWithSetsForSessionSync(long sessionId, OnExercisesLoadedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<SessionExerciseWithSets> exercises = workoutSessionDao.getExercisesWithSetsForSessionSync(sessionId);
            if (callback != null) {
                callback.onExercisesLoaded(exercises);
            }
        });
    }

    // ExerciseSet operations
    public void insertSet(ExerciseSet set, OnSetInsertedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = workoutSessionDao.insertSet(set);
            if (callback != null) {
                callback.onSetInserted(id);
            }
        });
    }

    public void updateSet(ExerciseSet set) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            workoutSessionDao.updateSet(set);
        });
    }

    public void deleteSet(ExerciseSet set) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            workoutSessionDao.deleteSet(set);
        });
    }

    public LiveData<List<ExerciseSet>> getSetsForExercise(long sessionExerciseId) {
        return workoutSessionDao.getSetsForExercise(sessionExerciseId);
    }

    // Personal Records
    public void getMaxWeightForExercise(long exerciseId, OnFloatResultCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            float maxWeight = workoutSessionDao.getMaxWeightForExercise(exerciseId);
            if (callback != null) {
                callback.onResult(maxWeight);
            }
        });
    }

    public void getMaxRepsForExercise(long exerciseId, OnIntResultCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int maxReps = workoutSessionDao.getMaxRepsForExercise(exerciseId);
            if (callback != null) {
                callback.onResult(maxReps);
            }
        });
    }

    /**
     * Complete a workout session and calculate totals.
     */
    public void completeSession(long sessionId, OnSessionCompletedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            WorkoutWithExercises workoutWithExercises = workoutSessionDao.getSessionWithExercisesSync(sessionId);
            if (workoutWithExercises != null && workoutWithExercises.session != null) {
                WorkoutSession session = workoutWithExercises.session;

                // Calculate totals
                float totalVolume = 0f;
                int totalSets = 0;
                int totalExercises = 0;

                if (workoutWithExercises.exercises != null) {
                    totalExercises = workoutWithExercises.exercises.size();

                    for (SessionExerciseWithSets exerciseWithSets : workoutWithExercises.exercises) {
                        if (exerciseWithSets.sets != null) {
                            for (ExerciseSet set : exerciseWithSets.sets) {
                                if (set.isCompleted()) {
                                    totalSets++;
                                    totalVolume += set.getVolume();
                                }
                            }
                        }
                    }
                }

                session.setEndTime(System.currentTimeMillis());
                session.setDurationMinutes((int) ((session.getEndTime() - session.getStartTime()) / 60000));
                session.setTotalVolume(totalVolume);
                session.setTotalSets(totalSets);
                session.setTotalExercises(totalExercises);
                session.setCompleted(true);
                session.setInProgress(false);

                workoutSessionDao.updateSession(session);

                if (callback != null) {
                    callback.onSessionCompleted(session);
                }
            }
        });
    }

    public void deleteAllSessions() {
        AppDatabase.databaseWriteExecutor.execute(workoutSessionDao::deleteAllSessions);
    }

    // Callback interfaces
    public interface OnSessionInsertedCallback {
        void onSessionInserted(long sessionId);
    }

    public interface OnSessionLoadedCallback {
        void onSessionLoaded(WorkoutSession session);
    }

    public interface OnSessionsLoadedCallback {
        void onSessionsLoaded(List<WorkoutSession> sessions);
    }

    public interface OnSessionCompletedCallback {
        void onSessionCompleted(WorkoutSession session);
    }

    public interface OnExerciseInsertedCallback {
        void onExerciseInserted(long exerciseId);
    }

    public interface OnSetInsertedCallback {
        void onSetInserted(long setId);
    }

    public interface OnIntResultCallback {
        void onResult(int result);
    }

    public interface OnFloatResultCallback {
        void onResult(float result);
    }

    public interface OnExercisesLoadedCallback {
        void onExercisesLoaded(List<SessionExerciseWithSets> exercises);
    }
}
