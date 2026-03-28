package com.gymmigo.app.ui.onboarding;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * Adapter for onboarding ViewPager2.
 */
public class OnboardingPagerAdapter extends FragmentStateAdapter {

    private static final int NUM_PAGES = 4;

    public OnboardingPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new WelcomeFragment();
            case 1:
                return new ProfileFragment();
            case 2:
                return new GoalsFragment();
            case 3:
                return new EquipmentFragment();
            default:
                return new WelcomeFragment();
        }
    }

    @Override
    public int getItemCount() {
        return NUM_PAGES;
    }
}
