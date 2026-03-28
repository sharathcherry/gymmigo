package com.gymmigo.app.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.gymmigo.app.data.model.User;
import com.gymmigo.app.data.model.WorkoutPlan;
import com.gymmigo.app.data.repository.PlanRepository;
import com.gymmigo.app.data.repository.UserRepository;

import java.util.List;

/**
 * ViewModel for Plans screen.
 * Manages workout plans and AI plan generation.
 */
public class PlansViewModel extends AndroidViewModel {

    private final PlanRepository planRepository;
    private final UserRepository userRepository;

    private final LiveData<List<WorkoutPlan>> allPlans;
    private final LiveData<WorkoutPlan> activePlan;

    private final MutableLiveData<Boolean> isGenerating = new MutableLiveData<>(false);
    private final MutableLiveData<Long> generatedPlanId = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public PlansViewModel(Application application) {
        super(application);
        planRepository = new PlanRepository(application);
        userRepository = new UserRepository(application);

        allPlans = planRepository.getAllPlans();
        activePlan = planRepository.getActivePlan();
    }

    public LiveData<List<WorkoutPlan>> getAllPlans() {
        return allPlans;
    }

    public LiveData<WorkoutPlan> getActivePlan() {
        return activePlan;
    }

    public LiveData<Boolean> getIsGenerating() {
        return isGenerating;
    }

    public LiveData<Long> getGeneratedPlanId() {
        return generatedPlanId;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void generateAIPlan() {
        isGenerating.setValue(true);

        userRepository.getUserSync(user -> {
            if (user == null) {
                isGenerating.postValue(false);
                errorMessage.postValue("User profile not found");
                return;
            }

            planRepository.generatePlanWithAI(user, new PlanRepository.OnPlanGeneratedCallback() {
                @Override
                public void onSuccess(long planId) {
                    isGenerating.postValue(false);
                    generatedPlanId.postValue(planId);
                }

                @Override
                public void onError(String error) {
                    isGenerating.postValue(false);
                    errorMessage.postValue(error);
                }
            });
        });
    }

    public void activatePlan(long planId) {
        planRepository.activatePlan(planId);
    }

    public void deletePlan(WorkoutPlan plan) {
        planRepository.deletePlan(plan);
    }

    public void clonePlan(long planId, String newName) {
        planRepository.clonePlan(planId, newName, generatedPlanId::postValue);
    }
}
