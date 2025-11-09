package frame;

import data.DatabaseManager;
import model.Category;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CategoryManagerDialog extends JDialog {
    private final DatabaseManager dbManager;
    private final DefaultListModel<Category> listModel;
    private final JList<Category> categoryList;

    private final Runnable onCategoriesUpdated;

    public CategoryManagerDialog(Frame owner, DatabaseManager dbManager, Runnable onCategoriesUpdated) {
        super(owner, "Manage Categories", true);
        this.dbManager = dbManager;
        this.onCategoriesUpdated = onCategoriesUpdated;
        this.listModel = new DefaultListModel<>();

        setSize(300, 400);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JPanel panel = (JPanel)getContentPane();
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        categoryList = new JList<>(listModel);
        add(new JScrollPane(categoryList), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        JButton addButton = new JButton("Add");
        JButton deleteButton = new JButton("Delete");
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);

        add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addCategory());
        deleteButton.addActionListener(e -> deleteCategory());

        loadCategories();
    }

    private void loadCategories() {
        listModel.clear();
        List<Category> categories = dbManager.loadCategories();
        for (Category c : categories) {
            listModel.addElement(c);
        }
    }

    private void addCategory() {
        String name = JOptionPane.showInputDialog(this, "Enter category name:", "Add Category", JOptionPane.PLAIN_MESSAGE);
        if (name != null && !name.trim().isEmpty()) {
            dbManager.addCategory(name.trim());
            loadCategories();
            onCategoriesUpdated.run();
        }
    }

    private void deleteCategory() {
        Category selected = categoryList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a category to delete.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Delete category '" + selected.getName() + "'?\nTasks in this category will be uncategorized.",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            dbManager.deleteCategory(selected);
            loadCategories();
            onCategoriesUpdated.run();
        }
    }
}