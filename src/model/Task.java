package model;

import java.io.Serializable;

public class Task implements Serializable {
    private int id;
    private String description;
    private Priority priority;
    private boolean isComplete;

    public Task(String description, Priority priority) {
        this.id = -1;
        this.description = description;
        this.priority = priority;
        this.isComplete = false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public boolean isComplete() {
        return isComplete;
    }

    public void setComplete(boolean isComplete) {
        this.isComplete = isComplete;
    }

    @Override
    public String toString() {
        String status = isComplete ? "[Done]" : "[Pending]";
        return String.format("%s %s (%s)", status, description, priority);
    }
}