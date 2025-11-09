package data;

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
        String sql = "CREATE TABLE IF NOT EXISTS tasks ("
                + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + " description TEXT NOT NULL,"
                + " priority TEXT NOT NULL,"
                + " is_complete BOOLEAN NOT NULL"
                + ");";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public List<Task> loadTasks() {
        String sql = "SELECT id, description, priority, is_complete FROM tasks";
        List<Task> tasks = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Task task = new Task(
                        rs.getString("description"),
                        Priority.valueOf(rs.getString("priority"))
                );
                task.setId(rs.getInt("id"));
                task.setComplete(rs.getBoolean("is_complete"));
                tasks.add(task);
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return tasks;
    }

    public void addTask(Task task) {
        String sql = "INSERT INTO tasks(description, priority, is_complete) VALUES(?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, task.getDescription());
            pstmt.setString(2, task.getPriority().name());
            pstmt.setBoolean(3, task.isComplete());
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    task.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public void updateTask(Task task) {
        String sql = "UPDATE tasks SET description = ?, priority = ?, is_complete = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, task.getDescription());
            pstmt.setString(2, task.getPriority().name());
            pstmt.setBoolean(3, task.isComplete());
            pstmt.setInt(4, task.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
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