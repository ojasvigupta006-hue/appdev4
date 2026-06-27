package com.focus_flow.adapters;

import android.content.Context;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.focus_flow.R;
import com.focus_flow.database.DatabaseHelper;
import com.focus_flow.models.Task;

import java.util.List;
import android.graphics.Color;
import android.content.Intent;
import com.focus_flow.activities.FocusTimerActivity;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {

    private List<Task> taskList;
    private Context context;

    public TaskAdapter(Context context, List<Task> taskList) {
        this.taskList = taskList;
        this.context = context;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, deadline, priority;
        CheckBox cbComplete;
        View viewAccentBar; // ← new

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvTitle);
            deadline = itemView.findViewById(R.id.tvDeadline);
            priority = itemView.findViewById(R.id.tvPriority);
            cbComplete = itemView.findViewById(R.id.cbComplete);
            viewAccentBar = itemView.findViewById(R.id.viewAccentBar); // ← new
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_task, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Task t = taskList.get(position);

        holder.title.setText(t.getTitle());
        holder.deadline.setText("Deadline: " + t.getDeadline());
        String priority = t.getPriority();

        if (priority.equals("High")) {
            holder.priority.setText("HIGH");
            holder.priority.setTextColor(Color.parseColor("#FF6B8A"));
            holder.viewAccentBar.setBackgroundColor(0xFFFF6B8A); // red
        } else if (priority.equals("Medium")) {
            holder.priority.setText("MED");
            holder.priority.setTextColor(Color.parseColor("#FFB84D"));
            holder.viewAccentBar.setBackgroundColor(0xFFFFB84D); // amber
        } else {
            holder.priority.setText("LOW");
            holder.priority.setTextColor(Color.parseColor("#50E898"));
            holder.viewAccentBar.setBackgroundColor(0xFF50E898); // green
        }

        holder.cbComplete.setChecked(t.getStatus() == 1);

        DatabaseHelper db = new DatabaseHelper(context);

        holder.cbComplete.setOnCheckedChangeListener((buttonView, isChecked) -> {
            t.setStatus(isChecked ? 1 : 0);
            db.updateTask(t);
        });

        holder.itemView.setOnLongClickListener(v -> {
            Intent intent = new Intent(context, FocusTimerActivity.class);
            intent.putExtra("taskId", t.getId());
            context.startActivity(intent);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }
}