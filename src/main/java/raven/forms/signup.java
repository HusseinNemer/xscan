





package raven.forms;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.util.UIScale;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;



public class signup extends JPanel {

    public signup() {
        init();
    }

    private void init() {
        setOpaque(false);
        addMouseListener(new MouseAdapter() {
        });
        setLayout(new MigLayout("wrap,fillx,insets 45 45 50 45", "[fill]"));
        JLabel title = new JLabel();
        
        JTextField txtusername = new JTextField();
        JPasswordField txtUPassword = new JPasswordField();
        JTextField txtage = new JTextField();
        JTextField txtemail = new JTextField();
        JTextField txtname = new JTextField();        
        
        
        
        JButton cmdsignup = new JButton("sign up");
        
        
        txtusername.putClientProperty(FlatClientProperties.STYLE, "" +
                "margin:5,10,5,10;" +
                "focusWidth:1;" +
                "innerFocusWidth:0");
        
        txtage.putClientProperty(FlatClientProperties.STYLE, "" +
                "margin:5,10,5,10;" +
                "focusWidth:1;" +
                "innerFocusWidth:0");
        
        txtemail.putClientProperty(FlatClientProperties.STYLE, "" +
                "margin:5,10,5,10;" +
                "focusWidth:1;" +
                "innerFocusWidth:0");
        
        txtname.putClientProperty(FlatClientProperties.STYLE, "" +
                "margin:5,10,5,10;" +
                "focusWidth:1;" +
                "innerFocusWidth:0");
        
        txtUPassword.putClientProperty(FlatClientProperties.STYLE, "" +
                "margin:5,10,5,10;" +
                "focusWidth:1;" +
                "innerFocusWidth:0;" +
                "showRevealButton:true");
        
        
        cmdsignup.putClientProperty(FlatClientProperties.STYLE, "" +
                "background:$Component.accentColor;" +
                "borderWidth:0;" +
                "focusWidth:0;" +
                "innerFocusWidth:0");
        
        
        txtusername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your username");
        txtUPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your password");
        txtemail.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your email");
        txtage.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your age");
        txtname.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your Full_Name");
        
        
        

        add(title);
        add(new JLabel("Username"), "gapy 20");
        add(txtusername);
        
        add(title);
        add(new JLabel("Email"), "gapy 10");
        add(txtemail);
        
        add(title);
        add(new JLabel("Name"), "gapy 10");
        add(txtname);
        
        add(title);
        add(new JLabel("Age"), "gapy 10");
        add(txtage);
   

        add(new JLabel("Password"), "gapy 10");
        add(txtUPassword);
        
       
        
        
        
        
        
        
        add(cmdsignup, "gapy 30");
        




JFrame frame = new JFrame("Patient Signup");
//cmdsignup.addActionListener(new ActionListener() {
//            //MessageAlerts.getInstance().showMessage("Data Saving Failure", "Oops! We encountered an issue while attemptin");
//            public void actionPerformed(ActionEvent e) {
//                String fullName = txtname.getText();
//                String username = txtusername.getText();
//                String email = txtemail.getText();
//                String password = new String(txtUPassword.getPassword());
//                int age = Integer.parseInt(txtage.getText());
//
//                try {
//                    // JDBC Connection
//                    Class.forName("com.mysql.cj.jdbc.Driver");
//                    Connection conn = DriverManager.getConnection(
//                        raven.main.Db.URL,
//                        raven.main.Db.USER,
//                        raven.main.Db.PASSWORD
//                    );
//                    
//                    String plainPassword = new String(txtUPassword.getPassword());
//                    String hashedPassword = passwordhash.encryptPassword(plainPassword);
//
//                    String sql = "INSERT INTO users (username, email, password, full_name, age) VALUES (?, ?, ?, ?, ?)";
//                    PreparedStatement stmt = conn.prepareStatement(sql);
//                    stmt.setString(1, username);
//                    stmt.setString(2, email);
//                    stmt.setString(3, hashedPassword);
//                    stmt.setString(4, fullName);
//                    stmt.setInt(5, age);
//
//                    int result = stmt.executeUpdate();
//                    if (result > 0) {
////                        MessageAlerts.getInstance().showMessage("Data Saving Failure", "Oops! We encountered an issue while attempting to save your data. Please try again later or contact support for assistance. Apologies for any inconvenience caused.", MessageAlerts.MessageType.ERROR, MessageAlerts.OK_OPTION, new PopupCallbackAction() {
////            @Override
////            public void action(PopupController pc, int i) {
////                if (i == MessageAlerts.OK_OPTION) {
////                    System.out.println("Click ok");
////                }
////            }
////        }); hed animation bas ma byemshe 7alo fy video bel back ground
//
//    JOptionPane.showMessageDialog(frame, "welcome to ower app");
//                    } else {
//                        //JOptionPane.showMessageDialog(frame, "Signup failed.");
//                        System.out.println("hmn1");
//                    }
//
//                    stmt.close();
//                    conn.close();
//                } catch (Exception ex) {
//                    JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
//                }
//            }
//        });

cmdsignup.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        String fullName = txtname.getText().trim();
        String username = txtusername.getText().trim();
        String email = txtemail.getText().trim();
        String password = new String(txtUPassword.getPassword()).trim();
        String ageText = txtage.getText().trim();

        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty() || ageText.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please fill in all fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return; 
        }

        if (password.length() < 8) {
            JOptionPane.showMessageDialog(frame, "Password must be at least 8 characters long.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!password.matches(".*[@#$%^&+=!].*")) {
            JOptionPane.showMessageDialog(frame, "Password must contain at least one special character (@, #, $, %, ^, &, +, =, !).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Age must be a valid number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                raven.main.Db.URL,
                raven.main.Db.USER,
                raven.main.Db.PASSWORD
            );

            conn.setAutoCommit(false); 

            String hashedPassword = passwordhash.encryptPassword(password);

            String sqlUser = "INSERT INTO users (username, password, role) VALUES (?, ?, 'patient')";
            PreparedStatement stmtUser = conn.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS);
            stmtUser.setString(1, username);
            stmtUser.setString(2, hashedPassword);
            stmtUser.executeUpdate();

            ResultSet rs = stmtUser.getGeneratedKeys();
            int userId = -1;
            if (rs.next()) {
                userId = rs.getInt(1);
            }
            rs.close();
            stmtUser.close();

            if (userId == -1) {
                throw new SQLException("Failed to get user ID.");
            }

            String sqlPatient = "INSERT INTO patients (user_id, full_name, age, email) VALUES (?, ?, ?, ?)";
            PreparedStatement stmtPatient = conn.prepareStatement(sqlPatient);
            stmtPatient.setInt(1, userId);
            stmtPatient.setString(2, fullName);
            stmtPatient.setInt(3, age);
            stmtPatient.setString(4, email);
            stmtPatient.executeUpdate();
            stmtPatient.close();

            conn.commit();
            conn.setAutoCommit(true);

            JOptionPane.showMessageDialog(frame, "Welcome to our app!");
            conn.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
        }
    }
});





        
        
        

    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int arc = UIScale.scale(20);
        g2.setColor(getBackground());
        g2.setComposite(AlphaComposite.SrcOver.derive(0.6f));
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), arc, arc));
        g2.dispose();
        super.paintComponent(g);
    }
}
