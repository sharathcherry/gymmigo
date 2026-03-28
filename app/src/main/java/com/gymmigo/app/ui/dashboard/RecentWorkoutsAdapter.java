package com.gymmigo.app.ui.dashboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.gymmigo.app.R;
import com.gymmigo.app.data.model.WorkoutSession;
import com.gymmigo.app.utils.DateUtils;

/**
 * Adapter for displaying recent workouts on the dashboard.
 */
public class RecentWorkoutsAdapter extends ListAdapter<WorkoutSession, RecentWorkoutsAdapter.ViewHolder> {

    public RecentWorkoutsAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<WorkoutSession> DIFF_CALLBACK = new DiffUtil.ItemCallback<WorkoutSession>() {
        @Override
        public boolean areItemsTheSame(@NonNull WorkoutSession oldItem, @NonNull WorkoutSession newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull WorkoutSession oldItem, @NonNull WorkoutSession newItem) {
            return oldItem.getStartTime() == newItem.getStartTime() &&
                    oldItem.getTotalVolume() == newItem.getTotalVolume();
        }
    };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recent_workout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WorkoutSession session = getItem(position);
        holder.bind(session);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView card;
        private final TextView txtName;
        private final TextView txtDate;
        private final TextView txtDuration;
        private final TextView txtVolume;
        private final TextView txtExercises;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.card);
            txtName = itemView.findViewById(R.id.txt_name);
            txtDate = itemView.findViewById(R.id.txt_date);
            txtDuration = itemView.findViewById(R.id.txt_duration);
            txtVolume = itemView.findViewById(R.id.txt_volume);
            txtExercises = itemView.findViewById(R.id.txt_exercises);
        }

        void bind(WorkoutSession session) {
            String name = session.getName();
            if (name == null || name.isEmpty()) {
                name = "Workout";
            }
            txtName.setText(name);
            txtDate.setText(DateUtils.getRelativeTimeString(session.getStartTime()));
            txtDuration.setText(DateUtils.formatDuration(session.getDurationMinutes()));
            txtVolume.setText(String.format("%.0f kg", session.getTotalVolume()));
            txtExercises.setText(session.getTotalExercises() + " exercises");
        }
    }
}
