package data;

import model.Category;
import model.Priority;
import model.Task;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:todo_list.sqlite";

    public DatabaseManager() {
        initDatabase();
    }

    private void initDatabase() {
        String createCategoriesTable = "CREATE TABLE IF NOT EXISTS categories ("
                + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + " name TEXT NOT NULL UNIQUE"
                + ");";

        String createTasksTable = "CREATE TABLE IF NOT EXISTS tasks ("
                + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + " description TEXT NOT NULL,"
                + " priority TEXT NOT NULL,"
                + " is_complete BOOLEAN NOT NULL,"
                + " category_id INTEGER,"
                + " FOREIGN KEY(category_id) REFERENCES categories(id) ON DELETE SET NULL"
                + ");";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createCategoriesTable);
            stmt.execute(createTasksTable);
        } catch (SQLException e) {
            System.out.println("Error initializing database: " + e.getMessage());
        }
    }

    public List<Category> loadCategories() {
        String sql = "SELECT id, name FROM categories ORDER BY name";
        List<Category> categories = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {
            while (rs.next()) {
                categories.add(new Category(rs.getInt("id"), rs.getString("name")));
            }
        } catch (SQLException e) {
            System.out.println("Error loading categories: " + e.getMessage());
        }
        return categories;
    }

    public Category addCategory(String name) {
        String sql = "INSERT INTO categories(name) VALUES(?)";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    return new Category(id, name);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error adding category: " + e.getMessage());
        }
        return null;
    }

    public void deleteCategory(Category category) {
        String sql = "DELETE FROM categories WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, category.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error deleting category: " + e.getMessage());
        }
    }

    public List<Task> loadTasks() {
        String sql = "SELECT t.id, t.description, t.priority, t.is_complete, "
                + " t.category_id, c.name as category_name "
                + " FROM tasks t LEFT JOIN categories c ON t.category_id = c.id";

        List<Task> tasks = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)){

            while (rs.next()) {
                Task task = new Task(
                        rs.getString("description"),
                        Priority.valueOf(rs.getString("priority"))
                );
                task.setId(rs.getInt("id"));
                task.setComplete(rs.getBoolean("is_complete"));

                int categoryId = rs.getInt("category_id");
                if (!rs.wasNull()) {
                    task.setCategory(new Category(categoryId, rs.getString("category_name")));
                }
                tasks.add(task);
            }
        } catch (SQLException e) {
            System.out.println("Error loading tasks: " + e.getMessage());
        }
        return tasks;
    }

    public void addTask(Task task) {
        String sql = "INSERT INTO tasks(description, priority, is_complete, category_id) VALUES(?,?,?,?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, task.getDescription());
            pstmt.setString(2, task.getPriority().name());
            pstmt.setBoolean(3, task.isComplete());

            if (task.getCategory() != null) {
                pstmt.setInt(4, task.getCategory().getId());
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }

            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    task.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error adding task: " + e.getMessage());
        }
    }

    public void updateTask(Task task) {
        String sql = "UPDATE tasks SET description = ?, priority = ?, is_complete = ?, category_id = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, task.getDescription());
            pstmt.setString(2, task.getPriority().name());
            pstmt.setBoolean(3, task.isComplete());

            if (task.getCategory() != null) {
                pstmt.setInt(4, task.getCategory().getId());
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }

            pstmt.setInt(5, task.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error updating task: " + e.getMessage());
        }
    }

    public void deleteTask(Task task) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, task.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}