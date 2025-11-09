package model;

public class Task {
    private String description;
    private Priority priority;
    private boolean isComplete;

    public Task(String description, Priority priority) {
        this.description = description;
        this.priority = priority;
        this.isComplete = false;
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