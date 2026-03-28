package com.gymmigo.app.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * WorkoutPlan entity representing a user's workout plan.
 * Can be AI-generated or user-created.
 */
@Entity(tableName = "workout_plans")
public class WorkoutPlan {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private String name;
    private String description;
    private int daysPerWeek;
    private String splitType; // push_pull_legs, upper_lower, full_body, bro_split, custom
    private boolean isAiGenerated;
    private boolean isActive; // Currently active plan
    private long createdAt;
    private long updatedAt;
    
    public WorkoutPlan() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.isAiGenerated = false;
        this.isActive = false;
    }
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getDaysPerWeek() {
        return daysPerWeek;
    }
    
    public void setDaysPerWeek(int daysPerWeek) {
        this.daysPerWeek = daysPerWeek;
    }
    
    public String getSplitType() {
        return splitType;
    }
    
    public void setSplitType(String splitType) {
        this.splitType = splitType;
    }
    
    public boolean isAiGenerated() {
        return isAiGenerated;
    }
    
    public void setAiGenerated(boolean aiGenerated) {
        isAiGenerated = aiGenerated;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
    
    public long getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
