package com.gymmigo.app.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * PlanDay entity representing a single day in a workout plan.
 * Contains the day name and order within the weekly schedule.
 */
@Entity(
    tableName = "plan_days",
    foreignKeys = @ForeignKey(
        entity = WorkoutPlan.class,
        parentColumns = "id",
        childColumns = "planId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = @Index("planId")
)
public class PlanDay {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private long planId;
    private String dayName; // monday, tuesday, etc. or Day 1, Day 2
    private int dayOrder; // 1-7 for ordering
    private String focus; // chest, back, legs, push, pull, full_body, rest
    private boolean isRestDay;
    
    public PlanDay() {
        this.isRestDay = false;
    }
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public long getPlanId() {
        return planId;
    }
    
    public void setPlanId(long planId) {
        this.planId = planId;
    }
    
    public String getDayName() {
        return dayName;
    }
    
    public void setDayName(String dayName) {
        this.dayName = dayName;
    }
    
    public int getDayOrder() {
        return dayOrder;
    }
    
    public void setDayOrder(int dayOrder) {
        this.dayOrder = dayOrder;
    }
    
    public String getFocus() {
        return focus;
    }
    
    public void setFocus(String focus) {
        this.focus = focus;
    }
    
    public boolean isRestDay() {
        return isRestDay;
    }
    
    public void setRestDay(boolean restDay) {
        isRestDay = restDay;
    }
}
