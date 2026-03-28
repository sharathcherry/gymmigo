package com.gymmigo.app.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * WorkoutSession entity representing an actual workout performed by the user.
 * Tracks start/end time, duration, and links to logged exercises.
 */
@Entity(tableName = "workout_sessions", foreignKeys = @ForeignKey(entity = WorkoutPlan.class, parentColumns = "id", childColumns = "planId", onDelete = ForeignKey.SET_NULL), indices = @Index("planId"))
public class WorkoutSession {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private Long planId; // Nullable - can be a freestyle workout
    private String name;
    private long startTime;
    private long endTime;
    private int durationMinutes;
    private float totalVolume; // Total weight lifted (reps * weight)
    private int totalSets;
    private int totalExercises;
    private String notes;
    private String focus; // Muscle group focus for this session
    private boolean isCompleted;
    private boolean isInProgress;

    public WorkoutSession() {
        this.startTime = System.currentTimeMillis();
        this.isCompleted = false;
        this.isInProgress = true;
        this.totalVolume = 0f;
        this.totalSets = 0;
        this.totalExercises = 0;
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public float getTotalVolume() {
        return totalVolume;
    }

    public void setTotalVolume(float totalVolume) {
        this.totalVolume = totalVolume;
    }

    public int getTotalSets() {
        return totalSets;
    }

    public void setTotalSets(int totalSets) {
        this.totalSets = totalSets;
    }

    public int getTotalExercises() {
        return totalExercises;
    }

    public void setTotalExercises(int totalExercises) {
        this.totalExercises = totalExercises;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public boolean isInProgress() {
        return isInProgress;
    }

    public void setInProgress(boolean inProgress) {
        isInProgress = inProgress;
    }

    public String getFocus() {
        return focus;
    }

    public void setFocus(String focus) {
        this.focus = focus;
    }
}
