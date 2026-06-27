package com.focus_flow.models;

public class Task {

    private int id;
    private String title;
    private String deadline;
    private String priority;
    private String category;
    private int status;

    public Task() {}

    public Task(int id, String title, String deadline, String priority, String category, int status) {
        this.id = id;
        this.title = title;
        this.deadline = deadline;
        this.priority = priority;
        this.category = category;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
}