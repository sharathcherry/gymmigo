package com.gymmigo.app.viewmodel;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.gymmigo.app.data.model.ExerciseSet;
import com.gymmigo.app.data.model.SessionExercise;
import com.gymmigo.app.data.model.SessionExerciseWithSets;
import com.gymmigo.app.data.model.WorkoutSession;
import com.gymmigo.app.data.model.WorkoutWithExercises;
import com.gymmigo.app.data.repository.WorkoutRepository;

import java.util.List;

/**
 * ViewModel for workout tracking screen.
 * Manages active workout session, exercises, and sets.
 */
public class WorkoutViewModel extends AndroidViewModel {

    private final WorkoutRepository workoutRepository;
    private final Handler timerHandler;
    private Runnable timerRunnable;

    private final MutableLiveData<WorkoutSession> currentSession = new MutableLiveData<>();
    private final MutableLiveData<List<SessionExerciseWithSets>> exercises = new MutableLiveData<>();
    private final MutableLiveData<Long> elapsedTime = new MutableLiveData<>(0L);
    private final MutableLiveData<Float> totalVolume = new MutableLiveData<>(0f);
    private final MutableLiveData<Integer> totalSets = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> isWorkoutActive = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> workoutCompleted = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private long startTime = 0;
    private long currentSessionId = -1;

    public WorkoutViewModel(Application application) {
        super(application);
        workoutRepository = new WorkoutRepository(application);
        timerHandler = new Handler(Looper.getMainLooper());

        checkForActiveSession();
    }

    // Getters
    public LiveData<WorkoutSession> getCurrentSession() {
        return currentSession;
    }

    public LiveData<List<SessionExerciseWithSets>> getExercises() {
        return exercises;
    }

    public LiveData<Long> getElapsedTime() {
        return elapsedTime;
    }

    public LiveData<Float> getTotalVolume() {
        return totalVolume;
    }

    public LiveData<Integer> getTotalSets() {
        return totalSets;
    }

    public LiveData<Boolean> getIsWorkoutActive() {
        return isWorkoutActive;
    }

    public LiveData<Boolean> getWorkoutCompleted() {
        return workoutCompleted;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    private void checkForActiveSession() {
        workoutRepository.getInProgressSessionSync(session -> {
            if (session != null) {
                currentSession.postValue(session);
                currentSessionId = session.getId();
                startTime = session.getStartTime();
                isWorkoutActive.postValue(true);
                // Post to main thread since loadExercises needs main thread for LiveData
                new Handler(Looper.getMainLooper()).post(() -> {
                    startTimer();
                    loadExercisesSync();
                });
            }
        });
    }

    public void startNewWorkout() {
        WorkoutSession session = new WorkoutSession();
        session.setStartTime(System.currentTimeMillis());
        session.setInProgress(true);
        session.setCompleted(false);

        workoutRepository.insertSession(session, sessionId -> {
            currentSessionId = sessionId;
            session.setId(sessionId);
            startTime = session.getStartTime();
            currentSession.postValue(session);
            isWorkoutActive.postValue(true);
            startTimer();
        });
    }

    public void addExercise(long exerciseId, String exerciseName) {
        if (currentSessionId == -1)
            return;

        SessionExercise sessionExercise = new SessionExercise();
        sessionExercise.setSessionId(currentSessionId);
        sessionExercise.setExerciseId(exerciseId);
        sessionExercise.setExerciseName(exerciseName);

        // Get current order
        List<SessionExerciseWithSets> currentExercises = exercises.getValue();
        int order = currentExercises != null ? currentExercises.size() : 0;
        sessionExercise.setOrderIndex(order);

        workoutRepository.insertSessionExercise(sessionExercise, id -> {
            loadExercises();
        });
    }

    public void addSet(long sessionExerciseId, int reps, float weight) {
        ExerciseSet set = new ExerciseSet();
        set.setSessionExerciseId(sessionExerciseId);
        set.setReps(reps);
        set.setWeight(weight);
        set.setCompleted(true);
        set.setCompletedAt(System.currentTimeMillis());

        workoutRepository.insertSet(set, setId -> {
            loadExercises();
            updateStats();
        });
    }

    public void updateSet(ExerciseSet set) {
        workoutRepository.updateSet(set);
        updateStats();
    }

    public void deleteSet(ExerciseSet set) {
        workoutRepository.deleteSet(set);
        loadExercises();
        updateStats();
    }

    public void removeExercise(SessionExercise exercise) {
        workoutRepository.deleteSessionExercise(exercise);
        loadExercises();
        updateStats();
    }

    public void updateWorkoutName(String name) {
        WorkoutSession session = currentSession.getValue();
        if (session != null) {
            session.setName(name);
            workoutRepository.updateSession(session);
            currentSession.postValue(session);
        }
    }

    public void finishWorkout() {
        if (currentSessionId == -1)
            return;

        stopTimer();

        workoutRepository.completeSession(currentSessionId, completedSession -> {
            currentSession.postValue(completedSession);
            isWorkoutActive.postValue(false);
            workoutCompleted.postValue(true);
            currentSessionId = -1;
        });
    }

    public void cancelWorkout() {
        if (currentSessionId == -1)
            return;

        stopTimer();

        WorkoutSession session = currentSession.getValue();
        if (session != null) {
            workoutRepository.deleteSession(session);
        }

        currentSession.postValue(null);
        exercises.postValue(null);
        isWorkoutActive.postValue(false);
        currentSessionId = -1;
        elapsedTime.postValue(0L);
        totalVolume.postValue(0f);
        totalSets.postValue(0);
    }

    private void loadExercises() {
        if (currentSessionId == -1)
            return;

        // Use async query to avoid threading issues
        workoutRepository.getExercisesWithSetsForSessionSync(currentSessionId, exerciseList -> {
            exercises.postValue(exerciseList);
            updateStatsFromList(exerciseList);
        });
    }

    private void loadExercisesSync() {
        loadExercises();
    }

    private void updateStats() {
        List<SessionExerciseWithSets> exerciseList = exercises.getValue();
        updateStatsFromList(exerciseList);
    }

    private void updateStatsFromList(List<SessionExerciseWithSets> exerciseList) {
        if (exerciseList == null)
            return;

        float volume = 0f;
        int sets = 0;

        for (SessionExerciseWithSets exercise : exerciseList) {
            if (exercise.sets != null) {
                for (ExerciseSet set : exercise.sets) {
                    if (set.isCompleted()) {
                        sets++;
                        volume += set.getVolume();
                    }
                }
            }
        }

        totalVolume.postValue(volume);
        totalSets.postValue(sets);
    }

    private void startTimer() {
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                long elapsed = System.currentTimeMillis() - startTime;
                elapsedTime.postValue(elapsed);
                timerHandler.postDelayed(this, 1000);
            }
        };
        timerHandler.post(timerRunnable);
    }

    private void stopTimer() {
        if (timerRunnable != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        stopTimer();
    }
}
