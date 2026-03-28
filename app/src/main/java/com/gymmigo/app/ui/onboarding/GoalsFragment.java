package com.gymmigo.app.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.slider.Slider;
import com.gymmigo.app.R;
import com.gymmigo.app.utils.Constants;
import com.gymmigo.app.viewmodel.OnboardingViewModel;

/**
 * Goals fragment - collects fitness goals, experience level, workout days.
 */
public class GoalsFragment extends Fragment {

    private OnboardingViewModel viewModel;
    private ChipGroup chipGroupGoals;
    private MaterialCardView cardBeginner;
    private MaterialCardView cardIntermediate;
    private MaterialCardView cardAdvanced;
    private Slider sliderDays;
    private TextView txtDaysValue;

    private String selectedLevel = Constants.LEVEL_BEGINNER;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_goals, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        initViews(view);
        setupListeners();
        observeViewModel();
        updateDaysText((int) sliderDays.getValue());
    }

    private void initViews(View view) {
        chipGroupGoals = view.findViewById(R.id.chip_group_goals);
        cardBeginner = view.findViewById(R.id.card_beginner);
        cardIntermediate = view.findViewById(R.id.card_intermediate);
        cardAdvanced = view.findViewById(R.id.card_advanced);
        sliderDays = view.findViewById(R.id.slider_days);
        txtDaysValue = view.findViewById(R.id.txt_days_value);
    }

    private void setupListeners() {
        chipGroupGoals.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int checkedId = checkedIds.get(0);
                if (checkedId == R.id.chip_muscle_gain) {
                    viewModel.setFitnessGoal(Constants.GOAL_MUSCLE_GAIN);
                } else if (checkedId == R.id.chip_fat_loss) {
                    viewModel.setFitnessGoal(Constants.GOAL_FAT_LOSS);
                } else if (checkedId == R.id.chip_strength) {
                    viewModel.setFitnessGoal(Constants.GOAL_STRENGTH);
                } else if (checkedId == R.id.chip_endurance) {
                    viewModel.setFitnessGoal(Constants.GOAL_ENDURANCE);
                } else if (checkedId == R.id.chip_general) {
                    viewModel.setFitnessGoal(Constants.GOAL_GENERAL_FITNESS);
                }
            }
        });

        View.OnClickListener levelClickListener = v -> {
            int id = v.getId();
            if (id == R.id.card_beginner) {
                selectLevel(Constants.LEVEL_BEGINNER);
            } else if (id == R.id.card_intermediate) {
                selectLevel(Constants.LEVEL_INTERMEDIATE);
            } else if (id == R.id.card_advanced) {
                selectLevel(Constants.LEVEL_ADVANCED);
            }
        };

        cardBeginner.setOnClickListener(levelClickListener);
        cardIntermediate.setOnClickListener(levelClickListener);
        cardAdvanced.setOnClickListener(levelClickListener);

        sliderDays.addOnChangeListener((slider, value, fromUser) -> {
            int days = (int) value;
            viewModel.setWorkoutDays(days);
            updateDaysText(days);
        });
    }

    private void selectLevel(String level) {
        selectedLevel = level;
        viewModel.setExperienceLevel(level);
        updateLevelCards();
    }

    private void updateLevelCards() {
        int selectedColor = getResources().getColor(R.color.primary, null);
        int defaultColor = getResources().getColor(R.color.outline_light, null);

        cardBeginner.setStrokeColor(selectedLevel.equals(Constants.LEVEL_BEGINNER) ? selectedColor : defaultColor);
        cardIntermediate
                .setStrokeColor(selectedLevel.equals(Constants.LEVEL_INTERMEDIATE) ? selectedColor : defaultColor);
        cardAdvanced.setStrokeColor(selectedLevel.equals(Constants.LEVEL_ADVANCED) ? selectedColor : defaultColor);
    }

    private void updateDaysText(int days) {
        txtDaysValue.setText(getString(R.string.days_per_week, days));
    }

    private void observeViewModel() {
        viewModel.getFitnessGoal().observe(getViewLifecycleOwner(), goal -> {
            if (goal != null) {
                switch (goal) {
                    case Constants.GOAL_MUSCLE_GAIN:
                        chipGroupGoals.check(R.id.chip_muscle_gain);
                        break;
                    case Constants.GOAL_FAT_LOSS:
                        chipGroupGoals.check(R.id.chip_fat_loss);
                        break;
                    case Constants.GOAL_STRENGTH:
                        chipGroupGoals.check(R.id.chip_strength);
                        break;
                    case Constants.GOAL_ENDURANCE:
                        chipGroupGoals.check(R.id.chip_endurance);
                        break;
                    case Constants.GOAL_GENERAL_FITNESS:
                        chipGroupGoals.check(R.id.chip_general);
                        break;
                }
            }
        });

        viewModel.getExperienceLevel().observe(getViewLifecycleOwner(), level -> {
            if (level != null) {
                selectedLevel = level;
                updateLevelCards();
            }
        });

        viewModel.getWorkoutDays().observe(getViewLifecycleOwner(), days -> {
            if (days != null) {
                sliderDays.setValue(days);
                updateDaysText(days);
            }
        });
    }
}
