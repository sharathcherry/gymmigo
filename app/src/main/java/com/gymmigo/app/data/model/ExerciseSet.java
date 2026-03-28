package com.gymmigo.app.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * ExerciseSet entity representing a single set performed during a workout.
 * Tracks actual reps, weight, rest time, and completion status.
 */
@Entity(tableName = "exercise_sets", foreignKeys = @ForeignKey(entity = SessionExercise.class, parentColumns = "id", childColumns = "sessionExerciseId", onDelete = ForeignKey.CASCADE), indices = @Index("sessionExerciseId"))
public class ExerciseSet {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long sessionExerciseId;
    private int setNumber;
    private int reps;
    private float weight; // in kg
    private int restSeconds;
    private boolean isCompleted;
    private boolean isWarmup;
    private boolean isDropSet;
    private String notes;
    private long completedAt;

    public ExerciseSet() {
        this.isCompleted = false;
        this.isWarmup = false;
        this.isDropSet = false;
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getSessionExerciseId() {
        return sessionExerciseId;
    }

    public void setSessionExerciseId(long sessionExerciseId) {
        this.sessionExerciseId = sessionExerciseId;
    }

    public int getSetNumber() {
        return setNumber;
    }

    public void setSetNumber(int setNumber) {
        this.setNumber = setNumber;
    }

    public int getReps() {
        return reps;
    }

    public void setReps(int reps) {
        this.reps = reps;
    }

    public float getWeight() {
        return weight;
    }

    public void setWeight(float weight) {
        this.weight = weight;
    }

    public int getRestSeconds() {
        return restSeconds;
    }

    public void setRestSeconds(int restSeconds) {
        this.restSeconds = restSeconds;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public boolean isWarmup() {
        return isWarmup;
    }

    public void setWarmup(boolean warmup) {
        isWarmup = warmup;
    }

    public boolean isDropSet() {
        return isDropSet;
    }

    public void setDropSet(boolean dropSet) {
        isDropSet = dropSet;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public long getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(long completedAt) {
        this.completedAt = completedAt;
    }

    /**
     * Calculate volume for this set (reps * weight)
     */
    public float getVolume() {
        return reps * weight;
    }
}
