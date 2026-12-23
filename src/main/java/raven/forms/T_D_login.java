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


public class T_D_login extends JPanel {
    
    
private JFrame mainFrame;
    private int i  ;
    public boolean z ;
    public Home home ;
    
   private Runnable onLoginSuccess; 
   
   
    private static String username2;
    private static boolean noo = false;
    private static boolean roo = false;

public T_D_login(JFrame mainFrame, Runnable onLoginSuccess) {
    this.mainFrame = mainFrame;
    this.onLoginSuccess = onLoginSuccess; // Store the callback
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
        //JCheckBox chRememberMe = new JCheckBox("Remember me");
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
        //add(chRememberMe);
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
//                String sql = "SELECT password FROM technicians WHERE username = ?";
//                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
//                    stmt.setString(1, username);
//                    try (ResultSet rs = stmt.executeQuery()) {
//                        if (rs.next()) {
//                            String storedEncrypted = rs.getString("password");
//                            String decrypted = passwordhash.decryptPassword(storedEncrypted);
//
//                            if (decrypted.equals(enteredPassword)) {
//                                noo = true ;
//                                username2 = username;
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
    public void actionPerformed(ActionEvent e) {
        String username = txtUsername.getText().trim();
        String enteredPassword = new String(txtPassword.getPassword()).trim();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(
                    raven.main.Db.URL,
                    raven.main.Db.USER,
                    raven.main.Db.PASSWORD
                )) {

                String sql = "SELECT password, role FROM users WHERE username = ? AND is_active = 1";
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, username);

                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            String storedEncrypted = rs.getString("password");
                            String role = rs.getString("role");
                            String decrypted = passwordhash.decryptPassword(storedEncrypted);

                            if (decrypted.equals(enteredPassword)) {

                                if (role.equalsIgnoreCase("technician")) {
                                    noo = true;      
                                   
                                } 
                                else if (role.equalsIgnoreCase("radiologist")) {
                                    roo = true;      
                                    
                                } else {
                                    JOptionPane.showMessageDialog(frame, "This account is not allowed to log in here.");
                                    return;
                                }

                                username2 = username;
                                mainFrame.dispose();
                                onLoginSuccess.run();

                            } else {
                                JOptionPane.showMessageDialog(frame, "Invalid username or password.");
                            }
                        } else {
                            JOptionPane.showMessageDialog(frame, "Invalid username or password.");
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
    
    
    
    
    public void setuser(String username2){this.username2=username2;}
    public static String getuser(){return username2;}
    
    public void setnoo(boolean noo){this.noo=noo;}
    public static boolean getnoo(){return noo;}
    
    public void setroo(boolean roo){this.roo=roo;}
    public static boolean getroo(){return roo;}
    
    
    
    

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