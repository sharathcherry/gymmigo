package com.gymmigo.app.data.model;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

/**
 * Relationship class combining PlanDay with its exercises.
 */
public class PlanDayWithExercises {

    @Embedded
    public PlanDay day;

    @Relation(parentColumn = "id", entityColumn = "planDayId")
    public List<PlanExercise> exercises;
}
