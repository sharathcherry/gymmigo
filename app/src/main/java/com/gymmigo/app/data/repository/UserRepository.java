package com.gymmigo.app.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.gymmigo.app.data.local.AppDatabase;
import com.gymmigo.app.data.local.UserDao;
import com.gymmigo.app.data.model.User;

/**
 * Repository for User data operations.
 * Mediates between DAO and ViewModel.
 */
public class UserRepository {

    private final UserDao userDao;

    public UserRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        this.userDao = database.userDao();
    }

    public UserRepository(UserDao userDao) {
        this.userDao = userDao;
    }

    public long insert(User user) {
        final long[] result = new long[1];
        AppDatabase.databaseWriteExecutor.execute(() -> {
            result[0] = userDao.insert(user);
        });
        return result[0];
    }

    public void insertAsync(User user, OnUserInsertedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = userDao.insert(user);
            if (callback != null) {
                callback.onUserInserted(id);
            }
        });
    }

    public void update(User user) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            user.setUpdatedAt(System.currentTimeMillis());
            userDao.update(user);
        });
    }

    public void delete(User user) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userDao.delete(user);
        });
    }

    public LiveData<User> getUser() {
        return userDao.getUser();
    }

    public LiveData<User> getUserById(long userId) {
        return userDao.getUserById(userId);
    }

    public void getUserSync(OnUserLoadedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            User user = userDao.getUserSync();
            if (callback != null) {
                callback.onUserLoaded(user);
            }
        });
    }

    public void isOnboardingCompleted(OnBooleanResultCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                User user = userDao.getUserSync();
                boolean completed = user != null && user.isOnboardingCompleted();
                if (callback != null) {
                    callback.onResult(completed);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onResult(false);
                }
            }
        });
    }

    public void setOnboardingCompleted(long userId, boolean completed) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userDao.setOnboardingCompleted(userId, completed);
        });
    }

    public void deleteAll() {
        AppDatabase.databaseWriteExecutor.execute(userDao::deleteAll);
    }

    // Callback interfaces
    public interface OnUserInsertedCallback {
        void onUserInserted(long userId);
    }

    public interface OnUserLoadedCallback {
        void onUserLoaded(User user);
    }

    public interface OnBooleanResultCallback {
        void onResult(boolean result);
    }
}
