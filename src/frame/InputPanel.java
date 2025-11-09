package frame;

import model.Category;
import model.Priority;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class InputPanel extends JPanel {
    @FunctionalInterface
    public interface TaskAddListener {
        void onTaskAdd(String description, Priority priority, Category category);
    }

    private final JTextField taskInputField;
    private final JComboBox<Priority> priorityComboBox;
    private final JComboBox<Category> categoryComboBox;

    public InputPanel(TaskAddListener listener) {
        super(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 0, 0, 0));

        taskInputField = new JTextField();
        priorityComboBox = new JComboBox<>(Priority.values());
        categoryComboBox = new JComboBox<>(); // <-- NEW
        JButton addTaskButton = new JButton("Add Task");

        JPanel fieldsPanel = new JPanel(new BorderLayout(10, 10));
        fieldsPanel.add(taskInputField, BorderLayout.CENTER);
        fieldsPanel.add(priorityComboBox, BorderLayout.EAST);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(new JLabel("Task:"), BorderLayout.WEST);
        topPanel.add(fieldsPanel, BorderLayout.CENTER);

        JPanel categoryPanel = new JPanel(new BorderLayout(10, 10));
        categoryPanel.add(new JLabel("Category:"), BorderLayout.WEST);
        categoryPanel.add(categoryComboBox, BorderLayout.CENTER);

        setLayout(new BorderLayout(10, 10));
        add(topPanel, BorderLayout.NORTH);
        add(categoryPanel, BorderLayout.CENTER);
        add(addTaskButton, BorderLayout.SOUTH);

        addTaskButton.addActionListener(e -> {
            String description = taskInputField.getText().trim();
            Priority priority = (Priority) priorityComboBox.getSelectedItem();
            Category category = (Category) categoryComboBox.getSelectedItem();

            listener.onTaskAdd(description, priority, category);
        });
    }

    public void clearInput() {
        taskInputField.setText("");
        priorityComboBox.setSelectedIndex(0);
        categoryComboBox.setSelectedIndex(0);
    }

    public void updateCategories(List<Category> categories) {
        categoryComboBox.removeAllItems();
        categoryComboBox.addItem(null);

        for (Category c : categories) {
            categoryComboBox.addItem(c);
        }
    }
}