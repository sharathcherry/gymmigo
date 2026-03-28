package com.gymmigo.app.ui.onboarding;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.gymmigo.app.R;
import com.gymmigo.app.utils.Constants;
import com.gymmigo.app.viewmodel.OnboardingViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Equipment fragment - collects equipment access and injury limitations.
 */
public class EquipmentFragment extends Fragment {

    private OnboardingViewModel viewModel;
    private ChipGroup chipGroupAccess;
    private LinearLayout equipmentDetailsContainer;
    private ChipGroup chipGroupEquipment;
    private TextInputEditText etInjuries;
    private MaterialCheckBox cbNoInjuries;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_equipment, container, false);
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
        chipGroupAccess = view.findViewById(R.id.chip_group_access);
        equipmentDetailsContainer = view.findViewById(R.id.equipment_details_container);
        chipGroupEquipment = view.findViewById(R.id.chip_group_equipment);
        etInjuries = view.findViewById(R.id.et_injuries);
        cbNoInjuries = view.findViewById(R.id.cb_no_injuries);
    }

    private void setupListeners() {
        chipGroupAccess.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int checkedId = checkedIds.get(0);
                String access = Constants.EQUIPMENT_FULL_GYM;
                boolean showDetails = true;

                if (checkedId == R.id.chip_full_gym) {
                    access = Constants.EQUIPMENT_FULL_GYM;
                    showDetails = true;
                } else if (checkedId == R.id.chip_home_gym) {
                    access = Constants.EQUIPMENT_HOME_GYM;
                    showDetails = true;
                } else if (checkedId == R.id.chip_minimal) {
                    access = Constants.EQUIPMENT_MINIMAL;
                    showDetails = true;
                } else if (checkedId == R.id.chip_bodyweight) {
                    access = Constants.EQUIPMENT_BODYWEIGHT;
                    showDetails = false;
                }

                viewModel.setEquipmentAccess(access);
                equipmentDetailsContainer.setVisibility(showDetails ? View.VISIBLE : View.GONE);
            }
        });

        // Equipment chips listener
        Chip chipDumbbells = requireView().findViewById(R.id.chip_dumbbells);
        Chip chipBarbells = requireView().findViewById(R.id.chip_barbells);
        Chip chipMachines = requireView().findViewById(R.id.chip_machines);
        Chip chipCables = requireView().findViewById(R.id.chip_cables);
        Chip chipBands = requireView().findViewById(R.id.chip_bands);
        Chip chipPullupBar = requireView().findViewById(R.id.chip_pullup_bar);

        View.OnClickListener equipmentClickListener = v -> updateSelectedEquipment();

        chipDumbbells.setOnClickListener(equipmentClickListener);
        chipBarbells.setOnClickListener(equipmentClickListener);
        chipMachines.setOnClickListener(equipmentClickListener);
        chipCables.setOnClickListener(equipmentClickListener);
        chipBands.setOnClickListener(equipmentClickListener);
        chipPullupBar.setOnClickListener(equipmentClickListener);

        etInjuries.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!cbNoInjuries.isChecked()) {
                    viewModel.setInjuries(s.toString());
                }
            }
        });

        cbNoInjuries.setOnCheckedChangeListener((buttonView, isChecked) -> {
            etInjuries.setEnabled(!isChecked);
            if (isChecked) {
                etInjuries.setText("");
                viewModel.setInjuries("");
            }
        });
    }

    private void updateSelectedEquipment() {
        List<String> equipment = new ArrayList<>();

        Chip chipDumbbells = requireView().findViewById(R.id.chip_dumbbells);
        Chip chipBarbells = requireView().findViewById(R.id.chip_barbells);
        Chip chipMachines = requireView().findViewById(R.id.chip_machines);
        Chip chipCables = requireView().findViewById(R.id.chip_cables);
        Chip chipBands = requireView().findViewById(R.id.chip_bands);
        Chip chipPullupBar = requireView().findViewById(R.id.chip_pullup_bar);

        if (chipDumbbells.isChecked())
            equipment.add(Constants.TYPE_DUMBBELL);
        if (chipBarbells.isChecked())
            equipment.add(Constants.TYPE_BARBELL);
        if (chipMachines.isChecked())
            equipment.add(Constants.TYPE_MACHINE);
        if (chipCables.isChecked())
            equipment.add(Constants.TYPE_CABLE);
        if (chipBands.isChecked())
            equipment.add(Constants.TYPE_RESISTANCE_BANDS);
        if (chipPullupBar.isChecked())
            equipment.add("pull_up_bar");

        viewModel.setEquipmentList(equipment);
    }

    private void observeViewModel() {
        viewModel.getEquipmentAccess().observe(getViewLifecycleOwner(), access -> {
            if (access != null) {
                switch (access) {
                    case Constants.EQUIPMENT_FULL_GYM:
                        chipGroupAccess.check(R.id.chip_full_gym);
                        break;
                    case Constants.EQUIPMENT_HOME_GYM:
                        chipGroupAccess.check(R.id.chip_home_gym);
                        break;
                    case Constants.EQUIPMENT_MINIMAL:
                        chipGroupAccess.check(R.id.chip_minimal);
                        break;
                    case Constants.EQUIPMENT_BODYWEIGHT:
                        chipGroupAccess.check(R.id.chip_bodyweight);
                        break;
                }
            }
        });
    }
}
