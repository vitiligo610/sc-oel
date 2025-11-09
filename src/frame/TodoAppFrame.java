package frame;

import model.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;

public class TodoAppFrame extends JFrame {
    private final ArrayList<Task> allTasks;
    private final DefaultListModel<Task> displayListModel;

    private final JList<Task> taskList;
    private final JTextField taskInputField;
    private final JComboBox<Priority> priorityComboBox;
    private final JComboBox<String> filterPriorityComboBox;
    private final JComboBox<String> filterCompletionComboBox;

    private final JScrollPane scrollPane;
    private final JLabel emptyListLabel;

    public TodoAppFrame() {
        setTitle("TODO List App");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JPanel contentPane = (JPanel) getContentPane();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));

        allTasks = new ArrayList<>();
        displayListModel = new DefaultListModel<>();
        taskList = new JList<>(displayListModel);
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        scrollPane = new JScrollPane(taskList);

        emptyListLabel = new JLabel("No items found.");
        emptyListLabel.setHorizontalAlignment(SwingConstants.CENTER);
        emptyListLabel.setFont(new Font("Arial", Font.ITALIC, 16));
        emptyListLabel.setForeground(Color.GRAY);

        add(scrollPane, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout(10, 10));
        taskInputField = new JTextField();
        priorityComboBox = new JComboBox<>(Priority.values());
        JButton addTaskButton = new JButton("Add Task");

        inputPanel.add(new JLabel("Task:"), BorderLayout.WEST);
        inputPanel.add(taskInputField, BorderLayout.CENTER);
        inputPanel.add(priorityComboBox, BorderLayout.EAST);
        inputPanel.add(addTaskButton, BorderLayout.SOUTH);

        inputPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        add(inputPanel, BorderLayout.SOUTH);

        JPanel eastPanel = new JPanel();
        eastPanel.setLayout(new BoxLayout(eastPanel, BoxLayout.Y_AXIS));
        eastPanel.setBorder(new EmptyBorder(0, 10, 0, 0));

        JPanel filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filters"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 0, 2, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        filterPriorityComboBox = new JComboBox<>(new String[]{"All Priorities", "High", "Medium", "Low"});
        filterCompletionComboBox = new JComboBox<>(new String[]{"All Status", "Completed", "Pending"});

        gbc.gridx = 0; gbc.gridy = 0;
        filterPanel.add(new JLabel("By Priority:"), gbc);
        gbc.gridy = 1;
        filterPanel.add(filterPriorityComboBox, gbc);
        gbc.gridy = 2;
        filterPanel.add(new JLabel("By Status:"), gbc);
        gbc.gridy = 3;
        filterPanel.add(filterCompletionComboBox, gbc);

        filterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        eastPanel.add(filterPanel);
        eastPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel actionButtonPanel = new JPanel();
        actionButtonPanel.setLayout(new BoxLayout(actionButtonPanel, BoxLayout.Y_AXIS));
        actionButtonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton editTaskButton = new JButton("Edit Selected");
        JButton deleteTaskButton = new JButton("Delete Selected");
        JButton completeTaskButton = new JButton("Mark as Complete");

        Dimension buttonSize = new Dimension(150, 30);

        editTaskButton.setMaximumSize(buttonSize);
        deleteTaskButton.setMaximumSize(buttonSize);
        completeTaskButton.setMaximumSize(buttonSize);
        editTaskButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        deleteTaskButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        completeTaskButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        actionButtonPanel.add(editTaskButton);
        actionButtonPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        actionButtonPanel.add(deleteTaskButton);
        actionButtonPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        actionButtonPanel.add(completeTaskButton);

        eastPanel.add(actionButtonPanel);
        eastPanel.add(Box.createVerticalGlue());

        add(eastPanel, BorderLayout.EAST);

        addTaskButton.addActionListener(e -> addTask());
        editTaskButton.addActionListener(e -> editTask());
        deleteTaskButton.addActionListener(e -> deleteTask());
        completeTaskButton.addActionListener(e -> completeTask());

        filterPriorityComboBox.addActionListener(e -> refreshTaskList());
        filterCompletionComboBox.addActionListener(e -> refreshTaskList());

        refreshTaskList();
    }

    private void refreshTaskList() {
        String priorityFilter = filterPriorityComboBox.getSelectedItem() != null ? (String) filterPriorityComboBox.getSelectedItem() : "All Priorities";
        String completionFilter = filterCompletionComboBox.getSelectedItem() != null ? (String) filterCompletionComboBox.getSelectedItem() : "All Status";

        displayListModel.clear();

        for (Task task : allTasks) {
            boolean priorityMatch = false;
            boolean completionMatch = false;

            if (priorityFilter.equals("All Priorities")) {
                priorityMatch = true;
            } else if (priorityFilter.equalsIgnoreCase(task.getPriority().toString())) {
                priorityMatch = true;
            }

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

    private void addTask() {
        String description = taskInputField.getText().trim();
        Priority priority = (Priority) priorityComboBox.getSelectedItem();

        if (description.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a task description.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Task newTask = new Task(description, priority);
        allTasks.add(newTask);
        refreshTaskList();

        taskInputField.setText("");
    }

    private void editTask() {
        int selectedIndex = taskList.getSelectedIndex();

        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a task to edit.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Task selectedTask = displayListModel.getElementAt(selectedIndex);

        String newDescription = JOptionPane.showInputDialog(this,
                "Edit Task Description:",
                selectedTask.getDescription());

        if (newDescription != null && !newDescription.trim().isEmpty()) {
            selectedTask.setDescription(newDescription.trim());

            refreshTaskList();
        }
    }

    private void deleteTask() {
        int selectedIndex = taskList.getSelectedIndex();

        if (selectedIndex == -1) {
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
            allTasks.remove(selectedIndex);
            refreshTaskList();
        }
    }

    private void completeTask() {
        int selectedIndex = taskList.getSelectedIndex();

        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a task to mark as complete.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Task selectedTask = displayListModel.getElementAt(selectedIndex);

        if (selectedTask.isComplete()) {
            JOptionPane.showMessageDialog(this,
                    "This task is already marked as complete.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        selectedTask.setComplete(true);

        allTasks.set(selectedIndex, selectedTask);
        refreshTaskList();
    }
}