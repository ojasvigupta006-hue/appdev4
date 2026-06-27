package com.focus_flow.utils;

import com.focus_flow.models.Task;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class CognitiveLoadEngine {

    // Score thresholds
    public static final int CALM_MAX    = 40;
    public static final int WARNING_MAX = 70;
    // above 70 = OVERLOADED

    public enum LoadState { CALM, WARNING, OVERLOADED }

    public static class LoadResult {
        public int score;
        public LoadState state;
        public String title;
        public String description;
        public List<Task> focusTasks;    // tasks to show prominently
        public List<Task> deferredTasks; // tasks to dim/hide
        public int deferredCount;

        public LoadResult(int score, LoadState state, String title,
                          String description, List<Task> focus, List<Task> deferred) {
            this.score        = score;
            this.state        = state;
            this.title        = title;
            this.description  = description;
            this.focusTasks   = focus;
            this.deferredTasks= deferred;
            this.deferredCount= deferred.size();
        }
    }

    /**
     * Calculates cognitive load score from 3 signals:
     *  1. Deadline density  — tasks due within 48 hours (weight 40)
     *  2. High priority pile — unfinished HIGH tasks       (weight 35)
     *  3. Incomplete sessions— skipped focus sessions      (weight 25)
     *
     * Returns a LoadResult with score, state, and reordered task lists.
     */
    public static LoadResult evaluate(List<Task> tasks, int skippedSessions) {

        // ── Signal 1: deadline density (0–40 pts) ──────────────────────
        int dueSoon = 0;
        long now = System.currentTimeMillis();
        long in48h = now + (48 * 60 * 60 * 1000L);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        for (Task t : tasks) {
            if (t.getStatus() == 1) continue; // skip completed
            try {
                Date deadline = sdf.parse(t.getDeadline());
                if (deadline != null && deadline.getTime() <= in48h) dueSoon++;
            } catch (Exception e) { /* skip unparseable dates */ }
        }
        // Cap at 5 tasks = max signal. Scale 0-40.
        int signal1 = (int) Math.min((dueSoon / 5.0) * 40, 40);

        // ── Signal 2: high priority pile (0–35 pts) ────────────────────
        int highPending = 0;
        for (Task t : tasks) {
            if (t.getStatus() == 0 && "High".equals(t.getPriority())) highPending++;
        }
        // Cap at 4 high-priority tasks = max signal. Scale 0-35.
        int signal2 = (int) Math.min((highPending / 4.0) * 35, 35);

        // ── Signal 3: incomplete sessions (0–25 pts) ───────────────────
        // skippedSessions passed in from SharedPreferences
        int signal3 = (int) Math.min((skippedSessions / 3.0) * 25, 25);

        // ── Final score ────────────────────────────────────────────────
        int score = signal1 + signal2 + signal3;

        // ── Classify tasks ─────────────────────────────────────────────
        java.util.List<Task> focus    = new java.util.ArrayList<>();
        java.util.List<Task> deferred = new java.util.ArrayList<>();

        for (Task t : tasks) {
            if (t.getStatus() == 1) continue; // skip completed
            boolean isHighPriority = "High".equals(t.getPriority());
            boolean isDueSoon = false;
            try {
                Date deadline = sdf.parse(t.getDeadline());
                isDueSoon = deadline != null && deadline.getTime() <= in48h;
            } catch (Exception ignored) {}

            if (score >= WARNING_MAX) {
                // Overloaded: only HIGH priority or due today
                if (isHighPriority || isDueSoon) focus.add(t);
                else deferred.add(t);
            } else if (score >= CALM_MAX) {
                // Warning: show urgent + medium, hide low
                if (isHighPriority || isDueSoon || "Medium".equals(t.getPriority()))
                    focus.add(t);
                else deferred.add(t);
            } else {
                // Calm: show everything
                focus.add(t);
            }
        }

        // ── Determine state + messaging ────────────────────────────────
        LoadState state;
        String title, desc;

        if (score <= CALM_MAX) {
            state = LoadState.CALM;
            title = "You're in the clear";
            desc  = "Manageable workload today";
        } else if (score <= WARNING_MAX) {
            state = LoadState.WARNING;
            title = "Load building up";
            desc  = "Prioritising your top tasks";
        } else {
            state = LoadState.OVERLOADED;
            title = "Overloaded — focus mode on";
            desc  = "Showing only what matters now";
        }

        return new LoadResult(score, state, title, desc, focus, deferred);
    }
}