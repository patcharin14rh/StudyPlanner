package planner;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class TaskInputDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private JTextField txtTaskName;
    private JComboBox<String> comboPriority, comboCourse;
    private JTextArea txtTaskDescription;
    private CalendarPicker calendarPicker;
    private JButton btnOK, btnCancel;
    private DefaultListModel<Task> taskListModel;
    private JLabel lblCourse;
    private JPanel taskPanelContainer;
    private JScrollPane taskScrollPane;

    public TaskInputDialog(JFrame parent, DefaultListModel<Task> taskListModel, Task existingTask) {
        super(parent, existingTask == null ? "Add New Task" : "Edit Task", true);
        this.taskListModel = taskListModel;
        setBounds(300, 300, 572, 400);
        setLocationRelativeTo(parent);

        GridBagLayout gridBagLayout = new GridBagLayout();
        gridBagLayout.rowHeights = new int[]{17, 0, 0, 156, 178, 0, 0};
        gridBagLayout.columnWidths = new int[]{0, 305, 96, 0};
        gridBagLayout.columnWeights = new double[]{0.0, 1.0, 0.0, 0.0};
        gridBagLayout.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0};
        getContentPane().setLayout(gridBagLayout);

        addTaskNameComponents();
        addPriorityComponents();
        addDueDateComponents();
        addTaskDescriptionComponents();
        addActionButtons(existingTask);

        if (existingTask != null) {
            populateFields(existingTask);
        }
    }

    private void addTaskNameComponents() {
        JLabel label = new JLabel("Task Name:");
        GridBagConstraints gbc1 = new GridBagConstraints();
        gbc1.anchor = GridBagConstraints.EAST;
        gbc1.insets = new Insets(0, 0, 5, 5);
        gbc1.gridx = 0;
        gbc1.gridy = 1;
        getContentPane().add(label, gbc1);

        txtTaskName = new JTextField(30);
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.anchor = GridBagConstraints.SOUTH;
        gbc2.fill = GridBagConstraints.HORIZONTAL;
        gbc2.insets = new Insets(0, 0, 5, 5);
        gbc2.gridx = 1;
        gbc2.gridy = 1;
        getContentPane().add(txtTaskName, gbc2);
    }

    private void addPriorityComponents() {
        JLabel label = new JLabel("Priority:");
        GridBagConstraints gbc9 = new GridBagConstraints();
        gbc9.insets = new Insets(0, 0, 5, 5);
        gbc9.gridx = 2;
        gbc9.gridy = 1;
        getContentPane().add(label, gbc9);

        lblCourse = new JLabel("Course:");
        GridBagConstraints gbc_lblCourse = new GridBagConstraints();
        gbc_lblCourse.insets = new Insets(0, 0, 5, 5);
        gbc_lblCourse.anchor = GridBagConstraints.EAST;
        gbc_lblCourse.gridx = 0;
        gbc_lblCourse.gridy = 2;
        getContentPane().add(lblCourse, gbc_lblCourse);

        comboCourse = new JComboBox<>();
        loadCoursesToComboBox();

        GridBagConstraints gbc_comboCourse = new GridBagConstraints();
        gbc_comboCourse.fill = GridBagConstraints.HORIZONTAL;
        gbc_comboCourse.insets = new Insets(0, 0, 5, 5);
        gbc_comboCourse.gridx = 1;
        gbc_comboCourse.gridy = 2;
        getContentPane().add(comboCourse, gbc_comboCourse);

        comboPriority = new JComboBox<>(new String[]{"Low", "Medium", "High"});
        GridBagConstraints gbc10 = new GridBagConstraints();
        gbc10.insets = new Insets(0, 0, 5, 5);
        gbc10.gridx = 2;
        gbc10.gridy = 2;
        getContentPane().add(comboPriority, gbc10);
    }

    private void addDueDateComponents() {
        JLabel label = new JLabel("Due Date:");
        GridBagConstraints gbc7 = new GridBagConstraints();
        gbc7.insets = new Insets(0, 0, 5, 5);
        gbc7.gridx = 0;
        gbc7.gridy = 3;
        getContentPane().add(label, gbc7);

        calendarPicker = new CalendarPicker(null);
        GridBagConstraints gbc6 = new GridBagConstraints();
        gbc6.fill = GridBagConstraints.BOTH;
        gbc6.insets = new Insets(0, 0, 5, 5);
        gbc6.gridx = 1;
        gbc6.gridy = 3;
        getContentPane().add(calendarPicker, gbc6);

        calendarPicker.setPreferredSize(new Dimension(250, 200));
    }

    private void addTaskDescriptionComponents() {
        JLabel label = new JLabel("Task Description:");
        GridBagConstraints gbc5 = new GridBagConstraints();
        gbc5.anchor = GridBagConstraints.EAST;
        gbc5.insets = new Insets(0, 0, 5, 5);
        gbc5.gridx = 0;
        gbc5.gridy = 4;
        getContentPane().add(label, gbc5);

        txtTaskDescription = new JTextArea(8, 30);
        GridBagConstraints gbc_txtTaskDescription = new GridBagConstraints();
        gbc_txtTaskDescription.fill = GridBagConstraints.BOTH;
        gbc_txtTaskDescription.insets = new Insets(0, 0, 5, 5);
        gbc_txtTaskDescription.gridx = 1;
        gbc_txtTaskDescription.gridy = 4;
        getContentPane().add(txtTaskDescription, gbc_txtTaskDescription);
        txtTaskDescription.setLineWrap(true);
        txtTaskDescription.setWrapStyleWord(true);
        txtTaskDescription.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
    }

    private void addActionButtons(Task existingTask) {
        btnCancel = new JButton("Cancel");
        btnCancel.setPreferredSize(new Dimension(100, 40));
        GridBagConstraints gbc_btnCancel = new GridBagConstraints();
        gbc_btnCancel.anchor = GridBagConstraints.EAST;
        gbc_btnCancel.insets = new Insets(0, 0, 5, 5);
        gbc_btnCancel.gridx = 1;
        gbc_btnCancel.gridy = 5;
        getContentPane().add(btnCancel, gbc_btnCancel);

        btnCancel.addActionListener(e -> dispose());

        btnOK = new JButton(existingTask == null ? "Create" : "Save");
        btnOK.setForeground(new Color(211, 211, 211));
        btnOK.setBackground(new Color(0, 139, 139));
        btnOK.setPreferredSize(new Dimension(100, 40));

        GridBagConstraints gbc_btnOK = new GridBagConstraints();
        gbc_btnOK.insets = new Insets(0, 0, 5, 5);
        gbc_btnOK.gridx = 2;
        gbc_btnOK.gridy = 5;
        getContentPane().add(btnOK, gbc_btnOK);
        btnOK.addActionListener(e -> {

            if (existingTask == null) {
                // สำหรับการเพิ่มงานใหม่
                Task newTask = getNewTask();
                if (newTask == null) {
                    JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                taskListModel.addElement(newTask);
                newTask.insertTaskIntoDatabase();  
            	} else {
            	updateTask(existingTask);
            }    
            refreshCard();
            dispose();
        });
    }

    private void refreshCard() {
        List<Task> tasks = loadTasksFromDatabase();  

        if (tasks == null || tasks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No tasks found in the database.");
            return;  
        }

        
        tasks.sort((t1, t2) -> t1.getDueDate().compareTo(t2.getDueDate()));

        taskPanelContainer.removeAll();  

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        // Add tasks to the taskPanelContainer
        for (Task task : tasks) {
            ToDoCard toDoCard = new ToDoCard(task, taskListModel);  
            taskPanelContainer.add(toDoCard);  
        }

        // Revalidate and repaint to update the UI after adding the cards
        taskPanelContainer.revalidate();
        taskPanelContainer.repaint();
        taskScrollPane.revalidate();
        taskScrollPane.repaint();
    }

    private List<Task> loadTasksFromDatabase() {
        List<Task> tasks = new ArrayList<>();
        String query = "SELECT t_id, task_name, course, description, priority, due_date, status FROM task_table_view";

        // Connect to the database
        DBConnect dbConnect = new DBConnect();
        ResultSet rs = DBConnect.getConnect(query);

        try {
            // Loop through the result set and convert each task to a Task object
            while (rs.next()) {
                int id = rs.getInt("t_id");
                String taskName = rs.getString("task_name");
                String course = rs.getString("course");
                String description = rs.getString("description");
                String priority = rs.getString("priority");
                Date dueDate = rs.getDate("due_date");
                String status = rs.getString("status");

                Task task = new Task(id, taskName, course, description, priority, dueDate, status);  // Create Task object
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



	private void populateFields(Task task) {
        txtTaskName.setText(task.getTaskName());
        txtTaskDescription.setText(task.getDescription());
        comboPriority.setSelectedItem(task.getPriority());
        calendarPicker.setSelectedDate(task.getDueDate());

        String courseName = getCourseNameById(task.getCourseId());
        comboCourse.setSelectedItem(courseName);
    }

    private Task getNewTask() {
        String taskName = txtTaskName.getText().trim();
        String description = txtTaskDescription.getText().trim();
        String priority = (String) comboPriority.getSelectedItem();
        java.util.Date utilDate = calendarPicker.getSelectedDate();
        java.sql.Date dueDate = new java.sql.Date(utilDate.getTime());
        String selectedCourse = (String) comboCourse.getSelectedItem();
        if (taskName.isEmpty() || priority == null || dueDate == null || selectedCourse == null) {
            return null;
        }

        if (description.isEmpty()) {
            description = null;
        }

        int courseId = fetchCourseIdFromDatabase(selectedCourse);
        String status = "Pending";
        int userId = Session.getUserId();

        return new Task(taskName, description, priority, dueDate, courseId, status, userId);
    }

    private boolean updateTask(Task task) {
        String taskName = txtTaskName.getText().trim();
        String description = txtTaskDescription.getText().trim();
        String priority = (String) comboPriority.getSelectedItem();
        java.util.Date utilDate = calendarPicker.getSelectedDate();
        java.sql.Date dueDate = new java.sql.Date(utilDate.getTime());
        String selectedCourse = (String) comboCourse.getSelectedItem();

        // ตรวจสอบว่าไม่มีฟิลด์ใดๆ ว่าง
        if (taskName.isEmpty() || priority == null || dueDate == null || selectedCourse == null) {
            return false;
        }

        int courseId = fetchCourseIdFromDatabase(selectedCourse);
        if (description.isEmpty()) {
            description = null;
        }

        task.setTaskName(taskName);
        task.setDescription(description);
        task.setPriority(priority);
        task.setDueDate(dueDate);
        task.setCourseId(courseId);

        String query = "UPDATE task SET task_name = ?, description = ?, priority = ?, due_date = ?, c_id = ? WHERE t_id = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

               pst.setString(1, task.getTaskName());
               pst.setString(2, task.getDescription());
               pst.setString(3, task.getPriority());
               pst.setDate(4, task.getDueDate());
               pst.setInt(5, task.getCourseId());
               pst.setInt(6, task.getTaskId());

               int rowsAffected = pst.executeUpdate();

               if (rowsAffected > 0) {
                   // อัปเดตตารางทันทีหลังจากการบันทึกสำเร็จ
                   SwingUtilities.invokeLater(() -> {
                       refreshCard();  
                       JOptionPane.showMessageDialog(this, "Task updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                   });
                   return true;
               }
           } catch (SQLException ex) {
               ex.printStackTrace();
           }
           return false;
       }
    private int fetchCourseIdFromDatabase(String courseName) {
        String query = "SELECT c_id FROM course WHERE course = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, courseName);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getInt("c_id");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return -1;
    }

    private String getCourseNameById(int courseId) {
        String courseName = "";
        String query = "SELECT course FROM course WHERE c_id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, courseId);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                courseName = rs.getString("course");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courseName;
    }


    private void loadCoursesToComboBox() {
        List<String> courseNames = Course.getCoursesFromDB(); 
        for (String courseName : courseNames) {
            comboCourse.addItem(courseName); 
        }
    }
}
