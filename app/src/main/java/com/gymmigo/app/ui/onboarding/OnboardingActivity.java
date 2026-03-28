package com.gymmigo.app.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.gymmigo.app.MainActivity;
import com.gymmigo.app.R;
import com.gymmigo.app.utils.PreferenceManager;
import com.gymmigo.app.utils.ThemeManager;
import com.gymmigo.app.viewmodel.OnboardingViewModel;

/**
 * Activity hosting the onboarding flow using ViewPager2.
 */
public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private LinearLayout indicatorContainer;
    private MaterialButton btnPrevious;
    private MaterialButton btnNext;

    private OnboardingViewModel viewModel;
    private OnboardingPagerAdapter pagerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply theme before super.onCreate
        new ThemeManager(this).applyTheme();

        super.onCreate(savedInstanceState);

        // Check if onboarding already completed
        PreferenceManager preferenceManager = new PreferenceManager(this);
        if (preferenceManager.isOnboardingCompleted()) {
            navigateToMain();
            return;
        }

        setContentView(R.layout.activity_onboarding);

        initViews();
        initViewModel();
        setupViewPager();
        setupButtons();
        setupIndicators();
        observeViewModel();
    }

    private void initViews() {
        viewPager = findViewById(R.id.view_pager);
        indicatorContainer = findViewById(R.id.indicator_container);
        btnPrevious = findViewById(R.id.btn_previous);
        btnNext = findViewById(R.id.btn_next);
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(OnboardingViewModel.class);
    }

    private void setupViewPager() {
        pagerAdapter = new OnboardingPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);
        viewPager.setUserInputEnabled(false); // Disable swipe, use buttons only

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                viewModel.setCurrentPage(position);
                updateUI(position);
            }
        });
    }

    private void setupButtons() {
        btnPrevious.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            if (current > 0) {
                viewPager.setCurrentItem(current - 1);
            }
        });

        btnNext.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();

            if (!viewModel.validateCurrentPage()) {
                // Show validation error
                return;
            }

            if (current < OnboardingViewModel.TOTAL_PAGES - 1) {
                viewPager.setCurrentItem(current + 1);
            } else {
                // Complete onboarding
                viewModel.completeOnboarding();
            }
        });
    }

    private void setupIndicators() {
        indicatorContainer.removeAllViews();

        for (int i = 0; i < OnboardingViewModel.TOTAL_PAGES; i++) {
            ImageView indicator = new ImageView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    getResources().getDimensionPixelSize(R.dimen.spacing_sm),
                    getResources().getDimensionPixelSize(R.dimen.spacing_sm));
            params.setMargins(
                    getResources().getDimensionPixelSize(R.dimen.spacing_xs),
                    0,
                    getResources().getDimensionPixelSize(R.dimen.spacing_xs),
                    0);
            indicator.setLayoutParams(params);
            indicator.setImageResource(R.drawable.indicator_dot);
            indicatorContainer.addView(indicator);
        }

        updateIndicators(0);
    }

    private void updateIndicators(int position) {
        for (int i = 0; i < indicatorContainer.getChildCount(); i++) {
            ImageView indicator = (ImageView) indicatorContainer.getChildAt(i);
            if (i == position) {
                indicator.setColorFilter(ContextCompat.getColor(this, R.color.primary));
                indicator.setScaleX(1.5f);
                indicator.setScaleY(1.5f);
            } else {
                indicator.setColorFilter(ContextCompat.getColor(this, R.color.outline_light));
                indicator.setScaleX(1f);
                indicator.setScaleY(1f);
            }
        }
    }

    private void updateUI(int position) {
        // Update indicators
        updateIndicators(position);

        // Update button visibility and text
        btnPrevious.setVisibility(position > 0 ? View.VISIBLE : View.INVISIBLE);

        if (position == 0) {
            btnNext.setText(R.string.get_started);
        } else if (position == OnboardingViewModel.TOTAL_PAGES - 1) {
            btnNext.setText(R.string.finish);
        } else {
            btnNext.setText(R.string.next);
        }
    }

    private void observeViewModel() {
        viewModel.getOnboardingComplete().observe(this, complete -> {
            if (complete) {
                navigateToMain();
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            btnNext.setEnabled(!isLoading);
            btnPrevious.setEnabled(!isLoading);
        });
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
