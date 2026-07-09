package planner;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Dashboard extends JPanel {
	private static final long serialVersionUID = 1L;

	public Dashboard() {
        setLayout(new GridLayout(2, 2)); 

        //Task Status Bar Chart
        DefaultCategoryDataset barDataset = getTaskDataFromDatabase();
        JFreeChart barChart = ChartFactory.createBarChart(
                "Task Status Chart", 
                "Status",           
                "Task Count",        
                barDataset);
        customizeBarChart(barChart);
        ChartPanel barChartPanel = new ChartPanel(barChart);
        barChartPanel.setBackground(new Color(240, 248, 255));  
        barChartPanel.setPreferredSize(new Dimension(600, 400)); 

        //Pie Chart:Course Distribution (task_view)
        DefaultPieDataset pieDataset = getPieChartDataFromBarChartView();
        JFreeChart pieChart = ChartFactory.createPieChart(
                "Course Distribution by User",
                pieDataset,
                true, 
                true,
                false);
        customizePieChart(pieChart);

        //Course Count Per User
        DefaultCategoryDataset courseBarDataset = getCourseTaskData();
        JFreeChart courseBarChart = ChartFactory.createBarChart(
                "Task Status Object",
                "Object",              
                "Course Count",         
                courseBarDataset);
        customizeBarChart(courseBarChart);

        // เพิ่มกราฟทั้งหมดลงใน JPanel
        add(barChartPanel);

        // เพิ่มหน้าแสดงผลลัพธ์จาก status_view
        JPanel panel = new JPanel();
        add(panel);
        ChartPanel courseBarChartPanel = new ChartPanel(courseBarChart);
        courseBarChartPanel.setBackground(new Color(240, 248, 255));  
        panel.add(courseBarChartPanel);
        courseBarChartPanel.setPreferredSize(new Dimension(650, 350)); 

        // เพิ่ม JPanel เพื่อแสดงข้อความ statusText
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BorderLayout());
        statusPanel.setBounds(0, 366, 644, 366); 
        add(statusPanel);

        // เพิ่ม JLabel เพื่อแสดงข้อความ
        JLabel statusLabel = new JLabel();
        statusLabel.setBackground(new Color(240, 248, 255));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setVerticalAlignment(SwingConstants.CENTER);
        statusPanel.add(statusLabel, BorderLayout.CENTER);

        // ดึงข้อมูลจากฐานข้อมูลและแสดงผลลัพธ์เป็นข้อความ
        StringBuilder statusText = new StringBuilder();
        DBConnect dbConnect = new DBConnect();
        ResultSet rs = DBConnect.getConnect("SELECT status, task_count FROM status_view");

        try {
            while (rs.next()) {
                String status = rs.getString("status");
                long taskCount = rs.getLong("task_count");
                statusText.append(taskCount).append(" Task Have Been ").append(status).append("<br>");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            dbConnect.disconnect();
        }

        // แสดงข้อความใน JLabel
        statusLabel.setText("<html>" + statusText.toString() + "</html>");

        // เพิ่มกราฟวงกลม Task Distribution
        ChartPanel pieChartPanel = new ChartPanel(pieChart);
        pieChartPanel.setPreferredSize(new Dimension(600, 600));
        add(pieChartPanel);       
    }

    // ดึงข้อมูลสำหรับกราฟแท่ง Task Status
    private DefaultCategoryDataset getTaskDataFromDatabase() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        DBConnect dbConnect = new DBConnect();
        ResultSet rs = DBConnect.getConnect("SELECT status, task_count FROM status_view");

        try {
            while (rs.next()) {
                String status = rs.getString("status");
                long taskCount = rs.getLong("task_count");
                dataset.addValue(taskCount, "Task Count", status); 
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            dbConnect.disconnect();
        }

        return dataset;
    }

    // ดึงข้อมูลสำหรับกราฟวงกลมจาก task_view
    private DefaultPieDataset getPieChartDataFromBarChartView() {
        DefaultPieDataset dataset = new DefaultPieDataset();
        DBConnect dbConnect = new DBConnect();
        ResultSet rs = DBConnect.getConnect("SELECT course_name, task_count FROM task_view");

        try {
            while (rs.next()) {
                String courseName = rs.getString("course_name"); 
                long taskCount = rs.getLong("task_count"); 
                dataset.setValue(courseName, taskCount);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            dbConnect.disconnect();
        }

        return dataset;
    }

    // ดึงข้อมูลสำหรับกราฟแท่ง Course Count Per Course
    private DefaultCategoryDataset getCourseTaskData() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        DBConnect dbConnect = new DBConnect();
        ResultSet rs = DBConnect.getConnect("SELECT course_name, task_count FROM task_view");

        try {
            while (rs.next()) {
                String courseName = rs.getString("course_name"); 
                long taskCount = rs.getLong("task_count"); 
                dataset.addValue(taskCount, "Task Count", courseName); 
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            dbConnect.disconnect();
        }

        return dataset;
    }

    // ปรับแต่งสีของกราฟแท่ง
    private void customizeBarChart(JFreeChart chart) {
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(245, 245, 245));
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        BarRenderer renderer = new BarRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
            public Paint getItemPaint(int row, int col) {
                if (col % 2 == 0) {
                    return new Color(30, 144, 255); // สีฟ้า
                } else {
                    return new Color(135, 206, 250); // สีฟ้าอ่อน
                }
            }
        };
        plot.setRenderer(renderer);
        chart.removeLegend();
        chart.getTitle().setFont(new Font("Arial", Font.BOLD, 16));
    }

    private void customizePieChart(JFreeChart chart) {
        // แปลงกราฟให้เป็น PiePlot
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(new Color(245, 245, 245));
        plot.setInteriorGap(0.05); 

        // ดึงข้อมูลจาก dataset ของ PiePlot
        DefaultPieDataset dataset = (DefaultPieDataset) plot.getDataset();

        // ลูปผ่าน keys ใน dataset และกำหนดสีให้กับแต่ละส่วน
        for (int i = 0; i < dataset.getItemCount(); i++) {
            Comparable key = dataset.getKey(i); 
            plot.setSectionPaint(key, getRandomColor(i, dataset.getItemCount()));
        }

        // ปรับแต่งฟอนต์ของกราฟวงกลม
        chart.getTitle().setFont(new Font("Arial", Font.BOLD, 16));
    }

 // ฟังก์ชันสำหรับการไล่สีจากน้ำเงินเข้มไปอ่อน
    private Color getRandomColor(int index, int totalItems) {
        int blue = 255 - (int)((index / (double)totalItems) * 155);
        int red = 0; 
        int green = 0; 

        return new Color(red, green, blue);
    }
}
