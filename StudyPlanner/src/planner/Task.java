package planner;

import java.sql.*;
import java.time.LocalDate;

public class Task {
    private int taskId;
    private String taskName;
    private String description;
    private String priority;
    private Date dueDate;
    private int courseId;
    private String course;  
    private String status;
    private static int userId;

    // Constructors
    public Task(String taskName, String description, String priority, Date dueDate, int courseId, String status, int userId) {
        this.taskName = taskName;
        this.description = description;
        this.priority = priority;
        this.dueDate = dueDate;
        this.courseId = courseId;
        this.status = status;
        Task.userId = userId;
    }

    public Task(int taskId, String taskName, String course, String description, String priority, Date dueDate, String status) {
        this.taskId = taskId;
        this.taskName = taskName;
        this.course = course;  
        this.description = description;
        this.priority = priority;
        this.dueDate = dueDate;
        this.status = status;
    }
    
    public Task(int taskId, String taskName) {
        this.taskId = taskId;
        this.taskName = taskName;
    }

    public Task(int taskId, String taskName, Date dueDate, String priority) {
        this.taskId = taskId;
        this.taskName = taskName;
        this.dueDate = dueDate;
        this.priority = priority;
    }

	// Getters and Setters
    public int getTaskId() {
        return taskId;
    }

    public String getTaskName() {
        return taskName;
    }

    public String getDescription() {
        return description;
    }

    public String getPriority() {
        return priority;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public int getCourseId() {
        return courseId;
    }
    
    public String getCourse() {
        return course;  // ใช้เป็น instance variable
    }

    public String getStatus() {
        return status;
    }

    public static int getUserId() {
        return userId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;  
    }
    
    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public void setCourse(String course) {
        this.course = course;  // Setter สำหรับ course
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setUserId(int userId) {
        Task.userId = userId;
    }

    // Method to insert a task into the database
    public void insertTaskIntoDatabase() {
        String sql = "INSERT INTO task (task_name, c_id, description, priority, due_date, status, u_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, taskName);
            ps.setInt(2, courseId);
            ps.setString(3, description);
            ps.setString(4, priority);
            ps.setDate(5, dueDate);
            ps.setString(6, status);
            ps.setInt(7, userId);

            ps.executeUpdate();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // Method to delete a task from the database
    public void deleteTaskFromDatabase() {
        String query = "DELETE FROM task WHERE t_id = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, taskId);
            pst.executeUpdate();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // Method to fetch a task by its taskId
    public static Task getTaskById(int taskId) {
        Task task = null;
        String query = "SELECT * FROM task WHERE t_id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, taskId);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                task = new Task(
                    rs.getInt("t_id"),
                    rs.getString("task_name"),
                    rs.getDate("due_date"),
                    rs.getString("priority")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return task;
    }
    
    // Method to fetch all tasks by userId
    public static ResultSet getTasksByUserId(int userId) {
        ResultSet rs = null;
        String sql = "SELECT * FROM task WHERE u_id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, userId);
            rs = pst.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rs;
    }
}