package com.gymmigo.app.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.gymmigo.app.R;
import com.gymmigo.app.utils.Constants;
import com.gymmigo.app.utils.PreferenceManager;
import com.gymmigo.app.utils.ThemeManager;
import com.gymmigo.app.viewmodel.SettingsViewModel;

/**
 * Fragment for app settings.
 */
public class SettingsFragment extends Fragment {

    private SettingsViewModel viewModel;
    private PreferenceManager preferenceManager;
    private ThemeManager themeManager;

    private TextView txtThemeValue;
    private TextView txtAccentValue;
    private TextView txtApiKeyStatus;
    private TextView txtUnitsValue;
    private View accentPreview;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(SettingsViewModel.class);
        preferenceManager = new PreferenceManager(requireContext());
        themeManager = new ThemeManager(requireContext());

        initViews(view);
        setupClickListeners();
        updateUI();
    }

    private void initViews(View view) {
        txtThemeValue = view.findViewById(R.id.txt_theme_value);
        txtAccentValue = view.findViewById(R.id.txt_accent_value);
        txtApiKeyStatus = view.findViewById(R.id.txt_api_key_status);
        txtUnitsValue = view.findViewById(R.id.txt_units_value);
        accentPreview = view.findViewById(R.id.accent_preview);
    }

    private void setupClickListeners() {
        requireView().findViewById(R.id.setting_theme).setOnClickListener(v -> showThemeDialog());
        requireView().findViewById(R.id.setting_accent).setOnClickListener(v -> showAccentDialog());
        requireView().findViewById(R.id.setting_api_key).setOnClickListener(v -> showApiKeyDialog());
        requireView().findViewById(R.id.setting_units).setOnClickListener(v -> showUnitsDialog());
    }

    private void updateUI() {
        // Theme
        txtThemeValue.setText(ThemeManager.getThemeModeDisplayName(themeManager.getThemeMode()));

        // Accent
        txtAccentValue.setText(ThemeManager.getAccentColorDisplayName(themeManager.getAccentColor()));
        int accentColorRes = themeManager.getAccentColorResId();
        if (accentPreview.getBackground() != null) {
            accentPreview.getBackground().setTint(getResources().getColor(accentColorRes, null));
        }

        // API Key
        txtApiKeyStatus.setText(
                preferenceManager.hasApiKey() ? getString(R.string.configured) : getString(R.string.not_configured));

        // Units
        txtUnitsValue.setText(preferenceManager.useMetric() ? "Metric (kg)" : "Imperial (lb)");
    }

    private void showThemeDialog() {
        String[] themes = { "System Default", "Light", "Dark" };
        int selected = themeManager.getThemeMode();

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.theme)
                .setSingleChoiceItems(themes, selected, (dialog, which) -> {
                    themeManager.setThemeMode(which);
                    updateUI();
                    dialog.dismiss();
                })
                .show();
    }

    private void showAccentDialog() {
        String[] colors = { "Orange", "Teal", "Purple", "Blue", "Pink", "Green" };
        int selected = themeManager.getAccentColor();

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.accent_color)
                .setSingleChoiceItems(colors, selected, (dialog, which) -> {
                    themeManager.setAccentColor(which);
                    updateUI();
                    dialog.dismiss();
                })
                .show();
    }

    private void showApiKeyDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_edit_text, null);
        TextInputEditText editText = dialogView.findViewById(R.id.edit_text);
        editText.setHint("Enter API Key");

        if (preferenceManager.hasApiKey()) {
            editText.setText("••••••••" + preferenceManager.getApiKey().substring(
                    Math.max(0, preferenceManager.getApiKey().length() - 8)));
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.api_key)
                .setView(dialogView)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    String key = editText.getText() != null ? editText.getText().toString().trim() : "";
                    if (!key.isEmpty() && !key.startsWith("••••")) {
                        preferenceManager.setApiKey(key);
                        updateUI();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .setNeutralButton("Clear", (dialog, which) -> {
                    preferenceManager.clearApiKey();
                    updateUI();
                })
                .show();
    }

    private void showUnitsDialog() {
        String[] units = { "Metric (kg)", "Imperial (lb)" };
        int selected = preferenceManager.useMetric() ? 0 : 1;

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.units)
                .setSingleChoiceItems(units, selected, (dialog, which) -> {
                    preferenceManager.setUseMetric(which == 0);
                    updateUI();
                    dialog.dismiss();
                })
                .show();
    }
}
