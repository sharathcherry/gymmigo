package com.gymmigo.app.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.gymmigo.app.R;

/**
 * Welcome fragment - first step in onboarding.
 */
public class WelcomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_welcome, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Setup feature highlights
        setupFeatureHighlights(view);
    }

    private void setupFeatureHighlights(View view) {
        // Feature 1: Track workouts
        View feature1 = view.findViewById(R.id.feature_track);
        if (feature1 != null) {
            TextView text1 = feature1.findViewById(R.id.text);
            text1.setText("Track your workouts with sets, reps, and weight");
        }

        // Feature 2: AI Plans
        View feature2 = view.findViewById(R.id.feature_plans);
        if (feature2 != null) {
            TextView text2 = feature2.findViewById(R.id.text);
            text2.setText("Generate personalized workout plans with AI");
        }

        // Feature 3: Progress
        View feature3 = view.findViewById(R.id.feature_progress);
        if (feature3 != null) {
            TextView text3 = feature3.findViewById(R.id.text);
            text3.setText("Track your progress with charts and analytics");
        }
    }
}
