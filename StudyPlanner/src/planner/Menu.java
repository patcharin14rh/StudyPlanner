package planner;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Menu extends JPanel {

    private static final long serialVersionUID = 1L;
    
    private static JPanel panel_left, panel_bg, panel_calendar;
    private JButton btnExport;
    private JPanel panel_import;
    private JPanel panel_export;
    private JPanel panel_todolist;

    public Menu() {
    	// Set layout
        setLayout(new BorderLayout());
        
     // Initialize panels for different views
        panel_export = new JPanel();  // Panel for Export
        panel_todolist = new JPanel(); // Panel for To-Do List
        panel_calendar = new JPanel(); // Panel for Calendar

        // Example of how to populate these panels
        panel_export.add(new JLabel("Export your tasks here"));
        panel_todolist.add(new JLabel("To-Do List"));
        panel_calendar.add(new JLabel("Calendar"));

        // Create buttons
        btnExport = new JButton("Export");

        // Button actions
        btnExport.addActionListener(e -> {
            panel_export.setVisible(true);   // Show Export Panel
            panel_import.setVisible(false);  // Hide Import Panel
            panel_todolist.setVisible(false);  // Hide To-Do List Panel
            panel_calendar.setVisible(false);  // Hide Calendar Panel
        });

        // Add buttons to a panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnExport);

        // Add the button panel to the main panel
        add(buttonPanel, BorderLayout.NORTH);

        // Initially set panels to be invisible except To-Do List
        panel_export.setVisible(false);
        panel_todolist.setVisible(true); // Show To-Do List by default
        panel_calendar.setVisible(false);

        // Add panels to the main layout
        add(panel_export, BorderLayout.CENTER);
        add(panel_todolist, BorderLayout.CENTER);
        add(panel_calendar, BorderLayout.CENTER);
    }
    
 // Method to export tasks to a CSV file
    public static void exportTasksToCSV() { 
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Location to Save CSV File");
        fileChooser.setSelectedFile(new File("tasks_export.csv"));
        int result = fileChooser.showSaveDialog(null); // Show save file dialog
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            String filePath = file.getAbsolutePath(); // Get selected file path
            
            try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(filePath))) {
                // แก้ไขคำสั่ง SQL โดยใช้ JOIN เชื่อมตาราง task กับ course ผ่าน c_id
                String query = "SELECT c.course, t.task_name, t.description, t.priority, t.due_date, t.status "
                             + "FROM task t "
                             + "JOIN course c ON t.c_id = c.c_id";  // เชื่อมตาราง task กับ course โดยใช้ c_id
                
                try (Connection conn = DBConnect.getConnection();
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(query)) {

                    // เขียน header ของ CSV
                    bw.write("Course,Task Name,Description,Priority,Due Date,Status\n");  

                    // อ่านข้อมูลจากฐานข้อมูลและเขียนลงในไฟล์ CSV
                    while (rs.next()) {
                        String course = rs.getString("course");  // ดึงข้อมูลชื่อหลักสูตรจาก course
                        String taskName = rs.getString("task_name");  // ดึงชื่อของงาน
                        String description = rs.getString("description");  // ดึงคำอธิบาย
                        String priority = rs.getString("priority");  // ดึงระดับความสำคัญ
                        Date dueDate = rs.getDate("due_date");  // ดึงวันครบกำหนด
                        String status = rs.getString("status");  // ดึงสถานะ

                        // เขียนข้อมูลลงไฟล์ CSV
                        bw.write(course + "," + taskName + "," + description + "," + priority + "," + dueDate + "," + status + "\n");
                    }
                }
                // ข้อความแสดงผลการส่งออกข้อมูลสำเร็จ
                JOptionPane.showMessageDialog(null, "Tasks exported successfully!");
            } catch (IOException | SQLException e) {
                // แสดงข้อความในกรณีเกิดข้อผิดพลาด
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error exporting tasks to CSV.");
            }
        }
    }

    public static List<Task> loadTasks(String viewType) {
        List<Task> tasks = loadTasksFromDatabase(viewType);
        Menu menuInstance = new Menu(); 

        switch (viewType) {
            case "task_table_view":menuInstance.displayToDoTable(tasks);  
                break;
            case "task_card_view":menuInstance.displayToDoCard(tasks);  
                break;
            case "calendar_task_view":menuInstance.displayCalendar(tasks);  
                break;
        }
        return tasks;
    }

    public static List<Task> loadTasksFromDatabase(String viewType) {
        List<Task> tasks = new ArrayList<>();
        String query = "";
        // Choose the query based on the viewType
        switch (viewType) {
            case "task_table_view":query = "SELECT t_id, task_name, course, description, priority, due_date, status FROM task_table_view";
                break;
            case "task_card_view":query = "SELECT task_name, course, priority, due_date FROM task_card_view";
                break;
            case "calendar_task_view":query = "SELECT task_name FROM calendar_task_view";
                break;
        }

        // Use try-with-resources for both Connection and Statement
        try (Connection conn = DBConnect.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                int id = rs.getInt("t_id");
                String taskName = rs.getString("task_name");
                String course = rs.getString("course");
                String description = rs.getString("description");
                String priority = rs.getString("priority");
                java.sql.Date dueDate = rs.getDate("due_date");
                String status = rs.getString("status");

                // For task_card_view and calendar_task_view, you may omit some fields (like description, status, etc.)
                if (viewType.equals("task_card_view") || viewType.equals("calendar_task_view")) {
                    description = null; 
                    status = null;
                }

                Task task = new Task(id, taskName, course, description, priority, dueDate, status);
                
                if (dueDate != null && dueDate.before(Date.valueOf(LocalDate.now())) && !status.equals("Overdue")) {
                    updateTaskStatusToOverdue(id);
                    task.setStatus("Overdue");  
                }
                
                tasks.add(task);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return tasks;
    }
    
    private static void updateTaskStatusToOverdue(int taskId) {
        String updateQuery = "UPDATE task SET status = 'Overdue' WHERE t_id = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pst = conn.prepareStatement(updateQuery)) {

            pst.setInt(1, taskId);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void displayToDoTable(List<Task> tasks) {
        String[] columnNames = {"Task Name", "Course", "Priority", "Due Date"};
        Object[][] data = new Object[tasks.size()][4];

        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            data[i][0] = task.getTaskName();
            data[i][1] = task.getCourse();
            data[i][2] = task.getPriority();
            data[i][3] = task.getDueDate();
        }

        JTable taskTable = new JTable(data, columnNames);
        taskTable.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(taskTable);
        JPanel taskPanelContainer = new JPanel(new BorderLayout());
        taskPanelContainer.add(scrollPane, BorderLayout.CENTER);

        if (panel_calendar != null) {
            panel_calendar.setVisible(false);
        }

        taskPanelContainer.setVisible(true);
        add(taskPanelContainer); 
    }

    public void displayToDoCard(List<Task> tasks) {
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));

        for (Task task : tasks) {
            JPanel taskCard = new JPanel();
            taskCard.setLayout(new BorderLayout());
            taskCard.add(new JLabel(task.getTaskName()), BorderLayout.NORTH);
            taskCard.add(new JLabel("Course: " + task.getCourse()), BorderLayout.CENTER);
            taskCard.add(new JLabel("Due: " + task.getDueDate()), BorderLayout.SOUTH);
            cardPanel.add(taskCard);
        }

        JScrollPane scrollPane = new JScrollPane(cardPanel);
        add(scrollPane); 
    }

    public void displayCalendar(List<Task> tasks) {
        JPanel calendarPanel = new JPanel();
        calendarPanel.setLayout(new BoxLayout(calendarPanel, BoxLayout.Y_AXIS));
        
        JScrollPane scrollPane = new JScrollPane(calendarPanel);
        add(scrollPane);  
        
        // เพิ่มปุ่ม Sort Task ด้านล่างปุ่ม Calendar
        JButton btnSortTask = new JButton("Sort Task");
        btnSortTask.setBounds(10, 650, 150, 30);  
        panel_left.add(btnSortTask);
        btnSortTask.addActionListener(e -> {
        });

        // เพิ่มปุ่ม Search Task ด้านบนขวามือ
        JPanel searchPanel = new JPanel();
        searchPanel.setBounds(500, 10, 200, 40);
        panel_bg.add(searchPanel);
        searchPanel.setLayout(new BorderLayout());
        JTextField searchField = new JTextField();
        searchPanel.add(searchField, BorderLayout.CENTER);
        JButton btnSearchTask = new JButton("Search Task");
        searchPanel.add(btnSearchTask, BorderLayout.EAST);

        btnSearchTask.addActionListener(e -> {
            String searchText = searchField.getText().trim();
            if (!searchText.isEmpty()) {
            }
        });
    }
}
