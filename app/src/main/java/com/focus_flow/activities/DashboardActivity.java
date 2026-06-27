package com.focus_flow.activities;

import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.focus_flow.R;
import com.focus_flow.database.DatabaseHelper;
import com.focus_flow.models.Task;

import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    TextView tvTotal, tvCompleted, tvPending, tvHighPriority, tvScore;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        tvTotal = findViewById(R.id.tvTotal);
        tvCompleted = findViewById(R.id.tvCompleted);
        tvPending = findViewById(R.id.tvPending);
        tvHighPriority = findViewById(R.id.tvHighPriority);
        tvScore = findViewById(R.id.tvScore);
        progressBar = findViewById(R.id.progressBar);

        loadDashboard();
    }

    private void loadDashboard() {
        DatabaseHelper db = new DatabaseHelper(this);
        List<Task> tasks = db.getAllTasks();

        int total = tasks.size();
        int completed = 0;
        int highPriorityPending = 0;

        for (Task t : tasks) {
            if (t.getStatus() == 1) {
                completed++;
            } else {
                if (t.getPriority().equals("High")) {
                    highPriorityPending++;
                }
            }
        }

        int pending = total - completed;

        // Completion %
        int completionRate = total == 0 ? 0 : (completed * 100 / total);

        // Productivity Score
        int score = (int)(completionRate * 0.6 + (highPriorityPending == 0 ? 40 : 0));

        // Set UI
        tvTotal.setText("Total Tasks: " + total);
        tvCompleted.setText("Completed: " + completed);
        tvPending.setText("Pending: " + pending);
        tvHighPriority.setText("High Priority Pending: " + highPriorityPending);

        progressBar.setProgress(completionRate);
        tvScore.setText("Productivity Score: " + score + "/100");
    }
}