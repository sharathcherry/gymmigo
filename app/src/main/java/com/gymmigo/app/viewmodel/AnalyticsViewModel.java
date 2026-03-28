package com.gymmigo.app.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.gymmigo.app.data.model.WorkoutSession;
import com.gymmigo.app.data.repository.WorkoutRepository;
import com.gymmigo.app.utils.Constants;
import com.gymmigo.app.utils.DateUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ViewModel for Analytics screen.
 * Provides workout statistics and chart data.
 */
public class AnalyticsViewModel extends AndroidViewModel {

    public static final int PERIOD_WEEK = 0;
    public static final int PERIOD_MONTH = 1;
    public static final int PERIOD_YEAR = 2;

    private final WorkoutRepository workoutRepository;

    private final MutableLiveData<Integer> selectedPeriod = new MutableLiveData<>(PERIOD_WEEK);
    private final MutableLiveData<Integer> totalWorkouts = new MutableLiveData<>(0);
    private final MutableLiveData<Float> totalVolume = new MutableLiveData<>(0f);
    private final MutableLiveData<List<Float>> volumeData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Integer>> frequencyData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Map<String, Integer>> muscleDistribution = new MutableLiveData<>(new HashMap<>());
    private final MutableLiveData<Boolean> hasData = new MutableLiveData<>(false);

    public AnalyticsViewModel(Application application) {
        super(application);
        workoutRepository = new WorkoutRepository(application);

        loadData();
    }

    public LiveData<Integer> getSelectedPeriod() {
        return selectedPeriod;
    }

    public LiveData<Integer> getTotalWorkouts() {
        return totalWorkouts;
    }

    public LiveData<Float> getTotalVolume() {
        return totalVolume;
    }

    public LiveData<List<Float>> getVolumeData() {
        return volumeData;
    }

    public LiveData<List<Integer>> getFrequencyData() {
        return frequencyData;
    }

    public LiveData<Map<String, Integer>> getMuscleDistribution() {
        return muscleDistribution;
    }

    public LiveData<Boolean> getHasData() {
        return hasData;
    }

    public void setSelectedPeriod(int period) {
        selectedPeriod.setValue(period);
        loadData();
    }

    private void loadData() {
        Integer period = selectedPeriod.getValue();
        if (period == null)
            period = PERIOD_WEEK;

        long endDate = System.currentTimeMillis();
        long startDate;
        int dataPoints;

        switch (period) {
            case PERIOD_MONTH:
                startDate = DateUtils.getDaysAgo(30);
                dataPoints = 30;
                break;
            case PERIOD_YEAR:
                startDate = DateUtils.getDaysAgo(365);
                dataPoints = 12;
                break;
            case PERIOD_WEEK:
            default:
                startDate = DateUtils.getDaysAgo(7);
                dataPoints = 7;
                break;
        }

        // Load workout count
        workoutRepository.getWorkoutCountInRange(startDate, endDate, count -> {
            totalWorkouts.postValue(count);
            hasData.postValue(count > 0);
        });

        // Load total volume
        workoutRepository.getTotalVolumeInRange(startDate, endDate, volume -> {
            totalVolume.postValue(volume);
        });

        // Load sessions for charts
        workoutRepository.getSessionsInRangeSync(startDate, endDate, sessions -> {
            processVolumeData(sessions, dataPoints, startDate);
            processFrequencyData(sessions, dataPoints, startDate);
            processMuscleData(sessions);
        });
    }

    private void processVolumeData(List<WorkoutSession> sessions, int dataPoints, long startDate) {
        List<Float> volumes = new ArrayList<>();
        long dayMs = 24 * 60 * 60 * 1000;

        for (int i = 0; i < dataPoints; i++) {
            long dayStart = startDate + (i * dayMs);
            long dayEnd = dayStart + dayMs;
            float dayVolume = 0f;

            if (sessions != null) {
                for (WorkoutSession session : sessions) {
                    if (session.getStartTime() >= dayStart && session.getStartTime() < dayEnd) {
                        dayVolume += session.getTotalVolume();
                    }
                }
            }

            volumes.add(dayVolume);
        }

        volumeData.postValue(volumes);
    }

    private void processFrequencyData(List<WorkoutSession> sessions, int dataPoints, long startDate) {
        List<Integer> frequency = new ArrayList<>();
        long dayMs = 24 * 60 * 60 * 1000;

        for (int i = 0; i < dataPoints; i++) {
            long dayStart = startDate + (i * dayMs);
            long dayEnd = dayStart + dayMs;
            int dayCount = 0;

            if (sessions != null) {
                for (WorkoutSession session : sessions) {
                    if (session.isCompleted() &&
                            session.getStartTime() >= dayStart &&
                            session.getStartTime() < dayEnd) {
                        dayCount++;
                    }
                }
            }

            frequency.add(dayCount);
        }

        frequencyData.postValue(frequency);
    }

    private void processMuscleData(List<WorkoutSession> sessions) {
        Map<String, Integer> distribution = new HashMap<>();
        distribution.put(Constants.MUSCLE_CHEST, 0);
        distribution.put(Constants.MUSCLE_BACK, 0);
        distribution.put(Constants.MUSCLE_SHOULDERS, 0);
        distribution.put(Constants.MUSCLE_BICEPS, 0);
        distribution.put(Constants.MUSCLE_TRICEPS, 0);
        distribution.put(Constants.MUSCLE_LEGS, 0);
        distribution.put(Constants.MUSCLE_CORE, 0);

        // For now, distribute evenly based on session focus
        // In a real app, this would analyze exercises in each session
        if (sessions != null) {
            for (WorkoutSession session : sessions) {
                String focus = session.getFocus();
                if (focus != null && distribution.containsKey(focus)) {
                    distribution.put(focus, distribution.get(focus) + 1);
                }
            }
        }

        muscleDistribution.postValue(distribution);
    }

    public void refreshData() {
        loadData();
    }
}
