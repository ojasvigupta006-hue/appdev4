package com.focus_flow.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.focus_flow.R;
import com.focus_flow.database.DatabaseHelper;
import com.focus_flow.models.Task;

import java.util.Calendar;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import java.text.SimpleDateFormat;
import java.util.Date;

public class AddTaskActivity extends AppCompatActivity {

    EditText etTitle;
    Spinner spCategory;
    Button btnSave;
    LinearLayout etDeadline;
    EditText etDeadlineText;

    TextView chipHigh, chipMedium, chipLow;
    String selectedPriority = "High"; // default

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        etTitle        = findViewById(R.id.etTitle);
        etDeadline     = findViewById(R.id.etDeadline);
        etDeadlineText = findViewById(R.id.etDeadlineText);
        spCategory     = findViewById(R.id.spCategory);
        btnSave        = findViewById(R.id.btnSave);

        chipHigh   = findViewById(R.id.chipHigh);
        chipMedium = findViewById(R.id.chipMedium);
        chipLow    = findViewById(R.id.chipLow);

        // Category spinner
        String[] categories = {"Study", "Health", "Personal"};
        spCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories));

        // Set HIGH selected by default
        selectChip(chipHigh, "High");

        // Chip click listeners
        chipHigh.setOnClickListener(v-> selectChip(chipHigh,   "High"));
        chipMedium.setOnClickListener(v-> selectChip(chipMedium, "Medium"));
        chipLow.setOnClickListener(v-> selectChip(chipLow,    "Low"));

        // Date picker
        etDeadline.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                month++;
                String date = year + "-" +
                        String.format("%02d", month) + "-" +
                        String.format("%02d", dayOfMonth);
                etDeadlineText.setText(date);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Save task
        btnSave.setOnClickListener(v -> {
            String title    = etTitle.getText().toString().trim();
            String deadline = etDeadlineText.getText().toString().trim();
            String category = spCategory.getSelectedItem().toString();

            if (title.isEmpty() || deadline.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Task task = new Task();
            task.setTitle(title);
            task.setDeadline(deadline);
            task.setPriority(selectedPriority); // ← uses chip selection
            task.setCategory(category);
            task.setStatus(0);

            DatabaseHelper db = new DatabaseHelper(this);
            db.insertTask(task);

            Toast.makeText(this, "Task Saved!", Toast.LENGTH_SHORT).show();
            finish();

            try {
                long triggerTime = System.currentTimeMillis() + 5000;
                Intent intent = new Intent(this, com.focus_flow.receivers.ReminderReceiver.class);
                intent.putExtra("title", title);

                PendingIntent pendingIntent = PendingIntent.getBroadcast(
                        this,
                        (int) System.currentTimeMillis(),
                        intent,
                        PendingIntent.FLAG_IMMUTABLE
                );

                AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void selectChip(TextView selected, String priority) {
        selectedPriority = priority;

        // Reset all chips to dim/unselected look
        resetChip(chipHigh,   "#FF6B8A", "#3D1020", "#1A0008");
        resetChip(chipMedium, "#FFB84D", "#3D2800", "#1A1000");
        resetChip(chipLow,    "#50E898", "#0A3020", "#081A10");

        // Highlight the selected one with a brighter border + bg
        highlightChip(selected, priority);
    }

    private void resetChip(TextView chip, String textColor, String bgColor, String dimBg) {
        chip.setTextColor(Color.parseColor(textColor));
        chip.setAlpha(0.4f); // dimmed when not selected
    }

    private void highlightChip(TextView chip, String priority) {
        chip.setAlpha(1.0f); // full opacity when selected
        // The background drawable already has the right color per chip,
        // alpha handles the selected/unselected visual difference
    }
}