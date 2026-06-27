package com.focus_flow.utils;

import com.focus_flow.models.Task;

import java.text.SimpleDateFormat;
import java.util.*;

public class PriorityEngine {

    public static Map<String, List<Task>> classifyTasks(List<Task> tasks) {

        List<Task> urgent = new ArrayList<>();
        List<Task> upcoming = new ArrayList<>();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Date today = new Date();

        for (Task task : tasks) {

            if (task.getStatus() == 1) continue;

            try {
                Date deadline = sdf.parse(task.getDeadline());
                long diff = deadline.getTime() - today.getTime();
                long days = diff / (1000 * 60 * 60 * 24);

                if (days <= 0) {
                    urgent.add(task);
                }
                else if (task.getPriority().equals("High") && days <= 2) {
                    urgent.add(task);
                }
                else {
                    upcoming.add(task);
                }

            } catch (Exception e) {
                upcoming.add(task);
            }
        }

        Map<String, List<Task>> result = new HashMap<>();
        result.put("urgent", urgent);
        result.put("upcoming", upcoming);

        return result;
    }
}