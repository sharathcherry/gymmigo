package com.gymmigo.app.ui.workout;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.gymmigo.app.R;
import com.gymmigo.app.viewmodel.WorkoutViewModel;

import java.util.Locale;

/**
 * Fragment for tracking an active workout session.
 */
public class WorkoutFragment extends Fragment {

    private WorkoutViewModel viewModel;

    private TextView txtWorkoutName;
    private TextView txtDuration;
    private TextView txtVolume;
    private TextView txtSetsCount;
    private RecyclerView recyclerExercises;
    private LinearLayout emptyState;
    private MaterialButton btnAddExercise;
    private MaterialButton btnCancel;
    private MaterialButton btnFinish;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_workout, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(WorkoutViewModel.class);

        initViews(view);
        setupClickListeners();
        observeViewModel();

        // Start new workout if none active
        Boolean isActive = viewModel.getIsWorkoutActive().getValue();
        if (isActive == null || !isActive) {
            viewModel.startNewWorkout();
        }
    }

    private void initViews(View view) {
        txtWorkoutName = view.findViewById(R.id.txt_workout_name);
        txtDuration = view.findViewById(R.id.txt_duration);
        txtVolume = view.findViewById(R.id.txt_volume);
        txtSetsCount = view.findViewById(R.id.txt_sets_count);
        recyclerExercises = view.findViewById(R.id.recycler_exercises);
        emptyState = view.findViewById(R.id.empty_state);
        btnAddExercise = view.findViewById(R.id.btn_add_exercise);
        btnCancel = view.findViewById(R.id.btn_cancel);
        btnFinish = view.findViewById(R.id.btn_finish);

        recyclerExercises.setLayoutManager(new LinearLayoutManager(requireContext()));
    }

    private void setupClickListeners() {
        View btnEditName = requireView().findViewById(R.id.btn_edit_name);
        btnEditName.setOnClickListener(v -> showEditNameDialog());

        btnAddExercise.setOnClickListener(v -> showExercisePickerDialog());

        btnCancel.setOnClickListener(v -> showCancelConfirmDialog());

        btnFinish.setOnClickListener(v -> showFinishConfirmDialog());
    }

    private void observeViewModel() {
        viewModel.getCurrentSession().observe(getViewLifecycleOwner(), session -> {
            if (session != null) {
                String name = session.getName();
                txtWorkoutName.setText(name != null && !name.isEmpty() ? name : getString(R.string.workout));
            }
        });

        viewModel.getElapsedTime().observe(getViewLifecycleOwner(), elapsed -> {
            if (elapsed != null) {
                long seconds = elapsed / 1000;
                long minutes = seconds / 60;
                long hours = minutes / 60;

                if (hours > 0) {
                    txtDuration.setText(String.format(Locale.getDefault(),
                            "%d:%02d:%02d", hours, minutes % 60, seconds % 60));
                } else {
                    txtDuration.setText(String.format(Locale.getDefault(),
                            "%02d:%02d", minutes, seconds % 60));
                }
            }
        });

        viewModel.getTotalVolume().observe(getViewLifecycleOwner(), volume -> {
            if (volume != null) {
                txtVolume.setText(String.format(Locale.getDefault(), "%.0f kg", volume));
            }
        });

        viewModel.getTotalSets().observe(getViewLifecycleOwner(), sets -> {
            if (sets != null) {
                txtSetsCount.setText(String.valueOf(sets));
            }
        });

        viewModel.getExercises().observe(getViewLifecycleOwner(), exercises -> {
            if (exercises != null && !exercises.isEmpty()) {
                recyclerExercises.setVisibility(View.VISIBLE);
                emptyState.setVisibility(View.GONE);
            } else {
                recyclerExercises.setVisibility(View.GONE);
                emptyState.setVisibility(View.VISIBLE);
            }
        });

        viewModel.getWorkoutCompleted().observe(getViewLifecycleOwner(), completed -> {
            if (completed) {
                requireActivity().onBackPressed();
            }
        });
    }

    private void showEditNameDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_edit_text, null);
        TextInputEditText editText = dialogView.findViewById(R.id.edit_text);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.workout_name)
                .setView(dialogView)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    String name = editText.getText() != null ? editText.getText().toString() : "";
                    viewModel.updateWorkoutName(name);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showExercisePickerDialog() {
        // For simplicity, showing a basic dialog
        // In production, this would open a full exercise picker fragment
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.add_exercise)
                .setMessage("Exercise picker will be shown here. Tap OK to add a sample exercise.")
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    viewModel.addExercise(1, "Bench Press");
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showCancelConfirmDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.cancel_workout)
                .setMessage(R.string.cancel_workout_message)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    viewModel.cancelWorkout();
                    requireActivity().onBackPressed();
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void showFinishConfirmDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.finish_workout)
                .setMessage(R.string.finish_workout_message)
                .setPositiveButton(R.string.finish, (dialog, which) -> {
                    viewModel.finishWorkout();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
