package com.gymmigo.app.ui.plans;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.gymmigo.app.R;
import com.gymmigo.app.viewmodel.PlansViewModel;

/**
 * Fragment for managing workout plans.
 */
public class PlansFragment extends Fragment {

    private PlansViewModel viewModel;

    private MaterialCardView cardActivePlan;
    private TextView txtActivePlanName;
    private TextView txtTodayWorkout;
    private MaterialButton btnGenerateAi;
    private MaterialButton btnCreateManual;
    private RecyclerView recyclerPlans;
    private LinearLayout emptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_plans, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(PlansViewModel.class);

        initViews(view);
        setupClickListeners();
        observeViewModel();
    }

    private void initViews(View view) {
        cardActivePlan = view.findViewById(R.id.card_active_plan);
        txtActivePlanName = view.findViewById(R.id.txt_active_plan_name);
        txtTodayWorkout = view.findViewById(R.id.txt_today_workout);
        btnGenerateAi = view.findViewById(R.id.btn_generate_ai);
        btnCreateManual = view.findViewById(R.id.btn_create_manual);
        recyclerPlans = view.findViewById(R.id.recycler_plans);
        emptyState = view.findViewById(R.id.empty_state);

        recyclerPlans.setLayoutManager(new LinearLayoutManager(requireContext()));
    }

    private void setupClickListeners() {
        btnGenerateAi.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_plans_to_generate);
        });

        btnCreateManual.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_plans_to_create);
        });
    }

    private void observeViewModel() {
        viewModel.getActivePlan().observe(getViewLifecycleOwner(), plan -> {
            if (plan != null) {
                cardActivePlan.setVisibility(View.VISIBLE);
                txtActivePlanName.setText(plan.getName());
                txtTodayWorkout.setText("Today: " + (plan.getSplitType() != null ? plan.getSplitType() : "Custom"));
            } else {
                cardActivePlan.setVisibility(View.GONE);
            }
        });

        viewModel.getAllPlans().observe(getViewLifecycleOwner(), plans -> {
            if (plans != null && !plans.isEmpty()) {
                recyclerPlans.setVisibility(View.VISIBLE);
                emptyState.setVisibility(View.GONE);
            } else {
                recyclerPlans.setVisibility(View.GONE);
                emptyState.setVisibility(View.VISIBLE);
            }
        });
    }
}
