package planner;

import java.sql.*;

public class DBConnect {
    private static Connection conn;
    private static Statement stm;

    private static String url = "jdbc:mysql://localhost:3306/Planner";
    private static String username = "root";
    private static String password = "1234";

    static Connection getConnection() throws SQLException {
        try {
            // ตรวจสอบการเชื่อมต่อฐานข้อมูล
            System.out.println("Connecting to database...");
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new SQLException("Failed to connect to the database.");
        }
    }

    public static ResultSet getConnect(String sql) {
        try {
            if (conn == null || conn.isClosed()) {
                conn = getConnection();
            }

            stm = conn.createStatement();
            return stm.executeQuery(sql);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void getUpdate(String sql) {
        try {
            if (conn == null || conn.isClosed()) {
                conn = getConnection();
            }

            stm = conn.createStatement();
            stm.executeUpdate(sql);
            System.out.println("SQL Update executed: " + sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

	public void disconnect() {
		try {
			stm.close();
			conn.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
