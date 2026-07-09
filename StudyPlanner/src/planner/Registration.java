package planner;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Registration extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;
	private JLabel welcome, usernameLabel, emailLabel, passwordLabel;
    private JTextField usernameField, emailField;
    private JPasswordField passwordField;
    private JButton backButton, regisButton;

    public Registration() {
        setupFrame();
        initializeComponents();
        addComponents();
        addActionListeners();
    }

    private void setupFrame() {
        setTitle("Register Form");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(370, 450);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(null);
    }

    private void initializeComponents() {
        welcome = createLabel("Register", 100, 40, 150, 60, new Font("Tahoma", Font.BOLD, 26));
        usernameLabel = createLabel("Username:", 50, 120, 200, 30);
        emailLabel = createLabel("Email:", 50, 170, 200, 30);
        passwordLabel = createLabel("Password:", 50, 220, 200, 30);

        usernameField = new JTextField(20);
        emailField = new JTextField(20);
        passwordField = new JPasswordField(20);

        usernameField.setBounds(130, 120, 180, 30);
        emailField.setBounds(130, 170, 180, 30);
        passwordField.setBounds(130, 220, 180, 30);

        regisButton = createButton("Register", 210, 300, 110, 30, Color.white, Color.DARK_GRAY);
        backButton = createButton("Back", 80, 300, 100, 30, Color.DARK_GRAY, Color.ORANGE);
    }

    private JLabel createLabel(String text, int x, int y, int width, int height) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, width, height);
        return label;
    }

    private JLabel createLabel(String text, int x, int y, int width, int height, Font font) {
        JLabel label = createLabel(text, x, y, width, height);
        label.setFont(font);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    private JButton createButton(String text, int x, int y, int width, int height, Color fg, Color bg) {
        JButton button = new JButton(text);
        button.setBounds(x, y, width, height);
        button.setForeground(fg);
        button.setBackground(bg);
        button.setFont(new Font("Tahoma", Font.BOLD, 16));
        return button;
    }

    private void addComponents() {
        add(welcome);
        add(usernameLabel);
        add(usernameField);
        add(emailLabel);
        add(emailField);
        add(passwordLabel);
        add(passwordField);
        add(backButton);
        add(regisButton);
    }

    private void addActionListeners() {
        regisButton.addActionListener(this);
        backButton.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == regisButton) {
            handleRegistration();
        } else if (e.getSource() == backButton) {
            navigateToLogin();
        }
    }

    public void handleRegistration() {
        if (validateInput()) {
            try {
                DBConnect db = new DBConnect();
                String sql = String.format("INSERT INTO user (username, password, email) VALUES ('%s', '%s', '%s')",
                        usernameField.getText(), new String(passwordField.getPassword()), emailField.getText());
                DBConnect.getUpdate(sql);
                db.disconnect();
                JOptionPane.showMessageDialog(null, "Registration Successful!");
                navigateToLogin();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Registration Failed: " + ex.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(null, "Please fill in all fields!");
        }
    }

    public void navigateToLogin() {
        new Login().setVisible(true);
        dispose();
    }

    public boolean validateInput() {
        return !usernameField.getText().isEmpty() &&
               !new String(passwordField.getPassword()).isEmpty() &&
               !emailField.getText().isEmpty();
    }
}
