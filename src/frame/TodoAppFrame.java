package frame;

import model.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class TodoAppFrame extends JFrame {
    private final DefaultListModel<Task> taskListModel;

    private final JList<Task> taskList;
    private final JTextField taskInputField;
    private final JComboBox<Priority> priorityComboBox;

    public TodoAppFrame() {
        setTitle("TODO List App");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JPanel contentPane = (JPanel) getContentPane();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));

        taskListModel = new DefaultListModel<>();
        taskList = new JList<>(taskListModel);
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(taskList);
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

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(new EmptyBorder(0, 10, 0, 0));

        JButton editTaskButton = new JButton("Edit Selected");
        JButton deleteTaskButton = new JButton("Delete Selected");
        JButton completeTaskButton = new JButton("Mark as Complete");

        Dimension buttonSize = new Dimension(150, 30);
        editTaskButton.setPreferredSize(buttonSize);
        deleteTaskButton.setPreferredSize(buttonSize);
        completeTaskButton.setPreferredSize(buttonSize);
        editTaskButton.setMaximumSize(buttonSize);
        deleteTaskButton.setMaximumSize(buttonSize);
        completeTaskButton.setMaximumSize(buttonSize);

        buttonPanel.add(editTaskButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        buttonPanel.add(deleteTaskButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        buttonPanel.add(completeTaskButton);

        add(buttonPanel, BorderLayout.EAST);

        addTaskButton.addActionListener(e -> addTask());
        editTaskButton.addActionListener(e -> editTask());
        deleteTaskButton.addActionListener(e -> deleteTask());
        completeTaskButton.addActionListener(e -> completeTask());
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
        taskListModel.addElement(newTask);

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

        Task selectedTask = taskListModel.getElementAt(selectedIndex);

        String newDescription = JOptionPane.showInputDialog(this,
                "Edit Task Description:",
                selectedTask.getDescription());

        if (newDescription != null && !newDescription.trim().isEmpty()) {
            selectedTask.setDescription(newDescription.trim());

            taskListModel.set(selectedIndex, selectedTask);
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
            taskListModel.remove(selectedIndex);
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

        Task selectedTask = taskListModel.getElementAt(selectedIndex);

        if (selectedTask.isComplete()) {
            JOptionPane.showMessageDialog(this,
                    "This task is already marked as complete.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        selectedTask.setComplete(true);

        taskListModel.set(selectedIndex, selectedTask);
    }
}