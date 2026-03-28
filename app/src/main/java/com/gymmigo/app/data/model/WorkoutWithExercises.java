package com.gymmigo.app.data.model;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

/**
 * Relationship class combining WorkoutSession with its exercises and sets.
 * Used for querying complete workout data.
 */
public class WorkoutWithExercises {

    @Embedded
    public WorkoutSession session;

    @Relation(parentColumn = "id", entityColumn = "sessionId", entity = SessionExercise.class)
    public List<SessionExerciseWithSets> exercises;
}
