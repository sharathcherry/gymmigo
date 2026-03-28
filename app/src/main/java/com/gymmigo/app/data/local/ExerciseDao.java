package com.gymmigo.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.gymmigo.app.data.model.Exercise;

import java.util.List;

/**
 * Data Access Object for Exercise entity.
 * Handles exercise library database operations.
 */
@Dao
public interface ExerciseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Exercise exercise);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Exercise> exercises);

    @Update
    void update(Exercise exercise);

    @Delete
    void delete(Exercise exercise);

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    LiveData<List<Exercise>> getAllExercises();

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    List<Exercise> getAllExercisesSync();

    @Query("SELECT * FROM exercises WHERE id = :exerciseId")
    LiveData<Exercise> getExerciseById(long exerciseId);

    @Query("SELECT * FROM exercises WHERE id = :exerciseId")
    Exercise getExerciseByIdSync(long exerciseId);

    @Query("SELECT * FROM exercises WHERE muscleGroup = :muscleGroup ORDER BY name ASC")
    LiveData<List<Exercise>> getExercisesByMuscleGroup(String muscleGroup);

    @Query("SELECT * FROM exercises WHERE equipmentType = :equipmentType ORDER BY name ASC")
    LiveData<List<Exercise>> getExercisesByEquipment(String equipmentType);

    @Query("SELECT * FROM exercises WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    LiveData<List<Exercise>> searchExercises(String query);

    @Query("SELECT * FROM exercises WHERE isCustom = 1 ORDER BY name ASC")
    LiveData<List<Exercise>> getCustomExercises();

    @Query("SELECT COUNT(*) FROM exercises")
    int getExerciseCount();

    @Query("DELETE FROM exercises WHERE isCustom = 1")
    void deleteCustomExercises();

    @Query("DELETE FROM exercises")
    void deleteAll();
}
