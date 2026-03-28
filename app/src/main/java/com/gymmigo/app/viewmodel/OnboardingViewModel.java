package com.gymmigo.app.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.gymmigo.app.data.model.User;
import com.gymmigo.app.data.repository.UserRepository;
import com.gymmigo.app.utils.Constants;
import com.gymmigo.app.utils.PreferenceManager;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for onboarding flow.
 * Manages user profile data collection and persistence.
 */
public class OnboardingViewModel extends AndroidViewModel {

    private final UserRepository userRepository;
    private final PreferenceManager preferenceManager;

    // User profile data
    private final MutableLiveData<Integer> age = new MutableLiveData<>();
    private final MutableLiveData<Float> height = new MutableLiveData<>();
    private final MutableLiveData<Float> weight = new MutableLiveData<>();
    private final MutableLiveData<String> gender = new MutableLiveData<>(Constants.GENDER_MALE);
    private final MutableLiveData<String> fitnessGoal = new MutableLiveData<>(Constants.GOAL_MUSCLE_GAIN);
    private final MutableLiveData<String> experienceLevel = new MutableLiveData<>(Constants.LEVEL_BEGINNER);
    private final MutableLiveData<Integer> workoutDays = new MutableLiveData<>(4);
    private final MutableLiveData<String> equipmentAccess = new MutableLiveData<>(Constants.EQUIPMENT_FULL_GYM);
    private final MutableLiveData<List<String>> selectedEquipment = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> injuries = new MutableLiveData<>("");

    // State
    private final MutableLiveData<Integer> currentPage = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> onboardingComplete = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public OnboardingViewModel(Application application) {
        super(application);
        userRepository = new UserRepository(application);
        preferenceManager = new PreferenceManager(application);
    }

    // Getters for LiveData
    public LiveData<Integer> getAge() {
        return age;
    }

    public LiveData<Float> getHeight() {
        return height;
    }

    public LiveData<Float> getWeight() {
        return weight;
    }

    public LiveData<String> getGender() {
        return gender;
    }

    public LiveData<String> getFitnessGoal() {
        return fitnessGoal;
    }

    public LiveData<String> getExperienceLevel() {
        return experienceLevel;
    }

    public LiveData<Integer> getWorkoutDays() {
        return workoutDays;
    }

    public LiveData<String> getEquipmentAccess() {
        return equipmentAccess;
    }

    public LiveData<List<String>> getSelectedEquipment() {
        return selectedEquipment;
    }

    public LiveData<String> getInjuries() {
        return injuries;
    }

    public LiveData<Integer> getCurrentPage() {
        return currentPage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Boolean> getOnboardingComplete() {
        return onboardingComplete;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    // Setters
    public void setAge(int value) {
        age.setValue(value);
    }

    public void setHeight(float value) {
        height.setValue(value);
    }

    public void setWeight(float value) {
        weight.setValue(value);
    }

    public void setGender(String value) {
        gender.setValue(value);
    }

    public void setFitnessGoal(String value) {
        fitnessGoal.setValue(value);
    }

    public void setExperienceLevel(String value) {
        experienceLevel.setValue(value);
    }

    public void setWorkoutDays(int value) {
        workoutDays.setValue(value);
    }

    public void setEquipmentAccess(String value) {
        equipmentAccess.setValue(value);
    }

    public void setInjuries(String value) {
        injuries.setValue(value);
    }

    public void setCurrentPage(int page) {
        currentPage.setValue(page);
    }

    public void addEquipment(String equipment) {
        List<String> current = selectedEquipment.getValue();
        if (current == null) {
            current = new ArrayList<>();
        }
        if (!current.contains(equipment)) {
            current.add(equipment);
            selectedEquipment.setValue(current);
        }
    }

    public void removeEquipment(String equipment) {
        List<String> current = selectedEquipment.getValue();
        if (current != null) {
            current.remove(equipment);
            selectedEquipment.setValue(current);
        }
    }

    public void setEquipmentList(List<String> equipment) {
        selectedEquipment.setValue(equipment);
    }

    /**
     * Validate current page data before proceeding.
     */
    public boolean validateCurrentPage() {
        Integer page = currentPage.getValue();
        if (page == null)
            return true;

        switch (page) {
            case 0: // Welcome
                return true;
            case 1: // Profile
                Integer ageVal = age.getValue();
                Float heightVal = height.getValue();
                Float weightVal = weight.getValue();
                return ageVal != null && ageVal > 0 &&
                        heightVal != null && heightVal > 0 &&
                        weightVal != null && weightVal > 0;
            case 2: // Goals
                return fitnessGoal.getValue() != null &&
                        experienceLevel.getValue() != null &&
                        workoutDays.getValue() != null;
            case 3: // Equipment
                return equipmentAccess.getValue() != null;
            default:
                return true;
        }
    }

    /**
     * Save user profile and complete onboarding.
     */
    public void completeOnboarding() {
        isLoading.setValue(true);

        User user = new User();

        if (age.getValue() != null)
            user.setAge(age.getValue());
        if (height.getValue() != null)
            user.setHeight(height.getValue());
        if (weight.getValue() != null)
            user.setWeight(weight.getValue());
        if (gender.getValue() != null)
            user.setGender(gender.getValue());
        if (fitnessGoal.getValue() != null)
            user.setFitnessGoal(fitnessGoal.getValue());
        if (experienceLevel.getValue() != null)
            user.setExperienceLevel(experienceLevel.getValue());
        if (workoutDays.getValue() != null)
            user.setWorkoutDaysPerWeek(workoutDays.getValue());
        if (equipmentAccess.getValue() != null)
            user.setEquipmentAccess(equipmentAccess.getValue());
        if (injuries.getValue() != null)
            user.setInjuries(injuries.getValue());

        // Convert equipment list to JSON string
        List<String> equipment = selectedEquipment.getValue();
        if (equipment != null && !equipment.isEmpty()) {
            user.setAvailableEquipment(String.join(",", equipment));
        }

        user.setOnboardingCompleted(true);

        userRepository.insertAsync(user, userId -> {
            preferenceManager.setUserId(userId);
            preferenceManager.setOnboardingCompleted(true);
            isLoading.postValue(false);
            onboardingComplete.postValue(true);
        });
    }

    public static final int TOTAL_PAGES = 4;
}
