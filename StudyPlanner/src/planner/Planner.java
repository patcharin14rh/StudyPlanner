package planner;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.util.List;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Planner extends JFrame {

    private static final long serialVersionUID = 1L;
    private final JPanel contentPane;
    private JPanel panel_gpaCalculator;
    private JPanel panel_dashboard;
    private JPanel panel_calendar;
    private JPanel panel_todolist;
    private JPanel panel_main;
    private JPanel panel_left;
    private JPanel panel_top;
    private JPanel panel_right;
    private JPanel taskPanelContainer;
    private JScrollPane taskScrollPane;
    private JFrame parentFrame;
    private DefaultListModel<Task> taskListModel;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
            	Login loginFrame = new Login();
                loginFrame.setVisible(true);  
            } catch (Exception e) {
                e.printStackTrace(); 
            }
        });
    }

    public Planner() {
        // Frame settings
        setTitle("Study Planner");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(Toolkit.getDefaultToolkit().getImage("src/images/icon.png"));
        setBounds(100, 100, 1288, 760);

       
        this.taskListModel = new DefaultListModel<>(); 
        this.parentFrame = this; 

        // Content pane setup
        contentPane = new JPanel();
        contentPane.setBackground(new Color(220, 220, 220));
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        // Initialize components
        initializeMenuPanel();
        initializePanel();

        // Revalidate and repaint the content pane to ensure the layout is correct
        contentPane.revalidate();
        contentPane.repaint();
    }
    
    private void initializeMenuPanel() {
        JPanel panelMenu = new JPanel();
        panelMenu.setBounds(0, 0, 53, 728);
        panelMenu.setBackground(new Color(247, 247, 247));
        panelMenu.setLayout(null);
        contentPane.add(panelMenu);

        JButton btnHome = new JButton();
        btnHome.setBackground(new Color(247, 247, 247));
        btnHome.setIcon(new ImageIcon("src/images/Home.png"));
        btnHome.setForeground(new Color(247, 247, 247));
        btnHome.setBounds(10, 76, 33, 33);  
        panelMenu.add(btnHome);
        
        JButton btnDashboard = new JButton();
        btnDashboard.setBackground(new Color(247, 247, 247));
        btnDashboard.setIcon(new ImageIcon("src/images/dashboard.png"));
        btnDashboard.setForeground(new Color(204, 204, 204));
        btnDashboard.setBounds(10, 130, 33, 33);
        panelMenu.add(btnDashboard);
        
        JButton btnCalculator = new JButton();
        btnCalculator.setBackground(new Color(247, 247, 247));
        btnCalculator.setIcon(new ImageIcon("src/images/calculator.png"));
        btnCalculator.setForeground(new Color(204, 204, 204));
        btnCalculator.setBounds(10, 186, 33, 33);
        panelMenu.add(btnCalculator);

        JButton btnLogout = new JButton();
        btnLogout.setIcon(new ImageIcon("src/images/logout.png"));
        btnLogout.setForeground(new Color(247, 247, 247));
        btnLogout.setBackground(new Color(247, 247, 247));
        btnLogout.setBounds(10, 660, 33, 33);
        panelMenu.add(btnLogout);     
        
        btnHome.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panel_top.setVisible(true);
                panel_right.setVisible(true);
                panel_left.setVisible(true);
                panel_main.setVisible(true);
                panel_gpaCalculator.setVisible(false);
                panel_dashboard.setVisible(false); 
            }
        });
        
        btnDashboard.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panel_top.setVisible(false);
                panel_right.setVisible(false);
                panel_left.setVisible(false);
                panel_main.setVisible(false);
                panel_gpaCalculator.setVisible(false);
                panel_dashboard.setVisible(true);  
            }
        });

        btnCalculator.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panel_top.setVisible(false);
                panel_right.setVisible(false);
                panel_left.setVisible(false);
                panel_main.setVisible(false);
                panel_dashboard.setVisible(false);  
                panel_gpaCalculator.setVisible(true);  
            }
        });
        
        btnLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
                Login loginFrame = new Login();
                loginFrame.setVisible(true);
                dispose();
            }
        });
    }
    
    private void initializeTopPanel(JPanel panel_bg) {
        panel_top = new ShadowPanel(new Color(247, 247, 247), 0.4f);
        panel_top.setBounds(210, 11, 761, 72);
        panel_top.setLayout(null);

        JButton btnCalendar = new JButton("Calendar");
        btnCalendar.setBackground(UIManager.getColor("Button.background"));
        btnCalendar.setForeground(new Color(0, 0, 128));
        btnCalendar.setBounds(10, 31, 89, 23);
        panel_top.add(btnCalendar);

        JButton btnTaskList = new JButton("Task List");
        btnTaskList.setForeground(new Color(0, 0, 128));
        btnTaskList.setBounds(118, 31, 89, 23);
        panel_top.add(btnTaskList);

        JButton btnAddTask = new JButton("+ Task");
        btnAddTask.setFont(new Font("Arial", Font.PLAIN, 11));
        btnAddTask.setForeground(Color.WHITE);
        btnAddTask.setBackground(new Color(0, 0, 128));
        btnAddTask.setBounds(662, 17, 89, 37);
        panel_top.add(btnAddTask);
        
        // Add Export button
        JButton btnExport = new JButton("");
        ImageIcon exportIcon = new ImageIcon("src/images/export.png");
        Image exportImage = exportIcon.getImage(); 
        Image scaledEditImage = exportImage.getScaledInstance(20, 20, Image.SCALE_SMOOTH); 
        btnExport.setIcon(new ImageIcon(scaledEditImage)); 
        btnExport.setFont(new Font("Arial", Font.PLAIN, 11));
        btnExport.setForeground(Color.WHITE);
        btnExport.setBackground(new Color(255, 255, 255));
        btnExport.setBounds(615, 17, 37, 37); 
        panel_top.add(btnExport);

        btnAddTask.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                TaskInputDialog dialog = new TaskInputDialog(parentFrame, taskListModel, null);
                
                dialog.setVisible(true);
            }
        });
        
        btnExport.addActionListener(e -> {
        	Menu.exportTasksToCSV();
        });
        
        // Action for Task List button
        btnTaskList.addActionListener(e -> {
            panel_todolist.setVisible(true);  
            panel_calendar.setVisible(false);  
        });
        // Action for Calendar button
        btnCalendar.addActionListener(e -> {
            panel_calendar.setVisible(true);    
            panel_todolist.setVisible(false);
        });
        panel_bg.add(panel_top);  
    }

    private void initializeMainPanel(JPanel panel_bg) {
        panel_main = new ShadowPanel(new Color(247, 247, 247), 0.4f);  
        panel_main.setBackground(new Color(255, 255, 255));
        panel_main.setBounds(210, 87, 761, 619);
        panel_main.setLayout(null);

        panel_calendar = new JPanel();
        panel_calendar.setBounds(10, 10, 740, 599);
        panel_calendar.setLayout(new BorderLayout());
        Calendar calendar = new Calendar();
        calendar.setBackground(new Color(247, 247, 247));
        panel_calendar.add(calendar, BorderLayout.CENTER);
        panel_main.add(panel_calendar);

        panel_todolist = new JPanel();
        panel_todolist.setBounds(10, 10, 740, 599);
        panel_todolist.setLayout(new BorderLayout());
        ToDoTable todolist = new ToDoTable();
        panel_todolist.add(todolist, BorderLayout.CENTER);
        panel_main.add(panel_todolist);

        panel_bg.add(panel_main);  
    }
    
    private void initializePanel() {
        JPanel panel_bg = new JPanel();
        panel_bg.setBackground(SystemColor.controlHighlight);
        panel_bg.setBounds(53, 0, 1223, 756); 
        panel_bg.setLayout(null);
        contentPane.add(panel_bg);
        
        initializeTopPanel(panel_bg);
        initializeLeftPanel(panel_bg);
        initializeMainPanel(panel_bg);
        initializeRightPanel(panel_bg);
        initializeGpaCalPanel(panel_bg);
        initializeDashboardPanel(panel_bg);
    }
    
    private void initializeLeftPanel(JPanel panel_bg) {
        panel_left = new ShadowPanel(new Color(247, 247, 247), 0.4f);
        panel_left.setBackground(UIManager.getColor("Button.background"));
        panel_left.setBounds(10, 11, 190, 695);
        panel_left.setLayout(null);

        JLabel lblCourses = new JLabel("Courses");
        lblCourses.setBounds(10, 46, 102, 14);
        panel_left.add(lblCourses);

        JSeparator separator = new JSeparator();
        separator.setBounds(10, 71, 170, 14);
        panel_left.add(separator);

        JTextField courseTextField = new JTextField(); 
        courseTextField.setBounds(10, 84, 170, 23);
        panel_left.add(courseTextField);

        JButton btnAddCourse = new JButton("+ Course");
        btnAddCourse.setBounds(78, 42, 102, 23);
        panel_left.add(btnAddCourse);

        JScrollPane courseScrollPane = new JScrollPane();
        courseScrollPane.setBounds(10, 118, 170, 179);  
        panel_left.add(courseScrollPane);

        DefaultListModel<String> courseListModel = new DefaultListModel<>(); 

        // Fetch courses from the database and populate the model
        List<String> coursesFromDb = Course.getCoursesFromDB();
        for (String courseName : coursesFromDb) {
            courseListModel.addElement(courseName);
        }

        // Set the model for your JList
        JList<String> courseList = new JList<>(courseListModel);
        courseScrollPane.setViewportView(courseList);  

        // Add course to the JList when a new course is created
        btnAddCourse.addActionListener(e -> {
            String courseName = courseTextField.getText().trim();
            if (!courseName.isEmpty()) {
                int userId = Session.getUserId();  

                // Check if userId is valid (logged in)
                if (userId != -1) {
                    // Create a new course and add it to the database
                    Course newCourse = new Course(courseName);
                    Course.insertCourseIntoDatabase(newCourse, userId);  

                    // Update the list model with the new course
                    courseListModel.addElement(courseName);
                    courseTextField.setText(""); 
                } else {
                    JOptionPane.showMessageDialog(this, "User is not logged in.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please enter a course name.");
            }
        });

        // Create JPopupMenu for right-click menu
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem deleteItem = new JMenuItem("Delete");
        popupMenu.add(deleteItem);

        // Add MouseListener to JList to show the popup menu when right-clicked
        courseList.addMouseListener(new MouseAdapter() {         
            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int index = courseList.locationToIndex(e.getPoint());
                    if (index != -1) {
                        courseList.setSelectedIndex(index); 
                        popupMenu.show(courseList, e.getX(), e.getY()); 
                    }
                }
            }
        });

        // Add action listener to "Delete" menu item
        deleteItem.addActionListener(e -> {
            String selectedCourse = courseList.getSelectedValue();

            if (selectedCourse != null) {
                Course.deleteCourseFromDatabase(selectedCourse);
                courseListModel.removeElement(selectedCourse);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a course to delete.");
            }
        });

        JButton btnCourses = new JButton("Courses");
        btnCourses.addActionListener(e -> panel_left.setVisible(!panel_left.isVisible()));

        panel_bg.add(panel_left);  
    }


    private void initializeRightPanel(JPanel panel_bg) {
        panel_right = new ShadowPanel(new Color(247, 247, 247), 0.4f);
        panel_right.setLayout(new BorderLayout()); 
        panel_right.setBounds(981, 11, 234, 695);       
        panel_bg.add(panel_right);
        
        JPanel panel_buttons = new JPanel();
        panel_buttons.setBackground(new Color(247, 247, 247));
        panel_buttons.setLayout(new FlowLayout(FlowLayout.LEFT));  
        
        JTextField searchTextField = new JTextField(15);  
        searchTextField.setForeground(new Color(0, 0, 128));
        searchTextField.setToolTipText("Enter task name to search");
        panel_buttons.add(searchTextField);  

        JButton btnSortTask = new JButton("");

        // Load the image and scale it to fit the button
        ImageIcon originalIcon = new ImageIcon("src/images/filture.png");
        Image img = originalIcon.getImage(); 
        Image scaledImg = img.getScaledInstance(25, 25, Image.SCALE_SMOOTH); 
        btnSortTask.setIcon(new ImageIcon(scaledImg)); 

        btnSortTask.setForeground(new Color(0, 0, 128));
        btnSortTask.setPreferredSize(new Dimension(25, 25)); 
        panel_buttons.add(btnSortTask);  

        panel_right.add(panel_buttons, BorderLayout.NORTH);

        taskPanelContainer = new JPanel();
        taskPanelContainer.setLayout(new BoxLayout(taskPanelContainer, BoxLayout.Y_AXIS));  
        taskScrollPane = new JScrollPane(taskPanelContainer);  
        taskScrollPane.setBounds(10, 10, 215, 600);  
        taskScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS); 

        panel_right.add(taskScrollPane, BorderLayout.CENTER);  

        List<Task> tasks = Menu.loadTasks("task_table_view");

        for (Task task : tasks) {
            ToDoCard toDoCard = new ToDoCard(task, taskListModel); 
            taskPanelContainer.add(toDoCard);  
        }
        
        searchTextField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                searchTasks(searchTextField.getText());  

        // Revalidate and repaint the container to update the UI after adding the cards
        taskPanelContainer.revalidate();
        taskPanelContainer.repaint();
        taskScrollPane.revalidate();
        taskScrollPane.repaint();
    }
            
            @Override
            public void removeUpdate(DocumentEvent e) {
                searchTasks(searchTextField.getText());  
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                searchTasks(searchTextField.getText());  
            }
        });

        // Action listener for Sort Task button
        btnSortTask.addActionListener(e -> {
            String[] options = {"Due Date", "Priority"};
            String choice = (String) JOptionPane.showInputDialog(
                    this,
                    "Select sorting option:",
                    "Sort Tasks",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            if (choice != null) {
            	sortTasks(choice);
            }
        });
    }

    // Method for searching tasks based on the query
    private void searchTasks(String query) {
        taskPanelContainer.removeAll();

        // Fetch tasks from database or task list and filter based on the query
        List<Task> tasks = Menu.loadTasks("task_table_view");
        for (Task task : tasks) {
            if (task.getTaskName().toLowerCase().contains(query.toLowerCase())) {
                ToDoCard toDoCard = new ToDoCard(task, taskListModel);  
                taskPanelContainer.add(toDoCard);
            }
        }

        // Revalidate and repaint to show the filtered tasks
        taskPanelContainer.revalidate();
        taskPanelContainer.repaint();
    }

    // Method for sorting tasks based on the selected criteria
    private void sortTasks(String criteria) {
        taskPanelContainer.removeAll();

        // Fetch tasks from database or task list
        List<Task> tasks = Menu.loadTasks("task_table_view");

        // Sort tasks based on the criteria
        if ("Due Date".equals(criteria)) {
            tasks.sort((task1, task2) -> task1.getDueDate().compareTo(task2.getDueDate()));
        } else if ("Priority".equals(criteria)) {
            tasks.sort((task1, task2) -> task1.getPriority().compareTo(task2.getPriority()));
        }

        // Add sorted tasks to the taskPanelContainer
        for (Task task : tasks) {
            ToDoCard toDoCard = new ToDoCard(task, taskListModel); 
            taskPanelContainer.add(toDoCard);
        }

        // Revalidate and repaint to show the sorted tasks
        taskPanelContainer.revalidate();
        taskPanelContainer.repaint();
    }
    
    private void initializeGpaCalPanel(JPanel panel_bg) {
        panel_gpaCalculator = new JPanel();
        panel_gpaCalculator.setBounds(0, 0, 1223, 720); 
        panel_gpaCalculator.setLayout(new BorderLayout());
        panel_gpaCalculator.setVisible(false);  
        
        GPACalculator gpaCalculator = new GPACalculator();
        panel_gpaCalculator.add(gpaCalculator, BorderLayout.CENTER);
        panel_bg.add(panel_gpaCalculator);
    }

    private void initializeDashboardPanel(JPanel panel_bg) {
        // Initialize the dashboard panel
        panel_dashboard = new JPanel();
        panel_dashboard.setBounds(0, 0, 1223, 720); 
        panel_dashboard.setLayout(new BorderLayout());
        panel_dashboard.setVisible(false);  
        
        // Initialize and add the Dashboard component
        Dashboard dashboard = new Dashboard();
        panel_dashboard.add(dashboard, BorderLayout.CENTER);

        panel_bg.add(panel_dashboard);
    }    
}
