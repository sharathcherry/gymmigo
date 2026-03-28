package com.gymmigo.app.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Exercise entity representing an exercise in the exercise library.
 * Contains exercise metadata for logging and plan creation.
 */
@Entity(tableName = "exercises")
public class Exercise {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private String name;
    private String muscleGroup; // chest, back, shoulders, legs, arms, core
    private String secondaryMuscles; // JSON array of secondary muscles
    private String equipmentType; // barbell, dumbbell, machine, cable, bodyweight
    private String description;
    private String instructions;
    private boolean isCompound; // true for compound movements, false for isolation
    private boolean isCustom; // true if user created
    
    public Exercise() {
        this.isCompound = false;
        this.isCustom = false;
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
    
    public String getMuscleGroup() {
        return muscleGroup;
    }
    
    public void setMuscleGroup(String muscleGroup) {
        this.muscleGroup = muscleGroup;
    }
    
    public String getSecondaryMuscles() {
        return secondaryMuscles;
    }
    
    public void setSecondaryMuscles(String secondaryMuscles) {
        this.secondaryMuscles = secondaryMuscles;
    }
    
    public String getEquipmentType() {
        return equipmentType;
    }
    
    public void setEquipmentType(String equipmentType) {
        this.equipmentType = equipmentType;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getInstructions() {
        return instructions;
    }
    
    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }
    
    public boolean isCompound() {
        return isCompound;
    }
    
    public void setCompound(boolean compound) {
        isCompound = compound;
    }
    
    public boolean isCustom() {
        return isCustom;
    }
    
    public void setCustom(boolean custom) {
        isCustom = custom;
    }
}
