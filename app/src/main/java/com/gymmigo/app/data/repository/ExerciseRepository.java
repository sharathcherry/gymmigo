package com.gymmigo.app.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.gymmigo.app.data.local.AppDatabase;
import com.gymmigo.app.data.local.ExerciseDao;
import com.gymmigo.app.data.model.Exercise;

import java.util.List;

/**
 * Repository for Exercise data operations.
 * Manages exercise library.
 */
public class ExerciseRepository {

    private final ExerciseDao exerciseDao;

    public ExerciseRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        this.exerciseDao = database.exerciseDao();
    }

    public ExerciseRepository(ExerciseDao exerciseDao) {
        this.exerciseDao = exerciseDao;
    }

    public void insert(Exercise exercise) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            exerciseDao.insert(exercise);
        });
    }

    public void insertAll(List<Exercise> exercises) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            exerciseDao.insertAll(exercises);
        });
    }

    public void update(Exercise exercise) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            exerciseDao.update(exercise);
        });
    }

    public void delete(Exercise exercise) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            exerciseDao.delete(exercise);
        });
    }

    public LiveData<List<Exercise>> getAllExercises() {
        return exerciseDao.getAllExercises();
    }

    public void getAllExercisesSync(OnExercisesLoadedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Exercise> exercises = exerciseDao.getAllExercisesSync();
            if (callback != null) {
                callback.onExercisesLoaded(exercises);
            }
        });
    }

    public LiveData<Exercise> getExerciseById(long exerciseId) {
        return exerciseDao.getExerciseById(exerciseId);
    }

    public void getExerciseByIdSync(long exerciseId, OnExerciseLoadedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Exercise exercise = exerciseDao.getExerciseByIdSync(exerciseId);
            if (callback != null) {
                callback.onExerciseLoaded(exercise);
            }
        });
    }

    public LiveData<List<Exercise>> getExercisesByMuscleGroup(String muscleGroup) {
        return exerciseDao.getExercisesByMuscleGroup(muscleGroup);
    }

    public LiveData<List<Exercise>> getExercisesByEquipment(String equipmentType) {
        return exerciseDao.getExercisesByEquipment(equipmentType);
    }

    public LiveData<List<Exercise>> searchExercises(String query) {
        return exerciseDao.searchExercises(query);
    }

    public LiveData<List<Exercise>> getCustomExercises() {
        return exerciseDao.getCustomExercises();
    }

    public void deleteCustomExercises() {
        AppDatabase.databaseWriteExecutor.execute(exerciseDao::deleteCustomExercises);
    }

    public void deleteAll() {
        AppDatabase.databaseWriteExecutor.execute(exerciseDao::deleteAll);
    }

    // Callback interfaces
    public interface OnExercisesLoadedCallback {
        void onExercisesLoaded(List<Exercise> exercises);
    }

    public interface OnExerciseLoadedCallback {
        void onExerciseLoaded(Exercise exercise);
    }
}
