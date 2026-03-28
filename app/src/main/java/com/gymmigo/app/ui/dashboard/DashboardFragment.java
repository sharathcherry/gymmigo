package com.gymmigo.app.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.gymmigo.app.R;
import com.gymmigo.app.utils.Constants;
import com.gymmigo.app.viewmodel.DashboardViewModel;

/**
 * Dashboard fragment showing workout summary and quick actions.
 */
public class DashboardFragment extends Fragment {

    private DashboardViewModel viewModel;

    private TextView txtUserName;
    private TextView txtStreakValue;
    private TextView txtWeeklyCount;
    private LinearLayout weeklyDotsContainer;
    private RecyclerView recyclerRecentWorkouts;
    private LinearLayout emptyState;
    private MaterialCardView cardQuickStart;
    private MaterialButton btnStartWorkout;
    private MaterialButton btnViewHistory;

    private RecentWorkoutsAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        initViews(view);
        setupRecyclerView();
        setupClickListeners();
        setupWeeklyDots();
        observeViewModel();
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.refreshData();
    }

    private void initViews(View view) {
        txtUserName = view.findViewById(R.id.txt_user_name);
        txtStreakValue = view.findViewById(R.id.txt_streak_value);
        txtWeeklyCount = view.findViewById(R.id.txt_weekly_count);
        weeklyDotsContainer = view.findViewById(R.id.weekly_dots_container);
        recyclerRecentWorkouts = view.findViewById(R.id.recycler_recent_workouts);
        emptyState = view.findViewById(R.id.empty_state);
        cardQuickStart = view.findViewById(R.id.card_quick_start);
        btnStartWorkout = view.findViewById(R.id.btn_start_workout);
        btnViewHistory = view.findViewById(R.id.btn_view_history);
    }

    private void setupRecyclerView() {
        adapter = new RecentWorkoutsAdapter();
        recyclerRecentWorkouts.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerRecentWorkouts.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnStartWorkout.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.nav_workout);
        });

        cardQuickStart.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.nav_workout);
        });

        btnViewHistory.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.nav_workout);
        });
    }

    private void setupWeeklyDots() {
        weeklyDotsContainer.removeAllViews();

        for (int i = 0; i < 7; i++) {
            LinearLayout dayContainer = new LinearLayout(requireContext());
            dayContainer.setOrientation(LinearLayout.VERTICAL);
            dayContainer.setGravity(android.view.Gravity.CENTER);

            LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            dayContainer.setLayoutParams(containerParams);

            // Day label
            TextView dayLabel = new TextView(requireContext());
            dayLabel.setText(Constants.DAYS_OF_WEEK[i].substring(0, 1));
            dayLabel.setTextSize(12);
            dayLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface_variant_light));
            dayLabel.setGravity(android.view.Gravity.CENTER);
            dayContainer.addView(dayLabel);

            // Dot
            View dot = new View(requireContext());
            int dotSize = getResources().getDimensionPixelSize(R.dimen.spacing_md);
            LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dotSize, dotSize);
            dotParams.topMargin = getResources().getDimensionPixelSize(R.dimen.spacing_xs);
            dot.setLayoutParams(dotParams);
            dot.setBackgroundResource(R.drawable.indicator_dot);
            dot.setTag("dot_" + i);
            dayContainer.addView(dot);

            weeklyDotsContainer.addView(dayContainer);
        }
    }

    private void updateWeeklyDots(boolean[] progress) {
        for (int i = 0; i < 7; i++) {
            View dot = weeklyDotsContainer.findViewWithTag("dot_" + i);
            if (dot != null) {
                int color = progress[i] ? R.color.primary : R.color.outline_light;
                dot.getBackground().setTint(ContextCompat.getColor(requireContext(), color));
            }
        }
    }

    private void observeViewModel() {
        viewModel.getUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                String greeting = "Ready to train today?";
                txtUserName.setText(greeting);
            }
        });

        viewModel.getCurrentStreak().observe(getViewLifecycleOwner(), streak -> {
            txtStreakValue.setText(String.valueOf(streak != null ? streak : 0));
        });

        viewModel.getWeeklyWorkoutCount().observe(getViewLifecycleOwner(), count -> {
            txtWeeklyCount.setText(String.valueOf(count != null ? count : 0));
        });

        viewModel.getWeeklyProgress().observe(getViewLifecycleOwner(), this::updateWeeklyDots);

        viewModel.getRecentWorkouts().observe(getViewLifecycleOwner(), workouts -> {
            if (workouts != null && !workouts.isEmpty()) {
                adapter.submitList(workouts);
                recyclerRecentWorkouts.setVisibility(View.VISIBLE);
                emptyState.setVisibility(View.GONE);
            } else {
                recyclerRecentWorkouts.setVisibility(View.GONE);
                emptyState.setVisibility(View.VISIBLE);
            }
        });
    }
}
