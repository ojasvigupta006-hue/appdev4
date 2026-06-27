package com.focus_flow.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.focus_flow.R;
import com.focus_flow.adapters.TaskAdapter;
import com.focus_flow.database.DatabaseHelper;
import com.focus_flow.models.Task;
import com.focus_flow.utils.PriorityEngine;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.List;
import java.util.Map;

public class HomeActivity extends AppCompatActivity {

    RecyclerView rvUrgent, rvUpcoming;
    TextView tvSuggestion;
    ExtendedFloatingActionButton btnAddTask;
    LinearLayout btnDashboard;

    TextView tvLoadTitle, tvLoadDesc, tvLoadScore, tvLoadIcon, tvShowAll;
    ProgressBar loadProgressBar;
    boolean showingDeferred = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        rvUrgent = findViewById(R.id.rvUrgent);
        rvUpcoming = findViewById(R.id.rvUpcoming);
        tvSuggestion = findViewById(R.id.tvSuggestion);
        btnAddTask = findViewById(R.id.btnAddTask);
        btnDashboard = findViewById(R.id.btnDashboard); // ✅ FIXED

        //  Add Task
        btnAddTask.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, AddTaskActivity.class));
        });

        // Dashboard
        btnDashboard.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, DashboardActivity.class));
        });

        loadTasks();
    }

    private void loadTasks() {
        DatabaseHelper db = new DatabaseHelper(this);
        List<Task> tasks = db.getAllTasks();

        // Classify tasks
        Map<String, List<Task>> result = PriorityEngine.classifyTasks(tasks);

        List<Task> urgentList = result.get("urgent");
        List<Task> upcomingList = result.get("upcoming");

        // Recycler setup
        rvUrgent.setLayoutManager(new LinearLayoutManager(this));
        rvUpcoming.setLayoutManager(new LinearLayoutManager(this));

        rvUrgent.setAdapter(new TaskAdapter(this, urgentList));
        rvUpcoming.setAdapter(new TaskAdapter(this, upcomingList));

        rvUrgent.setLayoutAnimation(
                AnimationUtils.loadLayoutAnimation(this, R.anim.layout_anim)
        );

        rvUpcoming.setLayoutAnimation(
                AnimationUtils.loadLayoutAnimation(this, R.anim.layout_anim)
        );

        // Suggestion text
        if (urgentList.size() > 0) {
            tvSuggestion.setText("⚠ You have " + urgentList.size() + " urgent tasks!");
        } else {
            tvSuggestion.setText("🔥 You’re all caught up. Keep going!");
        }

        // Counts
        TextView tvUrgentCount = findViewById(R.id.tvUrgentCount);
        TextView tvUpcomingCount = findViewById(R.id.tvUpcomingCount);

        tvUrgentCount.setText(urgentList.size() + " tasks");
        tvUpcomingCount.setText(upcomingList.size() + " tasks");
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks(); // refresh data
    }
}