package com.gymmigo.app.ui.plans;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.gymmigo.app.R;
import com.gymmigo.app.utils.PreferenceManager;
import com.gymmigo.app.viewmodel.PlansViewModel;

/**
 * Fragment for AI-generated workout plan.
 */
public class GeneratePlanFragment extends Fragment {

    private PlansViewModel viewModel;
    private PreferenceManager preferenceManager;

    private ProgressBar progressBar;
    private MaterialButton btnGenerate;
    private TextView txtStatus;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_generate_plan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(PlansViewModel.class);
        preferenceManager = new PreferenceManager(requireContext());

        initViews(view);
        setupListeners();
        observeViewModel();
    }

    private void initViews(View view) {
        progressBar = view.findViewById(R.id.progress_bar);
        btnGenerate = view.findViewById(R.id.btn_generate);
        txtStatus = view.findViewById(R.id.txt_status);
    }

    private void setupListeners() {
        btnGenerate.setOnClickListener(v -> {
            if (!preferenceManager.hasApiKey()) {
                showApiKeyRequiredDialog();
            } else {
                startGeneration();
            }
        });
    }

    private void observeViewModel() {
        viewModel.getIsGenerating().observe(getViewLifecycleOwner(), isGenerating -> {
            if (isGenerating != null && isGenerating) {
                progressBar.setVisibility(View.VISIBLE);
                btnGenerate.setEnabled(false);
                if (txtStatus != null) {
                    txtStatus.setVisibility(View.VISIBLE);
                    txtStatus.setText(R.string.generating_plan);
                }
            } else {
                progressBar.setVisibility(View.GONE);
                btnGenerate.setEnabled(true);
                if (txtStatus != null) {
                    txtStatus.setVisibility(View.GONE);
                }
            }
        });

        viewModel.getGeneratedPlanId().observe(getViewLifecycleOwner(), planId -> {
            if (planId != null && planId > 0) {
                Toast.makeText(requireContext(), R.string.success, Toast.LENGTH_SHORT).show();
                // Navigate back to plans list
                Navigation.findNavController(requireView()).popBackStack();
            }
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showApiKeyRequiredDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.api_key_required)
                .setMessage(R.string.enter_api_key)
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    // Navigate to settings
                    Navigation.findNavController(requireView()).navigate(R.id.nav_settings);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void startGeneration() {
        viewModel.generateAIPlan();
    }
}
