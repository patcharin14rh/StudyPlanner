package planner;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;

public class GPACalculator extends JPanel {  
    private static final long serialVersionUID = 1L;
    private JTextField targetField;
    private JTable subjectTable;
    private JLabel probabilityLabel;
    private JLabel evaluationLabel;

    private double calculatedGPA = 0.0;
    private Color circleColor = new Color(220, 220, 220); 

    public GPACalculator() { 
        JPanel leftPanel = new JPanel(new BorderLayout());
        JPanel rightPanel = new JPanel(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(2, 1));

        JPanel targetPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel targetLabel = new JLabel("Your Target:");
        targetLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        targetField = new JTextField(15);
        targetField.setFont(new Font("Courier New", Font.ITALIC, 14)); 
        targetPanel.add(targetLabel);
        targetPanel.add(targetField);

        inputPanel.add(targetPanel);

        JLabel subjectLabel = new JLabel("", SwingConstants.LEFT);
        subjectLabel.setFont(new Font("Verdana", Font.BOLD, 16)); 
        String[] columnNames = {"Subject", "Grade", "Credit"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        subjectTable = new JTable(tableModel);
        subjectTable.setFont(new Font("Calibri", Font.PLAIN, 12)); 

        JComboBox<String> gradeComboBox = new JComboBox<>(new String[]{"A", "B+", "B", "C+", "C", "D+", "D", "F"});
        subjectTable.getColumnModel().getColumn(1).setCellEditor(new DefaultCellEditor(gradeComboBox));

        JComboBox<String> creditComboBox = new JComboBox<>(new String[]{"1", "2", "3", "4", "5"});
        subjectTable.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(creditComboBox));

        JScrollPane scrollPane = new JScrollPane(subjectTable);

        subjectTable.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 128), 2));

        JTableHeader header = subjectTable.getTableHeader();
        header.setBackground(new Color(0, 0, 128));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 12)); 

        subjectTable.setBackground(new Color(240, 240, 240));
        subjectTable.setGridColor(new Color(0, 0, 128)); 

        inputPanel.add(subjectLabel);
        leftPanel.add(inputPanel, BorderLayout.NORTH);
        leftPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton calculateButton = new JButton("Calculate");
        calculateButton.setFont(new Font("Tahoma", Font.BOLD, 14));
        JButton clearButton = new JButton("Clear");
        clearButton.setFont(new Font("Comic Sans MS", Font.PLAIN, 14)); 

        calculateButton.setBackground(new Color(0, 0, 128));  
        calculateButton.setForeground(Color.WHITE);

        clearButton.setForeground(new Color(0, 0, 128));
        clearButton.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 128)));

        buttonPanel.add(calculateButton);
        buttonPanel.add(clearButton);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);        

        JPanel circlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                g.setColor(circleColor);
                g.fillOval(60, 60, 180, 180);

                // Draw calculated GPA in the center of the circle
                if (calculatedGPA > 0.0) {
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("Arial", Font.BOLD, 20));
                    String gpaText = String.format("%.2f", calculatedGPA);
                    FontMetrics metrics = g.getFontMetrics();
                    int x = 60 + (180 - metrics.stringWidth(gpaText)) / 2;
                    int y = 60 + ((180 - metrics.getHeight()) / 2) + metrics.getAscent();
                    g.drawString(gpaText, x, y);
                }
            }
        };

        circlePanel.setPreferredSize(new Dimension(300, 300));
        
        JLabel resultLabel = new JLabel("The Result", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Arial", Font.PLAIN, 18)); 
        probabilityLabel = new JLabel("", SwingConstants.CENTER);
        evaluationLabel = new JLabel("", SwingConstants.CENTER);
        evaluationLabel.setVerticalAlignment(SwingConstants.TOP);

        JPanel circleAndLabelsPanel = new JPanel();
        circleAndLabelsPanel.setLayout(new BorderLayout());
        circleAndLabelsPanel.add(circlePanel, BorderLayout.CENTER);

        circleAndLabelsPanel.add(probabilityLabel, BorderLayout.NORTH);

        evaluationLabel.setFont(new Font("Verdana", Font.BOLD, 16));
        evaluationLabel.setBorder(BorderFactory.createEmptyBorder(150, 0, 0, 0));
        circleAndLabelsPanel.add(evaluationLabel, BorderLayout.SOUTH);

        rightPanel.add(resultLabel, BorderLayout.NORTH);
        rightPanel.add(circleAndLabelsPanel, BorderLayout.CENTER);

        this.setLayout(new BorderLayout());
        this.add(leftPanel, BorderLayout.CENTER);
        this.add(rightPanel, BorderLayout.EAST);

        HashMap<String, Double> gradeMap = new HashMap<>();
        gradeMap.put("A", 4.0);
        gradeMap.put("B+", 3.5);
        gradeMap.put("B", 3.0);
        gradeMap.put("C+", 2.5);
        gradeMap.put("C", 2.0);
        gradeMap.put("D+", 1.5);
        gradeMap.put("D", 1.0);
        gradeMap.put("F", 0.0);

        calculateButton.addActionListener(e -> {
            try {
                double totalCredits = 0.0;
                double totalPoints = 0.0;

                // คำนวณ GPA
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    String gradeStr = (String) tableModel.getValueAt(i, 1);
                    String creditStr = tableModel.getValueAt(i, 2).toString();

                    if (gradeStr != null && !gradeStr.isEmpty() && creditStr != null && !creditStr.isEmpty()) {
                        Double gradeValue = gradeMap.get(gradeStr);
                        if (gradeValue == null) {
                            throw new IllegalArgumentException("Invalid grade: " + gradeStr);
                        }

                        double credit = Double.parseDouble(creditStr);
                        totalPoints += gradeValue * credit;
                        totalCredits += credit;
                    }
                }

                if (totalCredits > 0) {
                    calculatedGPA = totalPoints / totalCredits;
                } else {
                    calculatedGPA = 0.0;
                }

                String targetGPA = targetField.getText();
                try {
                    double target = Double.parseDouble(targetGPA);
                    GPAEvaluation evaluation = new PossibleGPAEvaluation(calculatedGPA);
                    evaluation.evaluate(target);

                    evaluationLabel.setText(evaluation.getEvaluationMessage());
                    if (evaluation.getEvaluationMessage().equals("POSSIBLE")) {
                        circleColor = new Color(0, 0, 128);  // สีกรมท่า
                    } else {
                        circleColor = new Color(255, 94, 1);  // สีส้ม
                    }
                } catch (NumberFormatException ex) {
                    evaluationLabel.setText("Invalid target GPA");
                }

                circlePanel.repaint();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        clearButton.addActionListener(e -> {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                tableModel.setValueAt("", i, 1); 
                tableModel.setValueAt("", i, 2);
            }

            targetField.setText("");
            calculatedGPA = 0.0; 
            evaluationLabel.setText(""); 
            probabilityLabel.setText("");
            circlePanel.repaint();
        });

        loadSubjectsFromDatabase(tableModel);
    }

    private void loadSubjectsFromDatabase(DefaultTableModel tableModel) {
        try (Connection conn = DBConnect.getConnection();) {
            String query = "SELECT course FROM course";
            PreparedStatement pst = conn.prepareStatement(query);
            ResultSet resultSet = pst.executeQuery();

            tableModel.setRowCount(0);
            while (resultSet.next()) {
                String course = resultSet.getString("course");
                tableModel.addRow(new Object[]{course, "", ""});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load subjects: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
