package com.gymmigo.app.ui.onboarding;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.gymmigo.app.R;
import com.gymmigo.app.utils.Constants;
import com.gymmigo.app.utils.ValidationUtils;
import com.gymmigo.app.viewmodel.OnboardingViewModel;

/**
 * Profile fragment - collects age, height, weight, gender.
 */
public class ProfileFragment extends Fragment {

    private OnboardingViewModel viewModel;
    private TextInputEditText etAge;
    private TextInputEditText etHeight;
    private TextInputEditText etWeight;
    private ChipGroup chipGroupGender;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);

        initViews(view);
        setupListeners();
        observeViewModel();
    }

    private void initViews(View view) {
        etAge = view.findViewById(R.id.et_age);
        etHeight = view.findViewById(R.id.et_height);
        etWeight = view.findViewById(R.id.et_weight);
        chipGroupGender = view.findViewById(R.id.chip_group_gender);
    }

    private void setupListeners() {
        etAge.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString();
                if (ValidationUtils.isValidAge(text)) {
                    viewModel.setAge(Integer.parseInt(text));
                }
            }
        });

        etHeight.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString();
                if (ValidationUtils.isValidHeight(text)) {
                    viewModel.setHeight(Float.parseFloat(text));
                }
            }
        });

        etWeight.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString();
                if (ValidationUtils.isValidWeight(text)) {
                    viewModel.setWeight(Float.parseFloat(text));
                }
            }
        });

        chipGroupGender.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int checkedId = checkedIds.get(0);
                if (checkedId == R.id.chip_male) {
                    viewModel.setGender(Constants.GENDER_MALE);
                } else if (checkedId == R.id.chip_female) {
                    viewModel.setGender(Constants.GENDER_FEMALE);
                } else if (checkedId == R.id.chip_other) {
                    viewModel.setGender(Constants.GENDER_OTHER);
                } else if (checkedId == R.id.chip_prefer_not) {
                    viewModel.setGender(Constants.GENDER_PREFER_NOT);
                }
            }
        });
    }

    private void observeViewModel() {
        viewModel.getAge().observe(getViewLifecycleOwner(), age -> {
            if (age != null && etAge.getText() != null) {
                String current = etAge.getText().toString();
                if (!current.equals(String.valueOf(age))) {
                    etAge.setText(String.valueOf(age));
                }
            }
        });

        viewModel.getGender().observe(getViewLifecycleOwner(), gender -> {
            if (gender != null) {
                switch (gender) {
                    case Constants.GENDER_MALE:
                        chipGroupGender.check(R.id.chip_male);
                        break;
                    case Constants.GENDER_FEMALE:
                        chipGroupGender.check(R.id.chip_female);
                        break;
                    case Constants.GENDER_OTHER:
                        chipGroupGender.check(R.id.chip_other);
                        break;
                    case Constants.GENDER_PREFER_NOT:
                        chipGroupGender.check(R.id.chip_prefer_not);
                        break;
                }
            }
        });
    }
}
