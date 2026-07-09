package planner;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

public class Calendar extends Menu {

    private static final long serialVersionUID = 1L;
    private int currentMonth;
    private int currentYear;
    private JPanel calendarPanel;

    public Calendar() {
        super(); 
        setLayout(new BorderLayout()); 
        setBackground(Color.WHITE);

        java.util.Calendar currentDate = java.util.Calendar.getInstance();
        currentMonth = currentDate.get(java.util.Calendar.MONTH);  
        currentYear = currentDate.get(java.util.Calendar.YEAR);

        createCalendar();
    }

    private void createCalendar() {
        JLabel title = new JLabel(getMonthYearString(currentMonth, currentYear), JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        calendarPanel = new JPanel(new GridLayout(0, 7)); 
        calendarPanel.setBackground(new Color(255, 255, 255));
        add(calendarPanel, BorderLayout.CENTER);

        String[] daysOfWeek = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String day : daysOfWeek) {
            JLabel dayLabel = new JLabel(day, JLabel.CENTER);
            dayLabel.setFont(new Font("Arial", Font.BOLD, 14));
            calendarPanel.add(dayLabel);
        }

        // Calculate the first day of the month and how many days in the month
        int firstDayOfMonth = getFirstDayOfMonth(currentYear, currentMonth);
        int numberOfDaysInMonth = getNumberOfDaysInMonth(currentYear, currentMonth);

        // Add empty spaces before the first day of the month
        for (int i = 0; i < firstDayOfMonth; i++) {
            calendarPanel.add(new JLabel("")); 
        }

        // Add the days of the month
        for (int day = 1; day <= numberOfDaysInMonth; day++) {
            final int localDay = day;

            JPanel dayPanel = new JPanel(new BorderLayout());
            dayPanel.setBackground(Color.WHITE);
            dayPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

            JLabel dayNumberLabel = new JLabel(String.valueOf(day), JLabel.CENTER);
            dayNumberLabel.setFont(new Font("Arial", Font.BOLD, 16));
            dayPanel.add(dayNumberLabel, BorderLayout.NORTH);

            LocalDate dateForTasks = LocalDate.of(currentYear, currentMonth + 1, day); 

            List<Task> tasksForDay = getTasksByDate(dateForTasks);

            if (!tasksForDay.isEmpty()) {
                JPanel taskPanel = new JPanel();
                taskPanel.setLayout(new BoxLayout(taskPanel, BoxLayout.Y_AXIS));

                for (Task task : tasksForDay) {
                    JLabel taskLabel = new JLabel(task.getTaskName());
                    taskLabel.setBackground(new Color(200, 255, 200)); 
                    taskLabel.setOpaque(true); 
                    taskLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                    taskPanel.add(taskLabel);
                }

                dayPanel.add(taskPanel, BorderLayout.CENTER);
            }

            final List<Task> tasksForClick = tasksForDay;
            dayPanel.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    showTasksForDay(localDay, tasksForClick);
                }
            });

            calendarPanel.add(dayPanel);
        }

        revalidate();
        repaint();
    }

    private String getMonthYearString(int month, int year) {
        String[] months = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};
        return months[month] + " " + year;
    }

    private int getFirstDayOfMonth(int year, int month) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(year, month, 1);
        return calendar.get(java.util.Calendar.DAY_OF_WEEK) - 1;  
    }

    private int getNumberOfDaysInMonth(int year, int month) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(year, month, 1);
        return calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);
    }

    public List<Task> getTasksByDate(LocalDate date) {
        List<Task> tasks = new ArrayList<>();
        try {
            String query = "SELECT * FROM task WHERE due_date = ?";
            Connection conn = DBConnect.getConnection();
            PreparedStatement pst = conn.prepareStatement(query);

            pst.setDate(1, java.sql.Date.valueOf(date));
            ResultSet resultSet = pst.executeQuery();

            while (resultSet.next()) {
                Task task = new Task(resultSet.getInt("t_id"), resultSet.getString("task_name"));
                tasks.add(task);
            }
        } catch (SQLException e) {
            e.printStackTrace(); 
        }
        return tasks;
    }

    private void showTasksForDay(int day, List<Task> tasks) {
        StringBuilder taskDetails = new StringBuilder("Tasks for " + day + ": \n");
        if (tasks.isEmpty()) {
            taskDetails.append("No tasks for this day.");
        } else {
            for (Task task : tasks) {
                taskDetails.append("- " + task.getTaskName() + "\n");
            }
        }

        JOptionPane.showMessageDialog(this, taskDetails.toString(), "Tasks for " + day, JOptionPane.INFORMATION_MESSAGE);
    }

}
