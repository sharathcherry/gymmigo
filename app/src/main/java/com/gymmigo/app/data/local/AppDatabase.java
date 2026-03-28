package com.gymmigo.app.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.gymmigo.app.data.model.Exercise;
import com.gymmigo.app.data.model.ExerciseSet;
import com.gymmigo.app.data.model.PlanDay;
import com.gymmigo.app.data.model.PlanExercise;
import com.gymmigo.app.data.model.SessionExercise;
import com.gymmigo.app.data.model.User;
import com.gymmigo.app.data.model.WorkoutPlan;
import com.gymmigo.app.data.model.WorkoutSession;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Room database for GYMMIGO app.
 * Contains all entities and provides DAOs.
 */
@Database(entities = {
        User.class,
        Exercise.class,
        WorkoutPlan.class,
        PlanDay.class,
        PlanExercise.class,
        WorkoutSession.class,
        SessionExercise.class,
        ExerciseSet.class
}, version = 1, exportSchema = true)
@TypeConverters({ Converters.class })
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "gymmigo_database";
    private static volatile AppDatabase INSTANCE;

    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract UserDao userDao();

    public abstract ExerciseDao exerciseDao();

    public abstract WorkoutPlanDao workoutPlanDao();

    public abstract WorkoutSessionDao workoutSessionDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DATABASE_NAME)
                            .addCallback(new RoomDatabase.Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    // Populate with default exercises on first creation
                                    databaseWriteExecutor.execute(() -> {
                                        populateDefaultExercises(INSTANCE.exerciseDao());
                                    });
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Populates the database with default exercises.
     */
    private static void populateDefaultExercises(ExerciseDao exerciseDao) {
        // Check if exercises already exist
        if (exerciseDao.getExerciseCount() > 0) {
            return;
        }

        // Chest exercises
        exerciseDao.insert(createExercise("Bench Press", "chest", "barbell", true));
        exerciseDao.insert(createExercise("Incline Bench Press", "chest", "barbell", true));
        exerciseDao.insert(createExercise("Decline Bench Press", "chest", "barbell", true));
        exerciseDao.insert(createExercise("Dumbbell Bench Press", "chest", "dumbbell", true));
        exerciseDao.insert(createExercise("Incline Dumbbell Press", "chest", "dumbbell", true));
        exerciseDao.insert(createExercise("Dumbbell Fly", "chest", "dumbbell", false));
        exerciseDao.insert(createExercise("Cable Fly", "chest", "cable", false));
        exerciseDao.insert(createExercise("Push Ups", "chest", "bodyweight", true));
        exerciseDao.insert(createExercise("Chest Dips", "chest", "bodyweight", true));
        exerciseDao.insert(createExercise("Machine Chest Press", "chest", "machine", true));
        exerciseDao.insert(createExercise("Pec Deck", "chest", "machine", false));

        // Back exercises
        exerciseDao.insert(createExercise("Deadlift", "back", "barbell", true));
        exerciseDao.insert(createExercise("Barbell Row", "back", "barbell", true));
        exerciseDao.insert(createExercise("Dumbbell Row", "back", "dumbbell", true));
        exerciseDao.insert(createExercise("Pull Ups", "back", "bodyweight", true));
        exerciseDao.insert(createExercise("Chin Ups", "back", "bodyweight", true));
        exerciseDao.insert(createExercise("Lat Pulldown", "back", "cable", true));
        exerciseDao.insert(createExercise("Seated Cable Row", "back", "cable", true));
        exerciseDao.insert(createExercise("T-Bar Row", "back", "barbell", true));
        exerciseDao.insert(createExercise("Face Pulls", "back", "cable", false));
        exerciseDao.insert(createExercise("Hyperextensions", "back", "bodyweight", false));

        // Shoulder exercises
        exerciseDao.insert(createExercise("Overhead Press", "shoulders", "barbell", true));
        exerciseDao.insert(createExercise("Dumbbell Shoulder Press", "shoulders", "dumbbell", true));
        exerciseDao.insert(createExercise("Arnold Press", "shoulders", "dumbbell", true));
        exerciseDao.insert(createExercise("Lateral Raises", "shoulders", "dumbbell", false));
        exerciseDao.insert(createExercise("Front Raises", "shoulders", "dumbbell", false));
        exerciseDao.insert(createExercise("Rear Delt Fly", "shoulders", "dumbbell", false));
        exerciseDao.insert(createExercise("Upright Row", "shoulders", "barbell", true));
        exerciseDao.insert(createExercise("Cable Lateral Raise", "shoulders", "cable", false));
        exerciseDao.insert(createExercise("Machine Shoulder Press", "shoulders", "machine", true));

        // Biceps exercises
        exerciseDao.insert(createExercise("Barbell Curl", "biceps", "barbell", false));
        exerciseDao.insert(createExercise("Dumbbell Curl", "biceps", "dumbbell", false));
        exerciseDao.insert(createExercise("Hammer Curl", "biceps", "dumbbell", false));
        exerciseDao.insert(createExercise("Preacher Curl", "biceps", "barbell", false));
        exerciseDao.insert(createExercise("Incline Dumbbell Curl", "biceps", "dumbbell", false));
        exerciseDao.insert(createExercise("Cable Curl", "biceps", "cable", false));
        exerciseDao.insert(createExercise("Concentration Curl", "biceps", "dumbbell", false));

        // Triceps exercises
        exerciseDao.insert(createExercise("Close Grip Bench Press", "triceps", "barbell", true));
        exerciseDao.insert(createExercise("Tricep Dips", "triceps", "bodyweight", true));
        exerciseDao.insert(createExercise("Skull Crushers", "triceps", "barbell", false));
        exerciseDao.insert(createExercise("Tricep Pushdown", "triceps", "cable", false));
        exerciseDao.insert(createExercise("Overhead Tricep Extension", "triceps", "dumbbell", false));
        exerciseDao.insert(createExercise("Rope Pushdown", "triceps", "cable", false));
        exerciseDao.insert(createExercise("Diamond Push Ups", "triceps", "bodyweight", false));

        // Leg exercises
        exerciseDao.insert(createExercise("Squat", "legs", "barbell", true));
        exerciseDao.insert(createExercise("Front Squat", "legs", "barbell", true));
        exerciseDao.insert(createExercise("Leg Press", "legs", "machine", true));
        exerciseDao.insert(createExercise("Hack Squat", "legs", "machine", true));
        exerciseDao.insert(createExercise("Lunges", "legs", "dumbbell", true));
        exerciseDao.insert(createExercise("Bulgarian Split Squat", "legs", "dumbbell", true));
        exerciseDao.insert(createExercise("Leg Extension", "legs", "machine", false));
        exerciseDao.insert(createExercise("Leg Curl", "legs", "machine", false));
        exerciseDao.insert(createExercise("Romanian Deadlift", "legs", "barbell", true));
        exerciseDao.insert(createExercise("Stiff Leg Deadlift", "legs", "barbell", true));
        exerciseDao.insert(createExercise("Hip Thrust", "legs", "barbell", true));
        exerciseDao.insert(createExercise("Goblet Squat", "legs", "dumbbell", true));
        exerciseDao.insert(createExercise("Calf Raises", "legs", "machine", false));
        exerciseDao.insert(createExercise("Seated Calf Raise", "legs", "machine", false));

        // Core exercises
        exerciseDao.insert(createExercise("Plank", "core", "bodyweight", false));
        exerciseDao.insert(createExercise("Crunches", "core", "bodyweight", false));
        exerciseDao.insert(createExercise("Leg Raises", "core", "bodyweight", false));
        exerciseDao.insert(createExercise("Hanging Leg Raises", "core", "bodyweight", false));
        exerciseDao.insert(createExercise("Cable Crunch", "core", "cable", false));
        exerciseDao.insert(createExercise("Ab Wheel Rollout", "core", "bodyweight", false));
        exerciseDao.insert(createExercise("Russian Twist", "core", "bodyweight", false));
        exerciseDao.insert(createExercise("Mountain Climbers", "core", "bodyweight", false));
        exerciseDao.insert(createExercise("Dead Bug", "core", "bodyweight", false));
        exerciseDao.insert(createExercise("Bird Dog", "core", "bodyweight", false));
    }

    private static Exercise createExercise(String name, String muscleGroup, String equipmentType, boolean isCompound) {
        Exercise exercise = new Exercise();
        exercise.setName(name);
        exercise.setMuscleGroup(muscleGroup);
        exercise.setEquipmentType(equipmentType);
        exercise.setCompound(isCompound);
        exercise.setCustom(false);
        return exercise;
    }
}
