package frame;

import model.Priority;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class InputPanel extends JPanel {
    @FunctionalInterface
    public interface TaskAddListener {
        void onTaskAdd(String description, Priority priority);
    }

    private final JTextField taskInputField;
    private final JComboBox<Priority> priorityComboBox;

    public InputPanel(TaskAddListener listener) {
        super(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 0, 0, 0));

        taskInputField = new JTextField();
        priorityComboBox = new JComboBox<>(Priority.values());
        JButton addTaskButton = new JButton("Add Task");

        add(new JLabel("Task:"), BorderLayout.WEST);
        add(taskInputField, BorderLayout.CENTER);
        add(priorityComboBox, BorderLayout.EAST);
        add(addTaskButton, BorderLayout.SOUTH);

        addTaskButton.addActionListener(e -> {
            String description = taskInputField.getText().trim();
            Priority priority = (Priority) priorityComboBox.getSelectedItem();

            listener.onTaskAdd(description, priority);
        });
    }

    public void clearInput() {
        taskInputField.setText("");
    }
}
