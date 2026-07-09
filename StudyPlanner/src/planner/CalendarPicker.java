package planner;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.Calendar;

public class CalendarPicker extends JPanel {
    private static final long serialVersionUID = 1L;

    private Calendar calendar;
    private int selectedDay = -1; 
    private JLabel monthLabel;
    private JLabel yearLabel;
    private JPanel calendarPanel;
    private List<ActionListener> actionListeners = new ArrayList<>();

    public CalendarPicker() {
        this(Calendar.getInstance().getTime()); 
    }

    public CalendarPicker(Date dueDate) {
        setLayout(new BorderLayout());
        calendar = Calendar.getInstance();
        if (dueDate != null) {
            calendar.setTime(dueDate);
        }

        monthLabel = new JLabel("", JLabel.CENTER);
        yearLabel = new JLabel("", JLabel.CENTER);

        JPanel navigationPanel = new JPanel();
        navigationPanel.setLayout(new BorderLayout());

        JButton prevMonthButton = new JButton("<");
        prevMonthButton.addActionListener(e -> changeMonth(-1));

        JButton nextMonthButton = new JButton(">");
        nextMonthButton.addActionListener(e -> changeMonth(1));

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        topPanel.add(prevMonthButton);
        topPanel.add(monthLabel);
        topPanel.add(nextMonthButton);
        navigationPanel.add(topPanel, BorderLayout.CENTER);
        add(navigationPanel, BorderLayout.NORTH);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new FlowLayout(FlowLayout.CENTER));

        JButton prevYearButton = new JButton("<<");
        prevYearButton.addActionListener(e -> changeYear(-1));

        JButton nextYearButton = new JButton(">>");
        nextYearButton.addActionListener(e -> changeYear(1));

        bottomPanel.add(prevYearButton);
        bottomPanel.add(yearLabel);
        bottomPanel.add(nextYearButton);
        add(bottomPanel, BorderLayout.SOUTH);

        calendarPanel = new JPanel();
        calendarPanel.setLayout(new GridLayout(0, 7));
        add(calendarPanel, BorderLayout.CENTER);

        updateCalendar();
    }

    private void updateCalendar() {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);

        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        monthLabel.setText(months[month]);
        yearLabel.setText(String.valueOf(year));

        int firstDayOfMonth = calendar.get(Calendar.DAY_OF_WEEK);
        int totalDaysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        calendarPanel.removeAll();

        String[] daysOfWeek = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String day : daysOfWeek) {
            JLabel dayLabel = new JLabel(day, JLabel.CENTER);
            dayLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            calendarPanel.add(dayLabel);
        }

        int emptyCells = firstDayOfMonth - 1;
        for (int i = 0; i < emptyCells; i++) {
            calendarPanel.add(new JLabel(""));
        }

        for (int day = 1; day <= totalDaysInMonth; day++) {
            JLabel dayLabel = new JLabel(String.valueOf(day), JLabel.CENTER);
            dayLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            dayLabel.setForeground(Color.BLACK);

            final int currentDay = day;
            dayLabel.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    selectedDay = currentDay;
                    notifyActionListeners();
                    updateCalendar();
                }
            });

            if (selectedDay == day) {
                dayLabel.setBackground(Color.LIGHT_GRAY);
                dayLabel.setOpaque(true);
            }

            JPanel dayPanel = new JPanel(new BorderLayout());
            dayPanel.add(dayLabel, BorderLayout.CENTER);
            calendarPanel.add(dayPanel);
        }

        calendarPanel.revalidate();
        calendarPanel.repaint();
    }

    // Change the month
    private void changeMonth(int direction) {
        calendar.add(Calendar.MONTH, direction);
        updateCalendar();
    }

    // Change the year
    private void changeYear(int direction) {
        calendar.add(Calendar.YEAR, direction);
        updateCalendar();
    }

    // Get the selected date
    public Date getSelectedDate() {
        if (selectedDay == -1) {
            return null; // No day selected
        }
        calendar.set(Calendar.DAY_OF_MONTH, selectedDay);  // Set the selected day
        return calendar.getTime();  // Return the Date object
    }

    // Set the selected date
    public void setSelectedDate(Date date) {
        if (date != null) {
            calendar.setTime(date); 
            selectedDay = calendar.get(Calendar.DAY_OF_MONTH); 
            updateCalendar(); 
        } else {
            clearSelection(); 
        }
    }

    // Add ActionListener to notify when a date is selected
    public void addActionListener(ActionListener actionListener) {
        actionListeners.add(actionListener);
    }

    // Notify action listeners when a date is selected
    private void notifyActionListeners() {
        ActionEvent event = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "dateSelected");
        for (ActionListener listener : actionListeners) {
            listener.actionPerformed(event);
        }
    }

    // Clear the selection
    public void clearSelection() {
        selectedDay = -1;
        updateCalendar();
    }
}
