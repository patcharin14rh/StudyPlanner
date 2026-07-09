package planner;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ToDoCard extends Menu {
    private static final long serialVersionUID = 1L;
    private JLabel taskLabel;

    public ToDoCard(Task task, DefaultListModel<Task> taskListModel) {
        setBackground(new Color(255, 255, 255));
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(206, 118));  
        setMaximumSize(new Dimension(206, 118)); 

        taskLabel = new JLabel("<html><b>" + "</b></html>");
        taskLabel.setFont(new Font("Dialog", Font.PLAIN, 16));
        taskLabel.setForeground(new Color(51, 51, 51));
        taskLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new GridLayout(2, 1, 5, 5));
        detailsPanel.setBackground(new Color(247, 247, 247));
        JLabel label = new JLabel("Due Date: " + task.getDueDate());
        label.setBackground(new Color(255, 255, 255));
        detailsPanel.add(label);
        JLabel label_1 = new JLabel("Priority: " + task.getPriority());
        label_1.setBackground(new Color(255, 255, 255));
        detailsPanel.add(label_1);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(255, 255, 255));
        buttonPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));

        // Edit Button
        JButton editButton = new JButton("");
        ImageIcon editIcon = new ImageIcon("src/images/edit.png");
        Image editImage = editIcon.getImage(); 
        Image scaledEditImage = editImage.getScaledInstance(20, 20, Image.SCALE_SMOOTH); 
        editButton.setIcon(new ImageIcon(scaledEditImage)); 
        editButton.setFont(new Font("Tahoma", Font.PLAIN, 10));
        editButton.setBackground(new Color(0, 139, 139));  
        editButton.setForeground(Color.WHITE);  
        editButton.setPreferredSize(new Dimension(25, 25));  
        editButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Open TaskInputDialog to edit the task
                TaskInputDialog inputDialog = new TaskInputDialog((JFrame) SwingUtilities.getWindowAncestor(ToDoCard.this), taskListModel, task);
                inputDialog.setVisible(true);  
            }
        });
        buttonPanel.add(editButton);

        // Complete Button
        JButton completeButton = new JButton("");
        ImageIcon completeIcon = new ImageIcon("src/images/complete.png");
        Image completeImage = completeIcon.getImage(); 
        Image scaledCompleteImage = completeImage.getScaledInstance(20, 20, Image.SCALE_SMOOTH); 
        completeButton.setIcon(new ImageIcon(scaledCompleteImage)); 
        completeButton.setFont(new Font("Tahoma", Font.PLAIN, 10));
        completeButton.setBackground(new Color(34, 139, 34));  
        completeButton.setForeground(Color.WHITE);  
        completeButton.setPreferredSize(new Dimension(25, 25));  
        completeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                task.setStatus("complete");
                setBackground(new Color(200, 255, 200));  
                taskLabel.setForeground(new Color(34, 139, 34));  
                completeButton.setEnabled(false);  

                JPanel taskPanelContainer = (JPanel) getParent();
                if (taskPanelContainer != null) {
                    taskPanelContainer.remove(ToDoCard.this);  
                    taskPanelContainer.revalidate();  
                    taskPanelContainer.repaint(); 
                }

                updatetasktatusInDatabase(task);
            }
        });
        buttonPanel.add(completeButton);

        // Delete Button
        JButton deleteButton = new JButton("");
        ImageIcon deleteIcon = new ImageIcon("src/images/delete.png");
        Image deleteImage = deleteIcon.getImage(); 
        Image scaledDeleteImage = deleteImage.getScaledInstance(20, 20, Image.SCALE_SMOOTH); 
        deleteButton.setIcon(new ImageIcon(scaledDeleteImage)); 
        deleteButton.setFont(new Font("Tahoma", Font.PLAIN, 10));
        deleteButton.setBackground(new Color(255, 0, 0));  
        deleteButton.setForeground(Color.WHITE);  
        deleteButton.setPreferredSize(new Dimension(25, 25));  

        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int response = JOptionPane.showConfirmDialog(ToDoCard.this, 
                    "Are you sure you want to delete this task?", "Confirm Delete", 
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

                if (response == JOptionPane.YES_OPTION) {
                    deleteTaskFromDatabase(task);

                    Container parent = getParent();  
                    if (parent != null) {
                        parent.remove(ToDoCard.this);  
                        parent.revalidate();  
                        parent.repaint(); 
                    }
                }
            }
        });
        buttonPanel.add(deleteButton);

        add(taskLabel, BorderLayout.NORTH);
        add(detailsPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setBorder(BorderFactory.createTitledBorder(
            new LineBorder(new Color(0, 0, 139), 2), task.getTaskName(), TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 16), new Color(0, 0, 139)  
        ));
    }
    
    private void updatetasktatusInDatabase(Task task) {
        String query = "UPDATE task SET status = ? WHERE t_id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, task.getStatus());
            pst.setInt(2, task.getTaskId());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void deleteTaskFromDatabase(Task task) {
        String query = "DELETE FROM task WHERE t_id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, task.getTaskId());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}