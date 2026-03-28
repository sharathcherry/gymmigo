package com.gymmigo.app.data.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.gymmigo.app.data.local.AppDatabase;
import com.gymmigo.app.data.local.ExerciseDao;
import com.gymmigo.app.data.local.WorkoutPlanDao;
import com.gymmigo.app.data.model.Exercise;
import com.gymmigo.app.data.model.PlanDay;
import com.gymmigo.app.data.model.PlanDayWithExercises;
import com.gymmigo.app.data.model.PlanExercise;
import com.gymmigo.app.data.model.PlanWithDays;
import com.gymmigo.app.data.model.User;
import com.gymmigo.app.data.model.WorkoutPlan;
import com.gymmigo.app.data.remote.ApiClient;
import com.gymmigo.app.data.remote.LlmApiService;
import com.gymmigo.app.data.remote.LlmRequest;
import com.gymmigo.app.data.remote.LlmResponse;
import com.gymmigo.app.utils.PreferenceManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for WorkoutPlan operations.
 * Handles CRUD operations and AI plan generation.
 */
public class PlanRepository {

    private final WorkoutPlanDao workoutPlanDao;
    private final ExerciseDao exerciseDao;
    private final LlmApiService llmApiService;
    private final PreferenceManager preferenceManager;
    private final Handler mainHandler;

    public PlanRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        this.workoutPlanDao = database.workoutPlanDao();
        this.exerciseDao = database.exerciseDao();
        this.llmApiService = ApiClient.getLlmApiService();
        this.preferenceManager = new PreferenceManager(application);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    // WorkoutPlan operations
    public void insertPlan(WorkoutPlan plan, OnPlanInsertedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = workoutPlanDao.insertPlan(plan);
            if (callback != null) {
                callback.onPlanInserted(id);
            }
        });
    }

    public void updatePlan(WorkoutPlan plan) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            plan.setUpdatedAt(System.currentTimeMillis());
            workoutPlanDao.updatePlan(plan);
        });
    }

    public void deletePlan(WorkoutPlan plan) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            workoutPlanDao.deletePlan(plan);
        });
    }

    public LiveData<List<WorkoutPlan>> getAllPlans() {
        return workoutPlanDao.getAllPlans();
    }

    public LiveData<WorkoutPlan> getPlanById(long planId) {
        return workoutPlanDao.getPlanById(planId);
    }

    public LiveData<WorkoutPlan> getActivePlan() {
        return workoutPlanDao.getActivePlan();
    }

    public void activatePlan(long planId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            workoutPlanDao.deactivateAllPlans();
            workoutPlanDao.activatePlan(planId);
        });
    }

    public LiveData<PlanWithDays> getPlanWithDays(long planId) {
        return workoutPlanDao.getPlanWithDays(planId);
    }

    public LiveData<PlanWithDays> getActivePlanWithDays() {
        return workoutPlanDao.getActivePlanWithDays();
    }

    // PlanDay operations
    public void insertDay(PlanDay day, OnDayInsertedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = workoutPlanDao.insertDay(day);
            if (callback != null) {
                callback.onDayInserted(id);
            }
        });
    }

    public void insertDays(List<PlanDay> days) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            workoutPlanDao.insertDays(days);
        });
    }

    public void updateDay(PlanDay day) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            workoutPlanDao.updateDay(day);
        });
    }

    public void deleteDay(PlanDay day) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            workoutPlanDao.deleteDay(day);
        });
    }

    public LiveData<List<PlanDay>> getDaysForPlan(long planId) {
        return workoutPlanDao.getDaysForPlan(planId);
    }

    public LiveData<PlanDayWithExercises> getDayWithExercises(long dayId) {
        return workoutPlanDao.getDayWithExercises(dayId);
    }

    // PlanExercise operations
    public void insertPlanExercise(PlanExercise exercise, OnExerciseInsertedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = workoutPlanDao.insertPlanExercise(exercise);
            if (callback != null) {
                callback.onExerciseInserted(id);
            }
        });
    }

    public void insertPlanExercises(List<PlanExercise> exercises) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            workoutPlanDao.insertPlanExercises(exercises);
        });
    }

    public void updatePlanExercise(PlanExercise exercise) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            workoutPlanDao.updatePlanExercise(exercise);
        });
    }

    public void deletePlanExercise(PlanExercise exercise) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            workoutPlanDao.deletePlanExercise(exercise);
        });
    }

    public LiveData<List<PlanExercise>> getExercisesForDay(long dayId) {
        return workoutPlanDao.getExercisesForDay(dayId);
    }

    /**
     * Clone an existing plan with all its days and exercises.
     */
    public void clonePlan(long planId, String newName, OnPlanInsertedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            PlanWithDays planWithDays = workoutPlanDao.getPlanWithDaysSync(planId);
            if (planWithDays == null || planWithDays.plan == null) {
                if (callback != null) {
                    callback.onPlanInserted(-1);
                }
                return;
            }

            // Create new plan
            WorkoutPlan newPlan = new WorkoutPlan();
            newPlan.setName(newName);
            newPlan.setDescription(planWithDays.plan.getDescription());
            newPlan.setDaysPerWeek(planWithDays.plan.getDaysPerWeek());
            newPlan.setSplitType(planWithDays.plan.getSplitType());
            newPlan.setAiGenerated(false);
            newPlan.setActive(false);

            long newPlanId = workoutPlanDao.insertPlan(newPlan);

            // Clone days and exercises
            if (planWithDays.days != null) {
                for (PlanDayWithExercises dayWithExercises : planWithDays.days) {
                    if (dayWithExercises.day != null) {
                        PlanDay newDay = new PlanDay();
                        newDay.setPlanId(newPlanId);
                        newDay.setDayName(dayWithExercises.day.getDayName());
                        newDay.setDayOrder(dayWithExercises.day.getDayOrder());
                        newDay.setFocus(dayWithExercises.day.getFocus());
                        newDay.setRestDay(dayWithExercises.day.isRestDay());

                        long newDayId = workoutPlanDao.insertDay(newDay);

                        // Clone exercises
                        if (dayWithExercises.exercises != null) {
                            for (PlanExercise exercise : dayWithExercises.exercises) {
                                PlanExercise newExercise = new PlanExercise();
                                newExercise.setPlanDayId(newDayId);
                                newExercise.setExerciseId(exercise.getExerciseId());
                                newExercise.setExerciseName(exercise.getExerciseName());
                                newExercise.setOrderIndex(exercise.getOrderIndex());
                                newExercise.setTargetSets(exercise.getTargetSets());
                                newExercise.setTargetReps(exercise.getTargetReps());
                                newExercise.setRestSeconds(exercise.getRestSeconds());
                                newExercise.setNotes(exercise.getNotes());

                                workoutPlanDao.insertPlanExercise(newExercise);
                            }
                        }
                    }
                }
            }

            if (callback != null) {
                callback.onPlanInserted(newPlanId);
            }
        });
    }

    /**
     * Generate a workout plan using the LLM API based on user profile.
     */
    public void generatePlanWithAI(User user, OnPlanGeneratedCallback callback) {
        String apiKey = preferenceManager.getApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            mainHandler.post(() -> callback.onError("API key not configured"));
            return;
        }

        // Build the prompt
        String prompt = buildPlanGenerationPrompt(user);

        // Create request
        LlmRequest request = new LlmRequest();
        List<LlmRequest.Message> messages = new ArrayList<>();
        messages.add(new LlmRequest.Message("system",
                "You are a professional fitness coach. Generate a detailed workout plan in JSON format only. " +
                        "The JSON must follow this exact structure: " +
                        "{\"name\": \"Plan Name\", \"description\": \"Brief description\", \"splitType\": \"push_pull_legs|upper_lower|full_body|bro_split\", "
                        +
                        "\"days\": [{\"dayName\": \"Day 1\", \"focus\": \"Chest/Push/etc\", \"isRestDay\": false, " +
                        "\"exercises\": [{\"name\": \"Exercise Name\", \"sets\": 3, \"reps\": \"8-12\", \"restSeconds\": 90}]}]}. "
                        +
                        "Only respond with valid JSON, no additional text."));
        messages.add(new LlmRequest.Message("user", prompt));
        request.setMessages(messages);

        // Make API call
        llmApiService.generateCompletion(ApiClient.formatBearerToken(apiKey), request)
                .enqueue(new Callback<LlmResponse>() {
                    @Override
                    public void onResponse(Call<LlmResponse> call, Response<LlmResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            String content = response.body().getGeneratedContent();
                            if (content != null) {
                                parsAndSavePlan(content, callback);
                            } else {
                                mainHandler.post(() -> callback.onError("Empty response from AI"));
                            }
                        } else {
                            String error = "API error: " + response.code();
                            mainHandler.post(() -> callback.onError(error));
                        }
                    }

                    @Override
                    public void onFailure(Call<LlmResponse> call, Throwable t) {
                        String error = "Network error: " + t.getMessage();
                        mainHandler.post(() -> callback.onError(error));
                    }
                });
    }

    private String buildPlanGenerationPrompt(User user) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Create a personalized workout plan for:\n");
        prompt.append("- Age: ").append(user.getAge()).append(" years\n");
        prompt.append("- Gender: ").append(user.getGender()).append("\n");
        prompt.append("- Height: ").append(user.getHeight()).append(" cm\n");
        prompt.append("- Weight: ").append(user.getWeight()).append(" kg\n");
        prompt.append("- Fitness Goal: ").append(user.getFitnessGoal()).append("\n");
        prompt.append("- Experience Level: ").append(user.getExperienceLevel()).append("\n");
        prompt.append("- Workout Days Per Week: ").append(user.getWorkoutDaysPerWeek()).append("\n");
        prompt.append("- Equipment Access: ").append(user.getEquipmentAccess()).append("\n");

        if (user.getAvailableEquipment() != null && !user.getAvailableEquipment().isEmpty()) {
            prompt.append("- Available Equipment: ").append(user.getAvailableEquipment()).append("\n");
        }

        if (user.getInjuries() != null && !user.getInjuries().isEmpty()) {
            prompt.append("- Injuries/Limitations: ").append(user.getInjuries()).append("\n");
        }

        prompt.append(
                "\nGenerate a complete weekly workout plan with specific exercises, sets, reps, and rest times. ");
        prompt.append("Choose an appropriate split based on the training frequency. ");
        prompt.append("Include rest days as needed.");

        return prompt.toString();
    }

    private void parsAndSavePlan(String jsonContent, OnPlanGeneratedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                // Extract JSON from response (in case there's extra text)
                int startIndex = jsonContent.indexOf("{");
                int endIndex = jsonContent.lastIndexOf("}") + 1;
                if (startIndex == -1 || endIndex <= startIndex) {
                    mainHandler.post(() -> callback.onError("Invalid JSON response"));
                    return;
                }
                String cleanJson = jsonContent.substring(startIndex, endIndex);

                JsonObject planJson = JsonParser.parseString(cleanJson).getAsJsonObject();

                // Create plan
                WorkoutPlan plan = new WorkoutPlan();
                plan.setName(planJson.has("name") ? planJson.get("name").getAsString() : "AI Generated Plan");
                plan.setDescription(planJson.has("description") ? planJson.get("description").getAsString() : "");
                plan.setSplitType(planJson.has("splitType") ? planJson.get("splitType").getAsString() : "custom");
                plan.setAiGenerated(true);
                plan.setActive(false);

                long planId = workoutPlanDao.insertPlan(plan);

                // Parse days
                if (planJson.has("days")) {
                    JsonArray daysArray = planJson.getAsJsonArray("days");
                    int dayCount = 0;

                    for (JsonElement dayElement : daysArray) {
                        JsonObject dayJson = dayElement.getAsJsonObject();

                        PlanDay day = new PlanDay();
                        day.setPlanId(planId);
                        day.setDayName(dayJson.has("dayName") ? dayJson.get("dayName").getAsString()
                                : "Day " + (dayCount + 1));
                        day.setDayOrder(dayCount + 1);
                        day.setFocus(dayJson.has("focus") ? dayJson.get("focus").getAsString() : "");
                        day.setRestDay(dayJson.has("isRestDay") && dayJson.get("isRestDay").getAsBoolean());

                        long dayId = workoutPlanDao.insertDay(day);
                        dayCount++;

                        // Parse exercises for this day
                        if (!day.isRestDay() && dayJson.has("exercises")) {
                            JsonArray exercisesArray = dayJson.getAsJsonArray("exercises");
                            int exerciseOrder = 0;

                            for (JsonElement exerciseElement : exercisesArray) {
                                JsonObject exerciseJson = exerciseElement.getAsJsonObject();

                                String exerciseName = exerciseJson.has("name") ? exerciseJson.get("name").getAsString()
                                        : "Unknown Exercise";

                                // Try to find matching exercise in database
                                List<Exercise> allExercises = exerciseDao.getAllExercisesSync();
                                long exerciseId = -1;
                                for (Exercise ex : allExercises) {
                                    if (ex.getName().equalsIgnoreCase(exerciseName) ||
                                            ex.getName().toLowerCase().contains(exerciseName.toLowerCase()) ||
                                            exerciseName.toLowerCase().contains(ex.getName().toLowerCase())) {
                                        exerciseId = ex.getId();
                                        exerciseName = ex.getName();
                                        break;
                                    }
                                }

                                // If not found, create a new exercise
                                if (exerciseId == -1) {
                                    Exercise newExercise = new Exercise();
                                    newExercise.setName(exerciseName);
                                    newExercise.setMuscleGroup("other");
                                    newExercise.setEquipmentType("other");
                                    newExercise.setCustom(true);
                                    exerciseId = exerciseDao.insert(newExercise);
                                }

                                PlanExercise planExercise = new PlanExercise();
                                planExercise.setPlanDayId(dayId);
                                planExercise.setExerciseId(exerciseId);
                                planExercise.setExerciseName(exerciseName);
                                planExercise.setOrderIndex(exerciseOrder++);
                                planExercise.setTargetSets(
                                        exerciseJson.has("sets") ? exerciseJson.get("sets").getAsInt() : 3);
                                planExercise.setTargetReps(
                                        exerciseJson.has("reps") ? exerciseJson.get("reps").getAsString() : "10");
                                planExercise.setRestSeconds(
                                        exerciseJson.has("restSeconds") ? exerciseJson.get("restSeconds").getAsInt()
                                                : 90);

                                workoutPlanDao.insertPlanExercise(planExercise);
                            }
                        }
                    }

                    plan.setDaysPerWeek(dayCount);
                    plan.setId(planId);
                    workoutPlanDao.updatePlan(plan);
                }

                mainHandler.post(() -> callback.onSuccess(planId));

            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Failed to parse plan: " + e.getMessage()));
            }
        });
    }

    public void deleteAllPlans() {
        AppDatabase.databaseWriteExecutor.execute(workoutPlanDao::deleteAllPlans);
    }

    // Callback interfaces
    public interface OnPlanInsertedCallback {
        void onPlanInserted(long planId);
    }

    public interface OnDayInsertedCallback {
        void onDayInserted(long dayId);
    }

    public interface OnExerciseInsertedCallback {
        void onExerciseInserted(long exerciseId);
    }

    public interface OnPlanGeneratedCallback {
        void onSuccess(long planId);

        void onError(String error);
    }
}
