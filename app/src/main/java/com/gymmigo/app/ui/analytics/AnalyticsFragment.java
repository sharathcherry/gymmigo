package com.gymmigo.app.ui.analytics;

import android.graphics.Color;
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

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.material.chip.ChipGroup;
import com.gymmigo.app.R;
import com.gymmigo.app.viewmodel.AnalyticsViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Fragment displaying workout analytics with charts.
 */
public class AnalyticsFragment extends Fragment {

    private AnalyticsViewModel viewModel;

    private ChipGroup chipGroupPeriod;
    private TextView txtTotalWorkouts;
    private TextView txtTotalVolume;
    private LineChart chartVolume;
    private BarChart chartFrequency;
    private PieChart chartMuscle;
    private LinearLayout emptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_analytics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AnalyticsViewModel.class);

        initViews(view);
        setupCharts();
        setupListeners();
        observeViewModel();
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.refreshData();
    }

    private void initViews(View view) {
        chipGroupPeriod = view.findViewById(R.id.chip_group_period);
        txtTotalWorkouts = view.findViewById(R.id.txt_total_workouts);
        txtTotalVolume = view.findViewById(R.id.txt_total_volume);
        chartVolume = view.findViewById(R.id.chart_volume);
        chartFrequency = view.findViewById(R.id.chart_frequency);
        chartMuscle = view.findViewById(R.id.chart_muscle);
        emptyState = view.findViewById(R.id.empty_state);
    }

    private void setupCharts() {
        int textColor = ContextCompat.getColor(requireContext(), R.color.on_surface_variant_light);

        // Line Chart setup
        chartVolume.getDescription().setEnabled(false);
        chartVolume.setTouchEnabled(true);
        chartVolume.setDrawGridBackground(false);
        chartVolume.getLegend().setEnabled(false);
        chartVolume.getAxisRight().setEnabled(false);
        chartVolume.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        chartVolume.getXAxis().setTextColor(textColor);
        chartVolume.getAxisLeft().setTextColor(textColor);

        // Bar Chart setup
        chartFrequency.getDescription().setEnabled(false);
        chartFrequency.setTouchEnabled(true);
        chartFrequency.setDrawGridBackground(false);
        chartFrequency.getLegend().setEnabled(false);
        chartFrequency.getAxisRight().setEnabled(false);
        chartFrequency.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        chartFrequency.getXAxis().setTextColor(textColor);
        chartFrequency.getAxisLeft().setTextColor(textColor);

        // Pie Chart setup
        chartMuscle.getDescription().setEnabled(false);
        chartMuscle.setDrawHoleEnabled(true);
        chartMuscle.setHoleColor(Color.TRANSPARENT);
        chartMuscle.setHoleRadius(50f);
        chartMuscle.setDrawEntryLabels(true);
        chartMuscle.setEntryLabelColor(textColor);
        chartMuscle.getLegend().setEnabled(true);
        chartMuscle.getLegend().setTextColor(textColor);
    }

    private void setupListeners() {
        chipGroupPeriod.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int checkedId = checkedIds.get(0);
                int period;
                if (checkedId == R.id.chip_month) {
                    period = AnalyticsViewModel.PERIOD_MONTH;
                } else if (checkedId == R.id.chip_year) {
                    period = AnalyticsViewModel.PERIOD_YEAR;
                } else {
                    period = AnalyticsViewModel.PERIOD_WEEK;
                }
                viewModel.setSelectedPeriod(period);
            }
        });
    }

    private void observeViewModel() {
        viewModel.getTotalWorkouts().observe(getViewLifecycleOwner(), count -> {
            txtTotalWorkouts.setText(String.valueOf(count != null ? count : 0));
        });

        viewModel.getTotalVolume().observe(getViewLifecycleOwner(), volume -> {
            if (volume != null) {
                if (volume >= 1000) {
                    txtTotalVolume.setText(String.format(Locale.getDefault(), "%.1f t", volume / 1000));
                } else {
                    txtTotalVolume.setText(String.format(Locale.getDefault(), "%.0f kg", volume));
                }
            }
        });

        viewModel.getVolumeData().observe(getViewLifecycleOwner(), this::updateVolumeChart);
        viewModel.getFrequencyData().observe(getViewLifecycleOwner(), this::updateFrequencyChart);
        viewModel.getMuscleDistribution().observe(getViewLifecycleOwner(), this::updateMuscleChart);

        viewModel.getHasData().observe(getViewLifecycleOwner(), hasData -> {
            if (hasData != null && hasData) {
                emptyState.setVisibility(View.GONE);
            } else {
                emptyState.setVisibility(View.VISIBLE);
            }
        });
    }

    private void updateVolumeChart(List<Float> data) {
        if (data == null || data.isEmpty()) {
            chartVolume.clear();
            return;
        }

        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            entries.add(new Entry(i, data.get(i)));
        }

        LineDataSet dataSet = new LineDataSet(entries, "Volume");
        int primaryColor = ContextCompat.getColor(requireContext(), R.color.primary);
        dataSet.setColor(primaryColor);
        dataSet.setCircleColor(primaryColor);
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(primaryColor);
        dataSet.setFillAlpha(40);

        chartVolume.setData(new LineData(dataSet));
        chartVolume.invalidate();
    }

    private void updateFrequencyChart(List<Integer> data) {
        if (data == null || data.isEmpty()) {
            chartFrequency.clear();
            return;
        }

        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            entries.add(new BarEntry(i, data.get(i)));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Workouts");
        int secondaryColor = ContextCompat.getColor(requireContext(), R.color.secondary);
        dataSet.setColor(secondaryColor);
        dataSet.setDrawValues(false);

        chartFrequency.setData(new BarData(dataSet));
        chartFrequency.invalidate();
    }

    private void updateMuscleChart(Map<String, Integer> data) {
        if (data == null || data.isEmpty()) {
            chartMuscle.clear();
            return;
        }

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            if (entry.getValue() > 0) {
                String label = capitalizeFirst(entry.getKey());
                entries.add(new PieEntry(entry.getValue(), label));
            }
        }

        if (entries.isEmpty()) {
            chartMuscle.clear();
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");

        // Set colors
        int[] colors = {
                ContextCompat.getColor(requireContext(), R.color.primary),
                ContextCompat.getColor(requireContext(), R.color.secondary),
                ContextCompat.getColor(requireContext(), R.color.tertiary),
                ContextCompat.getColor(requireContext(), R.color.accent_teal),
                ContextCompat.getColor(requireContext(), R.color.accent_purple),
                ContextCompat.getColor(requireContext(), R.color.accent_blue),
                ContextCompat.getColor(requireContext(), R.color.accent_pink)
        };
        dataSet.setColors(colors);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);

        chartMuscle.setData(new PieData(dataSet));
        chartMuscle.invalidate();
    }

    private String capitalizeFirst(String text) {
        if (text == null || text.isEmpty())
            return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }
}
