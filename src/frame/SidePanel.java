package frame;

import model.Category;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class SidePanel extends JPanel {
    private final JComboBox<String> filterPriorityComboBox;
    private final JComboBox<String> filterCompletionComboBox;
    private final JComboBox<Category> filterCategoryComboBox;

    public SidePanel(ActionListener filterListener, ActionListener editListener,
                     ActionListener deleteListener, ActionListener completeListener) {

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(0, 10, 0, 0));

        JPanel filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filters"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 0, 2, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        filterPriorityComboBox = new JComboBox<>(new String[]{"All Priorities", "High", "Medium", "Low"});
        filterCompletionComboBox = new JComboBox<>(new String[]{"All Status", "Completed", "Pending"});
        filterCategoryComboBox = new JComboBox<>();

        gbc.gridx = 0;
        gbc.gridy = 0; filterPanel.add(new JLabel("By Priority:"), gbc);
        gbc.gridy = 1; filterPanel.add(filterPriorityComboBox, gbc);
        gbc.gridy = 2; filterPanel.add(new JLabel("By Status:"), gbc);
        gbc.gridy = 3; filterPanel.add(filterCompletionComboBox, gbc);
        gbc.gridy = 4; filterPanel.add(new JLabel("By Category:"), gbc);
        gbc.gridy = 5; filterPanel.add(filterCategoryComboBox, gbc);

        filterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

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

        add(filterPanel);
        add(Box.createRigidArea(new Dimension(0, 15)));
        add(actionButtonPanel);
        add(Box.createVerticalGlue());

        filterPriorityComboBox.addActionListener(filterListener);
        filterCompletionComboBox.addActionListener(filterListener);
        filterCategoryComboBox.addActionListener(filterListener);

        editTaskButton.addActionListener(editListener);
        deleteTaskButton.addActionListener(deleteListener);
        completeTaskButton.addActionListener(completeListener);
    }

    public String getPriorityFilter() {
        return filterPriorityComboBox.getSelectedItem() != null ? (String) filterPriorityComboBox.getSelectedItem() : "All Priorities";
    }

    public String getCompletionFilter() {
        return filterCompletionComboBox.getSelectedItem() != null ? (String) filterCompletionComboBox.getSelectedItem() : "All Status";
    }

    public Category getCategoryFilter() {
        return (Category) filterCategoryComboBox.getSelectedItem();
    }

    public void updateCategories(List<Category> categories) {
        filterCategoryComboBox.removeAllItems();
        filterCategoryComboBox.addItem(null);

        filterCategoryComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == null) {
                    setText("All Categories");
                }
                return this;
            }
        });

        for (Category c : categories) {
            filterCategoryComboBox.addItem(c);
        }
    }
}