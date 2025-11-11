package frame;

import data.DatabaseManager;
import model.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TodoAppFrame extends JFrame {
    private List<Task> allTasks;
    private List<Category> allCategories;
    private final DefaultListModel<Task> displayListModel;
    private final DatabaseManager dbManager;

    private final JList<Task> taskList;
    private final JScrollPane scrollPane;
    private final JLabel emptyListLabel;

    private final InputPanel inputPanel;
    private final SidePanel sidePanel;

    public TodoAppFrame() {
        setTitle("TODO List App");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel contentPane = (JPanel) getContentPane();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));

        dbManager = new DatabaseManager();
        allTasks = new ArrayList<>();
        allCategories = new ArrayList<>();
        displayListModel = new DefaultListModel<>();

        taskList = new JList<>(displayListModel);
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.setCellRenderer(new TaskCellRenderer());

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

        JMenuBar menuBar = new JMenuBar();
        JMenu manageMenu = new JMenu("Manage");
        JMenuItem categoriesItem = new JMenuItem("Categories...");

        categoriesItem.addActionListener(e -> openCategoryManager());

        manageMenu.add(categoriesItem);
        menuBar.add(manageMenu);
        setJMenuBar(menuBar);

        refreshAllDataAndUI();
    }

    private void openCategoryManager() {
        CategoryManagerDialog dialog = new CategoryManagerDialog(
                this,
                dbManager,
                this::refreshAllDataAndUI
        );
        dialog.setVisible(true);
    }

    private void refreshAllDataAndUI() {
        allCategories = dbManager.loadCategories();
        allTasks = dbManager.loadTasks();

        inputPanel.updateCategories(allCategories);
        sidePanel.updateCategories(allCategories);

        refreshTaskList();
    }

    private void refreshTaskList() {
        String priorityFilter = sidePanel.getPriorityFilter();
        String completionFilter = sidePanel.getCompletionFilter();
        Category categoryFilter = sidePanel.getCategoryFilter();

        displayListModel.clear();

        for (Task task : allTasks) {
            boolean priorityMatch = "All Priorities".equals(priorityFilter) ||
                    priorityFilter.equalsIgnoreCase(task.getPriority().toString());

            boolean completionMatch = "All Status".equals(completionFilter) ||
                    ("Completed".equals(completionFilter) && task.isComplete()) ||
                    ("Pending".equals(completionFilter) && !task.isComplete());

            boolean categoryMatch;
            if (categoryFilter == null) {
                categoryMatch = true;
            } else {
                categoryMatch = categoryFilter.equals(task.getCategory());
            }

            if (priorityMatch && completionMatch && categoryMatch) {
                displayListModel.addElement(task);
            }
        }

        if (displayListModel.isEmpty()) {
            scrollPane.setViewportView(emptyListLabel);
        } else {
            scrollPane.setViewportView(taskList);
        }
    }

    private void addTask(String description, Priority priority, Category category) {
        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a task description.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Task newTask = new Task(description, priority);
        newTask.setCategory(category);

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