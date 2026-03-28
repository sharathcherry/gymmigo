package com.gymmigo.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.gymmigo.app.data.model.User;

import java.util.List;

/**
 * Data Access Object for User entity.
 * Handles all user profile database operations.
 */
@Dao
public interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(User user);

    @Update
    void update(User user);

    @Delete
    void delete(User user);

    @Query("SELECT * FROM users WHERE id = :userId")
    LiveData<User> getUserById(long userId);

    @Query("SELECT * FROM users WHERE id = :userId")
    User getUserByIdSync(long userId);

    @Query("SELECT * FROM users LIMIT 1")
    LiveData<User> getUser();

    @Query("SELECT * FROM users LIMIT 1")
    User getUserSync();

    @Query("SELECT onboardingCompleted FROM users LIMIT 1")
    boolean isOnboardingCompleted();

    @Query("UPDATE users SET onboardingCompleted = :completed WHERE id = :userId")
    void setOnboardingCompleted(long userId, boolean completed);

    @Query("DELETE FROM users")
    void deleteAll();
}
