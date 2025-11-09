package model;

import java.io.Serializable;

public class Task implements Serializable {
    private int id;
    private String description;
    private Priority priority;
    private boolean isComplete;
    private Category category;

    public Task(String description, Priority priority) {
        this.id = -1;
        this.description = description;
        this.priority = priority;
        this.isComplete = false;
        this.category = null;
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

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    @Override
    public String toString() {
        String status = isComplete ? "[Done]" : "[Pending]";
        String cat = (category != null) ? "[" + category.getName() + "]" : "[No Category]";
        return String.format("%s %s %s (%s)", status, cat, description, priority);
    }
}