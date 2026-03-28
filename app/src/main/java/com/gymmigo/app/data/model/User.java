package com.gymmigo.app.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * User entity representing the user's profile and fitness preferences.
 * Collected during onboarding and used for AI plan generation.
 */
@Entity(tableName = "users")
public class User {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    // Basic Profile
    private int age;
    private float height; // in cm
    private float weight; // in kg
    private String gender; // male, female, other, prefer_not_to_say
    
    // Fitness Goals
    private String fitnessGoal; // muscle_gain, fat_loss, strength, endurance, general_fitness
    private String experienceLevel; // beginner, intermediate, advanced
    private int workoutDaysPerWeek; // 1-7
    
    // Equipment & Limitations
    private String equipmentAccess; // full_gym, home_gym, minimal, bodyweight_only
    private String availableEquipment; // JSON array of equipment types
    private String injuries; // Free text describing injuries/limitations
    
    // Preferences
    private boolean useMetricUnits; // true = metric, false = imperial
    private long createdAt;
    private long updatedAt;
    
    // Onboarding status
    private boolean onboardingCompleted;
    
    public User() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.useMetricUnits = true;
        this.onboardingCompleted = false;
    }
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public int getAge() {
        return age;
    }
    
    public void setAge(int age) {
        this.age = age;
    }
    
    public float getHeight() {
        return height;
    }
    
    public void setHeight(float height) {
        this.height = height;
    }
    
    public float getWeight() {
        return weight;
    }
    
    public void setWeight(float weight) {
        this.weight = weight;
    }
    
    public String getGender() {
        return gender;
    }
    
    public void setGender(String gender) {
        this.gender = gender;
    }
    
    public String getFitnessGoal() {
        return fitnessGoal;
    }
    
    public void setFitnessGoal(String fitnessGoal) {
        this.fitnessGoal = fitnessGoal;
    }
    
    public String getExperienceLevel() {
        return experienceLevel;
    }
    
    public void setExperienceLevel(String experienceLevel) {
        this.experienceLevel = experienceLevel;
    }
    
    public int getWorkoutDaysPerWeek() {
        return workoutDaysPerWeek;
    }
    
    public void setWorkoutDaysPerWeek(int workoutDaysPerWeek) {
        this.workoutDaysPerWeek = workoutDaysPerWeek;
    }
    
    public String getEquipmentAccess() {
        return equipmentAccess;
    }
    
    public void setEquipmentAccess(String equipmentAccess) {
        this.equipmentAccess = equipmentAccess;
    }
    
    public String getAvailableEquipment() {
        return availableEquipment;
    }
    
    public void setAvailableEquipment(String availableEquipment) {
        this.availableEquipment = availableEquipment;
    }
    
    public String getInjuries() {
        return injuries;
    }
    
    public void setInjuries(String injuries) {
        this.injuries = injuries;
    }
    
    public boolean isUseMetricUnits() {
        return useMetricUnits;
    }
    
    public void setUseMetricUnits(boolean useMetricUnits) {
        this.useMetricUnits = useMetricUnits;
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
    
    public boolean isOnboardingCompleted() {
        return onboardingCompleted;
    }
    
    public void setOnboardingCompleted(boolean onboardingCompleted) {
        this.onboardingCompleted = onboardingCompleted;
    }
}
