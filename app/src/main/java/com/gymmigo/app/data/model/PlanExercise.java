package com.gymmigo.app.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * PlanExercise entity representing an exercise within a plan day.
 * Contains prescribed sets, reps, and rest time.
 */
@Entity(
    tableName = "plan_exercises",
    foreignKeys = {
        @ForeignKey(
            entity = PlanDay.class,
            parentColumns = "id",
            childColumns = "planDayId",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = Exercise.class,
            parentColumns = "id",
            childColumns = "exerciseId",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {
        @Index("planDayId"),
        @Index("exerciseId")
    }
)
public class PlanExercise {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private long planDayId;
    private long exerciseId;
    private String exerciseName; // Denormalized for display
    private int orderIndex; // Order within the day
    private int targetSets;
    private String targetReps; // Can be "8-12" or "10"
    private int restSeconds;
    private String notes;
    
    public PlanExercise() {
        this.targetSets = 3;
        this.targetReps = "10";
        this.restSeconds = 90;
    }
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public long getPlanDayId() {
        return planDayId;
    }
    
    public void setPlanDayId(long planDayId) {
        this.planDayId = planDayId;
    }
    
    public long getExerciseId() {
        return exerciseId;
    }
    
    public void setExerciseId(long exerciseId) {
        this.exerciseId = exerciseId;
    }
    
    public String getExerciseName() {
        return exerciseName;
    }
    
    public void setExerciseName(String exerciseName) {
        this.exerciseName = exerciseName;
    }
    
    public int getOrderIndex() {
        return orderIndex;
    }
    
    public void setOrderIndex(int orderIndex) {
        this.orderIndex = orderIndex;
    }
    
    public int getTargetSets() {
        return targetSets;
    }
    
    public void setTargetSets(int targetSets) {
        this.targetSets = targetSets;
    }
    
    public String getTargetReps() {
        return targetReps;
    }
    
    public void setTargetReps(String targetReps) {
        this.targetReps = targetReps;
    }
    
    public int getRestSeconds() {
        return restSeconds;
    }
    
    public void setRestSeconds(int restSeconds) {
        this.restSeconds = restSeconds;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
}
