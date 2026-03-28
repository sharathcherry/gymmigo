package com.gymmigo.app.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * SessionExercise entity representing an exercise performed in a workout session.
 * Links workout sessions to exercises with ordering.
 */
@Entity(
    tableName = "session_exercises",
    foreignKeys = {
        @ForeignKey(
            entity = WorkoutSession.class,
            parentColumns = "id",
            childColumns = "sessionId",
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
        @Index("sessionId"),
        @Index("exerciseId")
    }
)
public class SessionExercise {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private long sessionId;
    private long exerciseId;
    private String exerciseName; // Denormalized for display
    private int orderIndex;
    private String notes;
    
    public SessionExercise() {
    }
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public long getSessionId() {
        return sessionId;
    }
    
    public void setSessionId(long sessionId) {
        this.sessionId = sessionId;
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
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
}
