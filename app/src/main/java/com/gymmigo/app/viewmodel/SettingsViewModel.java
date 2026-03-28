package com.gymmigo.app.viewmodel;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.gymmigo.app.data.model.User;
import com.gymmigo.app.data.repository.UserRepository;
import com.gymmigo.app.utils.PreferenceManager;
import com.gymmigo.app.utils.ThemeManager;

/**
 * ViewModel for Settings screen.
 */
public class SettingsViewModel extends AndroidViewModel {

    private final UserRepository userRepository;
    private final PreferenceManager preferenceManager;

    private final LiveData<User> user;
    private final MutableLiveData<Integer> themeMode = new MutableLiveData<>();
    private final MutableLiveData<Integer> accentColor = new MutableLiveData<>();
    private final MutableLiveData<Boolean> hasApiKey = new MutableLiveData<>();

    public SettingsViewModel(Application application) {
        super(application);
        userRepository = new UserRepository(application);
        preferenceManager = new PreferenceManager(application);

        user = userRepository.getUser();

        ThemeManager themeManager = new ThemeManager(application);
        themeMode.setValue(themeManager.getThemeMode());
        accentColor.setValue(themeManager.getAccentColor());
        hasApiKey.setValue(preferenceManager.hasApiKey());
    }

    public LiveData<User> getUser() {
        return user;
    }

    public LiveData<Integer> getThemeMode() {
        return themeMode;
    }

    public LiveData<Integer> getAccentColor() {
        return accentColor;
    }

    public LiveData<Boolean> getHasApiKey() {
        return hasApiKey;
    }

    public void setThemeMode(int mode) {
        themeMode.setValue(mode);
    }

    public void setAccentColor(int color) {
        accentColor.setValue(color);
    }

    public void setApiKey(String key) {
        preferenceManager.setApiKey(key);
        hasApiKey.setValue(key != null && !key.isEmpty());
    }

    public void clearApiKey() {
        preferenceManager.clearApiKey();
        hasApiKey.setValue(false);
    }

    public void updateUser(User user) {
        userRepository.update(user);
    }
}
