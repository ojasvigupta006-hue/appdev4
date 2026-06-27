package com.focus_flow.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.focus_flow.R;
import com.focus_flow.database.DatabaseHelper;
import com.focus_flow.models.Task;
import java.util.List;

// ✅ ADDED
import android.graphics.drawable.LayerDrawable;
import android.graphics.PorterDuff;
import android.content.SharedPreferences;

public class FocusTimerActivity extends AppCompatActivity {

    TextView tvTaskName, tvTimerDisplay, tvPhaseLabel;
    TextView chipWork, chipShort, chipLong;
    ImageButton btnPlayPause, btnReset, btnSkip;
    View[] cycleDots = new View[4];
    TextView tvSessions, tvFocused, tvStreak;
    ProgressBar timerRing;

    CountDownTimer countDownTimer;
    boolean isRunning = false;

    static final long WORK_DURATION  = 25 * 60 * 1000L;
    static final long SHORT_DURATION =  5 * 60 * 1000L;
    static final long LONG_DURATION  = 15 * 60 * 1000L;

    enum Mode { WORK, SHORT_BREAK, LONG_BREAK }
    Mode currentMode = Mode.WORK;

    long timeLeftMs = WORK_DURATION;
    int sessionsCompleted = 0;
    int minutesFocused = 0;
    int cyclePosition = 0;

    Task selectedTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_focus_timer);

        tvTaskName     = findViewById(R.id.tvTaskName);
        tvTimerDisplay = findViewById(R.id.tvTimerDisplay);
        tvPhaseLabel   = findViewById(R.id.tvPhaseLabel);
        chipWork       = findViewById(R.id.chipWork);
        chipShort      = findViewById(R.id.chipShort);
        chipLong       = findViewById(R.id.chipLong);
        btnPlayPause   = findViewById(R.id.btnPlayPause);
        btnReset       = findViewById(R.id.btnReset);
        btnSkip        = findViewById(R.id.btnSkip);
        tvSessions     = findViewById(R.id.tvSessions);
        tvFocused      = findViewById(R.id.tvFocused);
        tvStreak       = findViewById(R.id.tvStreak);
        timerRing = findViewById(R.id.timerRing);

        cycleDots[0] = findViewById(R.id.dot0);
        cycleDots[1] = findViewById(R.id.dot1);
        cycleDots[2] = findViewById(R.id.dot2);
        cycleDots[3] = findViewById(R.id.dot3);

        int taskId = getIntent().getIntExtra("taskId", -1);
        if (taskId != -1) {
            DatabaseHelper db = new DatabaseHelper(this);
            for (Task t : db.getAllTasks()) {
                if (t.getId() == taskId) { selectedTask = t; break; }
            }
        }
        updateTaskChip();

        findViewById(R.id.layoutTaskChip).setOnClickListener(v -> showTaskPicker());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        chipWork.setOnClickListener(v  -> switchMode(Mode.WORK));
        chipShort.setOnClickListener(v -> switchMode(Mode.SHORT_BREAK));
        chipLong.setOnClickListener(v  -> switchMode(Mode.LONG_BREAK));

        btnPlayPause.setOnClickListener(v -> {
            if (isRunning) pauseTimer(); else startTimer();
        });

        btnReset.setOnClickListener(v -> resetTimer());
        btnSkip.setOnClickListener(v  -> skipSession());

        updateDisplay();
        updateCycleDots();
    }

    private void startTimer() {
        isRunning = true;
        btnPlayPause.setImageResource(R.drawable.ic_pause);

        countDownTimer = new CountDownTimer(timeLeftMs, 1000) {

            @Override public void onTick(long ms) {
                timeLeftMs = ms;

                int progress = (int)((timeLeftMs * 100) / getDuration());
                timerRing.setProgress(progress);

                if (currentMode == Mode.WORK) {
                    minutesFocused = (int)((getDuration() - ms) / 60000);
                    tvFocused.setText(String.valueOf(minutesFocused));
                }

                updateDisplay();
            }

            @Override public void onFinish() {
                isRunning = false;
                btnPlayPause.setImageResource(R.drawable.ic_play);

                //ADDED
                if (currentMode == Mode.WORK) {
                    recordCompletedSession();
                }

                onSessionComplete();
            }
        }.start();
    }

    private void pauseTimer() {
        isRunning = false;
        if (countDownTimer != null) countDownTimer.cancel();
        btnPlayPause.setImageResource(R.drawable.ic_play);
    }

    private void resetTimer() {
        pauseTimer();
        timeLeftMs = getDuration();
        updateDisplay();
    }

    private void skipSession() {
        pauseTimer();

        //ADDED
        if (currentMode == Mode.WORK) {
            recordSkippedSession();
        }

        onSessionComplete();
    }

    private void onSessionComplete() {
        if (currentMode == Mode.WORK) {
            sessionsCompleted++;
            tvSessions.setText(String.valueOf(sessionsCompleted));
            cyclePosition = Math.min(cyclePosition + 1, 4);
            updateCycleDots();

            switchMode(cyclePosition >= 4 ? Mode.LONG_BREAK : Mode.SHORT_BREAK);
            if (cyclePosition >= 4) cyclePosition = 0;

        } else {
            switchMode(Mode.WORK);
        }
    }

    private void switchMode(Mode mode) {
        pauseTimer();
        currentMode = mode;
        timeLeftMs = getDuration();
        updateModeChips();
        updateDisplay();

        int modeColor;

        switch (mode) {
            case SHORT_BREAK:
                modeColor = 0xFF50E898;
                break;
            case LONG_BREAK:
                modeColor = 0xFF7B9EFF;
                break;
            default:
                modeColor = 0xFFFF6B8A;
                break;
        }

        LayerDrawable ld = (LayerDrawable) timerRing.getProgressDrawable();
        ld.findDrawableByLayerId(android.R.id.progress)
                .setColorFilter(modeColor, PorterDuff.Mode.SRC_IN);
    }

    private long getDuration() {
        switch (currentMode) {
            case SHORT_BREAK: return SHORT_DURATION;
            case LONG_BREAK:  return LONG_DURATION;
            default:          return WORK_DURATION;
        }
    }

    private void updateDisplay() {
        long secs  = timeLeftMs / 1000;
        long mins  = secs / 60;
        long secsR = secs % 60;
        tvTimerDisplay.setText(String.format("%02d:%02d", mins, secsR));

        switch (currentMode) {
            case SHORT_BREAK: tvPhaseLabel.setText("SHORT BREAK"); break;
            case LONG_BREAK:  tvPhaseLabel.setText("LONG BREAK");  break;
            default:          tvPhaseLabel.setText("WORK SESSION"); break;
        }
    }

    private void updateModeChips() {
        chipWork.setAlpha(currentMode == Mode.WORK        ? 1f : 0.35f);
        chipShort.setAlpha(currentMode == Mode.SHORT_BREAK ? 1f : 0.35f);
        chipLong.setAlpha(currentMode == Mode.LONG_BREAK   ? 1f : 0.35f);
    }

    private void updateCycleDots() {
        for (int i = 0; i < 4; i++) {
            if (i < cyclePosition)      cycleDots[i].setBackgroundResource(R.drawable.dot_done);
            else if (i == cyclePosition) cycleDots[i].setBackgroundResource(R.drawable.dot_active);
            else                         cycleDots[i].setBackgroundResource(R.drawable.dot_pending);
        }
    }

    private void updateTaskChip() {
        tvTaskName.setText(selectedTask != null ? selectedTask.getTitle() : "No task selected");
    }

    private void showTaskPicker() {
        DatabaseHelper db = new DatabaseHelper(this);
        List<Task> tasks = db.getAllTasks();
        String[] titles = new String[tasks.size()];

        for (int i = 0; i < tasks.size(); i++) {
            titles[i] = tasks.get(i).getTitle();
        }

        new android.app.AlertDialog.Builder(this)
                .setTitle("Choose a task")
                .setItems(titles, (d, which) -> {
                    selectedTask = tasks.get(which);
                    updateTaskChip();
                }).show();
    }

    //ADDED METHODS
    private void recordSkippedSession() {
        SharedPreferences prefs = getSharedPreferences("focus_prefs", MODE_PRIVATE);
        int current = prefs.getInt("skipped_sessions", 0);
        prefs.edit().putInt("skipped_sessions", current + 1).apply();
    }

    private void recordCompletedSession() {
        SharedPreferences prefs = getSharedPreferences("focus_prefs", MODE_PRIVATE);
        int current = prefs.getInt("skipped_sessions", 0);
        prefs.edit().putInt("skipped_sessions", Math.max(0, current - 1)).apply();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}