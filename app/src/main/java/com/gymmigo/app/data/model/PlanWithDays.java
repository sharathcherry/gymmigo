package com.gymmigo.app.data.model;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

/**
 * Relationship class combining WorkoutPlan with its days.
 */
public class PlanWithDays {

    @Embedded
    public WorkoutPlan plan;

    @Relation(parentColumn = "id", entityColumn = "planId", entity = PlanDay.class)
    public List<PlanDayWithExercises> days;
}
