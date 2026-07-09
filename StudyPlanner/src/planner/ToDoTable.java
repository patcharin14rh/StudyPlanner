package planner;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.Date;

public class ToDoTable extends Menu {
    private static final long serialVersionUID = 1L;

    private JTable table;
    private DefaultTableModel tableModel;

    public ToDoTable() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 240, 240));

        // Define column names for the table
        String[] columnNames = {"Task Name", "Course", "Due Date", "Priority", "Description"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);

        // Customize the table appearance
        table.setRowHeight(35);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setGridColor(new Color(240, 240, 240));
        table.setSelectionBackground(new Color(240, 240, 240));
        table.setSelectionForeground(Color.BLACK);
        table.setShowGrid(false);

        // Add table with scroll pane to the center of the panel
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        // Refresh table data when the panel is created
        refreshTable();
    }

    public void refreshTable() {
        // Fetch tasks from the database
        List<Map<String, Object>> tasks = loadTasksFromDatabase();

        if (tasks == null || tasks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No tasks found in the database.");
            return; // Exit if no tasks are found
        }

        // Sort tasks by due date
        tasks.sort((t1, t2) -> {
            Date date1 = (Date) t1.get("due_date");
            Date date2 = (Date) t2.get("due_date");
            return date1.compareTo(date2);
        });

        // Clear current rows in the table
        tableModel.setRowCount(0);

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        // Add tasks to the table model
        for (Map<String, Object> task : tasks) {
            tableModel.addRow(new Object[]{
                task.get("task_name"),
                task.get("course"),
                dateFormat.format(task.get("due_date")),
                task.get("priority"),
                task.get("description")
            });
        }

        // Custom renderer for overdue and completed tasks
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                Map<String, Object> task = tasks.get(row);
                String status = (String) task.get("status");
                Date dueDate = (Date) task.get("due_date");
                Date today = new Date(System.currentTimeMillis());

                // Set color based on task status and due date
                if ("complete".equals(status)) {
                    component.setForeground(new Color(160, 160, 160));
                } else if (dueDate.before(today)) {
                    component.setForeground(Color.RED); 
                } else {
                    component.setForeground(Color.BLACK); 
                }

                return component;
            }
        });

        revalidate(); 
        repaint();    
    }

    // Method to load tasks from the database
    private List<Map<String, Object>> loadTasksFromDatabase() {
        List<Map<String, Object>> tasks = new ArrayList<>();
        String query = "SELECT t_id, task_name, course, description, priority, due_date, status FROM task_table_view";

        // Connect to the database
        DBConnect dbConnect = new DBConnect();
        ResultSet rs = DBConnect.getConnect(query);

        try {
            // Loop through the result set and add each task to the list
            while (rs.next()) {
                Map<String, Object> task = new HashMap<>();
                task.put("task_name", rs.getString("task_name"));
                task.put("description", rs.getString("description"));
                task.put("priority", rs.getString("priority"));
                task.put("due_date", rs.getDate("due_date"));
                task.put("status", rs.getString("status"));
                task.put("course", rs.getString("course"));
                task.put("task_id", rs.getInt("t_id"));

                // Add the task to the list
                tasks.add(task);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading tasks from the database.", "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            dbConnect.disconnect();
        }

        return tasks;
    }
}
