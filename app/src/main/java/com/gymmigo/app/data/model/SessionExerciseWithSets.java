package com.gymmigo.app.data.model;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

/**
 * Relationship class combining SessionExercise with its sets.
 */
public class SessionExerciseWithSets {

    @Embedded
    public SessionExercise exercise;

    @Relation(parentColumn = "id", entityColumn = "sessionExerciseId")
    public List<ExerciseSet> sets;
}
