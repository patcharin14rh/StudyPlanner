package planner;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import java.sql.*;

public class Login extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;
	public JLabel usernameLabel, passwordLabel, welcome;
    public JTextField usernameField;
    public JPasswordField passwordField;
    public JButton loginButton, regisButton;
    
    public Login() {
        setTitle("Login Form");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setLayout(null);
        setSize(370, 450);
        setLocationRelativeTo(null);
        setResizable(false);
        
        welcome = new JLabel("Login Form");
        welcome.setFont(new Font("Tahoma", Font.BOLD, 26));
        welcome.setHorizontalAlignment(SwingConstants.CENTER);
        
        usernameLabel = new JLabel("Username : ");
        passwordLabel = new JLabel("Password : ");
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        loginButton = new JButton("Login");
        regisButton = new JButton("Register");
        
        regisButton.setForeground(new Color(0, 0, 128));
        regisButton.setBackground(new Color(255, 255, 255));
        loginButton.setForeground(new Color(255, 255, 255));
        loginButton.setBackground(new Color(0, 0, 128));
        regisButton.setFont(new Font("Tahoma", Font.BOLD, 16));
        loginButton.setFont(new Font("Tahoma", Font.BOLD, 16));
        
        welcome.setBounds(100,40,150,60);
        usernameLabel.setBounds(50,120,200,30);
        passwordLabel.setBounds(50,170,200,30);
        usernameField.setBounds(130,120,180,30);
        passwordField.setBounds(130,170,180,30);
        regisButton.setBounds(80,250,110,30);
        loginButton.setBounds(210,250,100,30);
        
        regisButton.addActionListener(this);
        loginButton.addActionListener(this);

        getContentPane().add(welcome);
        getContentPane().add(usernameLabel);
        getContentPane().add(usernameField);
        getContentPane().add(passwordLabel);
        getContentPane().add(passwordField);
        getContentPane().add(loginButton);
        getContentPane().add(regisButton);
    }
    
    public int loginuser() {
        String name = usernameField.getText();
        String pass = new String(passwordField.getPassword());

        try {
            String sql = String.format("SELECT * FROM user WHERE username = '%s' and password = '%s'", name, pass);
            ResultSet rs = DBConnect.getConnect(sql);

            if (rs != null && rs.next()) {
                int userId = rs.getInt("u_id");
                return userId; 
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return -1;  
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            int userId = loginuser();
            if (userId != -1) {
                Session.setUserId(userId); 
                
                Planner plannerFrame = new Planner();
                plannerFrame.setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(null, "Invalid username or password");
            }
        } else if (e.getSource() == regisButton) {
            Registration registerFrame = new Registration();
            registerFrame.setVisible(true);
            dispose();
        }
    }
}
