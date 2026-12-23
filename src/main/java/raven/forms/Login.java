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


public class Login extends JPanel {
    
    
private JFrame mainFrame;
    private int i  ;
    public boolean z ;
    public Home home ;
    
   private Runnable onLoginSuccess; 
   
   
    private static String username1;
    private static boolean yes = false;

public Login(JFrame mainFrame, Runnable onLoginSuccess) {
    this.mainFrame = mainFrame;
    this.onLoginSuccess = onLoginSuccess; 
    init();
}

    private void init() {
        setOpaque(false);
        addMouseListener(new MouseAdapter() {
        });
        setLayout(new MigLayout("wrap,fillx,insets 45 45 50 45", "[fill]"));
        JLabel title = new JLabel("Login to your account", SwingConstants.CENTER);
        JTextField txtUsername = new JTextField();
        JPasswordField txtPassword = new JPasswordField();
        JButton cmdLogin = new JButton("Login");
        title.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold +10");
        
        
        
        txtUsername.putClientProperty(FlatClientProperties.STYLE, "" +
                "margin:5,10,5,10;" +
                "focusWidth:1;" +
                "innerFocusWidth:0");
        
        
        
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "" +
                "margin:5,10,5,10;" +
                "focusWidth:1;" +
                "innerFocusWidth:0;" +
                "showRevealButton:true");
        
        
        cmdLogin.putClientProperty(FlatClientProperties.STYLE, "" +
                "background:$Component.accentColor;" +
                "borderWidth:0;" +
                "focusWidth:0;" +
                "innerFocusWidth:0");
        
        
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your username");
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your password");
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your password");
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter your password");

        add(title);
        add(new JLabel("Username"), "gapy 20");
        add(txtUsername);
        add(new JLabel("Password"), "gapy 10");
        add(txtPassword);
        add(cmdLogin, "gapy 30");
        
        JFrame frame = new JFrame("Patient Signup");
        
        
        
//cmdLogin.addActionListener(new ActionListener() {
//    public void actionPerformed(ActionEvent e) {
//        String username = txtUsername.getText();
//        String enteredPassword = new String(txtPassword.getPassword());
//
//        try {
//            Class.forName("com.mysql.cj.jdbc.Driver");
//            try (Connection conn = DriverManager.getConnection(
//                    raven.main.Db.URL,
//                    raven.main.Db.USER,
//                    raven.main.Db.PASSWORD
//                )) {
//
//                String sql = "SELECT password FROM users WHERE username = ?";
//                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
//                    stmt.setString(1, username);
//                    try (ResultSet rs = stmt.executeQuery()) {
//                        if (rs.next()) {
//                            String storedEncrypted = rs.getString("password");
//                            String decrypted = passwordhash.decryptPassword(storedEncrypted);
//
//                            if (decrypted.equals(enteredPassword)) {
//                                yes = true ;
//                                username1 = username;
//                                mainFrame.dispose();
//                                onLoginSuccess.run();
//                            } else {
//                                JOptionPane.showMessageDialog(frame, "Invalid username or password.");
//                            }
//                        } else {
//                            JOptionPane.showMessageDialog(frame, "Invalid username or password.");
//                        }
//                    }
//                }
//            }
//        } catch (Exception ex) {
//            JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
//            ex.printStackTrace();
//        }
//    }
//});



cmdLogin.addActionListener(new ActionListener() {
    private int failedAttempts = 0;
    private long lockoutEndTime = 0;  

    public void actionPerformed(ActionEvent e) {
        String username = txtUsername.getText().trim();
        String enteredPassword = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || enteredPassword.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please enter both username and password.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        long currentTime = System.currentTimeMillis();
        if (currentTime < lockoutEndTime) {
            long remaining = (lockoutEndTime - currentTime) / 1000;
            JOptionPane.showMessageDialog(frame,
                    "Too many failed attempts. Try again in " + remaining + " seconds.",
                    "Account Locked",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(
                    raven.main.Db.URL,
                    raven.main.Db.USER,
                    raven.main.Db.PASSWORD
            )) {

                String sql = "SELECT password FROM users WHERE username = ? AND role = 'patient' AND is_active = TRUE";
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, username);

                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            String storedEncrypted = rs.getString("password");
                            String decrypted = passwordhash.decryptPassword(storedEncrypted);

                            if (decrypted.equals(enteredPassword)) {
                                
                                failedAttempts = 0;  
                                yes = true;
                                username1 = username;
                                mainFrame.dispose();
                                onLoginSuccess.run();
                            } else {
                                
                                failedAttempts++;//hay lal password
                                if (failedAttempts >= 3) {
                                    lockoutEndTime = System.currentTimeMillis() + (3 * 60 * 1000); //hay la ysyro bel min
                                    JOptionPane.showMessageDialog(frame,
                                            "Too many failed attempts. Account locked for 3 minutes.",
                                            "Account Locked",
                                            JOptionPane.ERROR_MESSAGE);
                                } else {
                                    JOptionPane.showMessageDialog(frame,
                                            "Invalid username or password. Attempts left: " + (3 - failedAttempts),//hawn men2olo ba3d 3endak 2aday lak faneeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeen
                                            "Login Failed",
                                            JOptionPane.ERROR_MESSAGE);
                                }
                            }
                        } else {
                            failedAttempts++;//w hayde lal username
                            if (failedAttempts >= 3) {
                                lockoutEndTime = System.currentTimeMillis() + (3 * 60 * 1000); 
                                JOptionPane.showMessageDialog(frame,
                                        "Too many failed attempts. Account locked for 3 minutes.",
                                        "Account Locked",
                                        JOptionPane.ERROR_MESSAGE);
                            } else {
                                JOptionPane.showMessageDialog(frame,
                                        "Invalid username or password. Attempts left: " + (3 - failedAttempts),
                                        "Login Failed",
                                        JOptionPane.ERROR_MESSAGE);
                            }
                        }
                    }
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
});



 
 
      
        
    }
    
    
    
    
    public void setuser(String username1){this.username1=username1;}
    public static String getuser(){return username1;}
    
    public void setyes(boolean yes){this.yes=yes;}
    public static boolean getyes(){return yes;}
    
    
    
    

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