package com.gymmigo.app.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.gymmigo.app.data.model.User;
import com.gymmigo.app.data.model.WorkoutSession;
import com.gymmigo.app.data.repository.UserRepository;
import com.gymmigo.app.data.repository.WorkoutRepository;
import com.gymmigo.app.utils.Constants;
import com.gymmigo.app.utils.DateUtils;

import java.util.List;

/**
 * ViewModel for Dashboard screen.
 * Provides user data, workout stats, and recent workout history.
 */
public class DashboardViewModel extends AndroidViewModel {

    private final UserRepository userRepository;
    private final WorkoutRepository workoutRepository;

    private final LiveData<User> user;
    private final LiveData<List<WorkoutSession>> recentWorkouts;
    private final LiveData<Integer> totalWorkouts;

    private final MutableLiveData<Integer> weeklyWorkoutCount = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> currentStreak = new MutableLiveData<>(0);
    private final MutableLiveData<boolean[]> weeklyProgress = new MutableLiveData<>(new boolean[7]);
    private final MutableLiveData<Float> weeklyVolume = new MutableLiveData<>(0f);

    public DashboardViewModel(Application application) {
        super(application);
        userRepository = new UserRepository(application);
        workoutRepository = new WorkoutRepository(application);

        user = userRepository.getUser();
        recentWorkouts = workoutRepository.getRecentSessions(Constants.RECENT_WORKOUTS_LIMIT);
        totalWorkouts = workoutRepository.getCompletedWorkoutCount();

        loadWeeklyStats();
    }

    public LiveData<User> getUser() {
        return user;
    }

    public LiveData<List<WorkoutSession>> getRecentWorkouts() {
        return recentWorkouts;
    }

    public LiveData<Integer> getTotalWorkouts() {
        return totalWorkouts;
    }

    public LiveData<Integer> getWeeklyWorkoutCount() {
        return weeklyWorkoutCount;
    }

    public LiveData<Integer> getCurrentStreak() {
        return currentStreak;
    }

    public LiveData<boolean[]> getWeeklyProgress() {
        return weeklyProgress;
    }

    public LiveData<Float> getWeeklyVolume() {
        return weeklyVolume;
    }

    public void refreshData() {
        loadWeeklyStats();
    }

    private void loadWeeklyStats() {
        long weekStart = DateUtils.getStartOfWeek();
        long now = System.currentTimeMillis();

        // Get workout count for this week
        workoutRepository.getWorkoutCountInRange(weekStart, now, count -> {
            weeklyWorkoutCount.postValue(count);
        });

        // Get total volume for this week
        workoutRepository.getTotalVolumeInRange(weekStart, now, volume -> {
            weeklyVolume.postValue(volume);
        });

        // Calculate weekly progress (which days had workouts)
        workoutRepository.getSessionsInRangeSync(weekStart, now, sessions -> {
            boolean[] progress = new boolean[7];
            int todayIndex = DateUtils.getCurrentDayOfWeekIndex();

            if (sessions != null) {
                for (WorkoutSession session : sessions) {
                    if (session.isCompleted()) {
                        int dayIndex = getDayIndexFromTimestamp(session.getStartTime(), weekStart);
                        if (dayIndex >= 0 && dayIndex < 7) {
                            progress[dayIndex] = true;
                        }
                    }
                }
            }

            weeklyProgress.postValue(progress);

            // Calculate streak
            calculateStreak(sessions);
        });
    }

    private int getDayIndexFromTimestamp(long timestamp, long weekStart) {
        long diff = timestamp - weekStart;
        return (int) (diff / (24 * 60 * 60 * 1000));
    }

    private void calculateStreak(List<WorkoutSession> sessions) {
        if (sessions == null || sessions.isEmpty()) {
            currentStreak.postValue(0);
            return;
        }

        // Simple streak calculation - count consecutive days with workouts ending today
        int streak = 0;
        long today = DateUtils.getStartOfDay(System.currentTimeMillis());
        long checkDay = today;

        boolean hadWorkoutToday = false;
        for (WorkoutSession session : sessions) {
            if (session.isCompleted()) {
                long sessionDay = DateUtils.getStartOfDay(session.getStartTime());
                if (sessionDay == today) {
                    hadWorkoutToday = true;
                    break;
                }
            }
        }

        if (hadWorkoutToday) {
            streak = 1;
            checkDay = today - (24 * 60 * 60 * 1000);

            // Check previous days
            for (int i = 0; i < 30; i++) { // Max 30 day streak check
                final long checkDayFinal = checkDay;
                boolean foundWorkout = false;

                for (WorkoutSession session : sessions) {
                    if (session.isCompleted()) {
                        long sessionDay = DateUtils.getStartOfDay(session.getStartTime());
                        if (sessionDay == checkDayFinal) {
                            foundWorkout = true;
                            break;
                        }
                    }
                }

                if (foundWorkout) {
                    streak++;
                    checkDay -= 24 * 60 * 60 * 1000;
                } else {
                    break;
                }
            }
        }

        currentStreak.postValue(streak);
    }
}
