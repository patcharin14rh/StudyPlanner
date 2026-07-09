package planner;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Course {
    private String name;

    private static List<Course> courseList = new ArrayList<>();


    public Course(String name) {
        this.name = name;       
        if (!courseExists(name)) {
            courseList.add(this); 
            insertCourseIntoDatabase(this, 0);
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public static List<Course> getAllCourses() {
        return courseList;
    }

    @Override
    public String toString() {
        return name;
    }

    public static void addCourse(Course newCourse) {
        if (newCourse != null && !courseList.contains(newCourse)) {
            courseList.add(newCourse);
            if (!courseExists(newCourse.getName())) {
                insertCourseIntoDatabase(newCourse, 0);
            }
        }
    }

    private static boolean courseExists(String courseName) {
        String query = "SELECT 1 FROM course WHERE course = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, courseName);
            ResultSet rs = pst.executeQuery();
            return rs.next();  
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public static void insertCourseIntoDatabase(Course course, int userId) {
        if (!userExists(userId)) {
            System.out.println("User ID does not exist. Cannot insert course.");
        }

        String query = "INSERT INTO course (course, u_id) VALUES (?, ?)";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, course.getName());  
            pst.setInt(2, userId); 
            pst.executeUpdate();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

 
    private static boolean userExists(int userId) {
        String query = "SELECT 1 FROM user WHERE u_id = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            return rs.next();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return false;
    }


    public static List<String> getCoursesFromDB() {
        List<String> courseNames = new ArrayList<>();

        String query = "SELECT course FROM course"; 

        try (Connection conn = DBConnect.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                courseNames.add(rs.getString("course"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        return courseNames;
    }


    public static void deleteCourseFromDatabase(String courseName) {
        try (Connection conn = DBConnect.getConnection()) {            
            int courseId = getCourseIdByName(courseName);
            if (courseId == -1) {
                System.out.println("Course not found.");
                return;
            }

            String deleteTasksQuery = "DELETE FROM task WHERE c_id = ?";
            try (PreparedStatement pst = conn.prepareStatement(deleteTasksQuery)) {
                pst.setInt(1, courseId);
                pst.executeUpdate();
            }

            String query = "DELETE FROM course WHERE c_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, courseId);
                int rowsAffected = stmt.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("Course deleted successfully.");
                } else {
                    System.out.println("No course found with the given name.");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Get the course ID by name
    public static int getCourseIdByName(String courseName) {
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

    public static ResultSet getCoursesByUserId(int userId) {
        ResultSet rs = null;
        String sql = "SELECT * FROM course WHERE u_id = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, userId);
            rs = pst.executeQuery();  
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return rs;
    }

    public static void displayUserCourses() {
        ResultSet rs = getCoursesByUserId(Session.getUserId());

        try {
            while (rs != null && rs.next()) {
                int cId = rs.getInt("c_id");
                String courseName = rs.getString("course");
                System.out.println("Course ID: " + cId + ", Course Name: " + courseName);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
