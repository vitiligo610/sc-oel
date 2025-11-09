package frame;

import data.DatabaseManager;
import model.Priority;
import model.Task;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TodoAppFrame extends JFrame {
    private final List<Task> allTasks;
    private final DefaultListModel<Task> displayListModel;
    private final DatabaseManager dbManager;

    private final JList<Task> taskList;
    private final JScrollPane scrollPane;
    private final JLabel emptyListLabel;

    private final InputPanel inputPanel;
    private final SidePanel sidePanel;

    public TodoAppFrame() {
        setTitle("TODO List App");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel contentPane = (JPanel) getContentPane();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));

        dbManager = new DatabaseManager();
        allTasks = new ArrayList<>(dbManager.loadTasks());
        displayListModel = new DefaultListModel<>();

        taskList = new JList<>(displayListModel);
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scrollPane = new JScrollPane(taskList);
        emptyListLabel = new JLabel("No items found.");
        emptyListLabel.setHorizontalAlignment(SwingConstants.CENTER);
        emptyListLabel.setFont(new Font("Arial", Font.ITALIC, 16));
        emptyListLabel.setForeground(Color.GRAY);

        inputPanel = new InputPanel(this::addTask);

        sidePanel = new SidePanel(
                e -> refreshTaskList(),
                e -> editTask(),
                e -> deleteTask(),
                e -> completeTask()
        );

        add(scrollPane, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);
        add(sidePanel, BorderLayout.EAST);

        refreshTaskList();
    }

    private void refreshTaskList() {
        String priorityFilter = sidePanel.getPriorityFilter();
        String completionFilter = sidePanel.getCompletionFilter();

        displayListModel.clear();

        for (Task task : allTasks) {
            boolean priorityMatch = priorityFilter.equals("All Priorities") || priorityFilter.equalsIgnoreCase(task.getPriority().toString());

            boolean completionMatch = false;
            if (completionFilter.equals("All Status")) {
                completionMatch = true;
            } else if (completionFilter.equals("Completed") && task.isComplete()) {
                completionMatch = true;
            } else if (completionFilter.equals("Pending") && !task.isComplete()) {
                completionMatch = true;
            }

            if (priorityMatch && completionMatch) {
                displayListModel.addElement(task);
            }
        }

        if (displayListModel.isEmpty()) {
            scrollPane.setViewportView(emptyListLabel);
        } else {
            scrollPane.setViewportView(taskList);
        }
    }

    private void addTask(String description, Priority priority) {
        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a task description.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Task newTask = new Task(description, priority);
        dbManager.addTask(newTask);
        allTasks.add(newTask);
        refreshTaskList();

        inputPanel.clearInput();
    }

    private void editTask() {
        Task selectedTask = taskList.getSelectedValue();

        if (selectedTask == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a task to edit.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String newDescription = JOptionPane.showInputDialog(this,
                "Edit Task Description:",
                selectedTask.getDescription());

        if (newDescription != null && !newDescription.trim().isEmpty()) {
            selectedTask.setDescription(newDescription.trim());
            dbManager.updateTask(selectedTask);
            refreshTaskList();
        }
    }

    private void deleteTask() {
        Task selectedTask = taskList.getSelectedValue();

        if (selectedTask == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a task to delete.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this task?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            allTasks.remove(selectedTask);
            dbManager.deleteTask(selectedTask);
            refreshTaskList();
        }
    }

    private void completeTask() {
        Task selectedTask = taskList.getSelectedValue();

        if (selectedTask == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select a task to mark as complete.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (selectedTask.isComplete()) {
            JOptionPane.showMessageDialog(this,
                    "This task is already marked as complete.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        selectedTask.setComplete(true);
        dbManager.updateTask(selectedTask);

        refreshTaskList();
    }
}