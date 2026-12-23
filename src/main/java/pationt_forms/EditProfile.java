package pationt_forms;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;
import raven.swing.blur.BlurChild;
import raven.swing.blur.style.*;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import raven.forms.Login;
import raven.forms.passwordhash;

public class EditProfile extends JPanel {

    private static final Color TEXT_COLOR = new Color(50, 50, 50);//hed lmafrod gray
    private static final float TITLE_FONT_SIZE = 22f;

    private swing.TextField name, email, age;
    private swing.PasswordField oldpass, newpass, confirm;

    private int patientId;

    public EditProfile() {
String nothmn =Login.getuser();
this.patientId = display();

        setOpaque(false);
        setLayout(new BorderLayout());

        BlurChild blurPanel = createBlurPanel();
        info();
        fech();

        add(blurPanel, BorderLayout.CENTER);
        blurPanel.setLayout(new MigLayout("insets 30 30 30 30, fillx,wrap ", "[grow]", "[]"));
        
        JLabel titleLabel = new JLabel("Edit Profile");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, TITLE_FONT_SIZE));
        titleLabel.setForeground(TEXT_COLOR);
        
        JPanel formPanel = new JPanel(new MigLayout("wrap 2", "[right][grow]"));
        formPanel.setOpaque(false);
        
        JButton saveBtn = new JButton("Save Changes");
        saveBtn.addActionListener(e -> update());

        blurPanel.add(titleLabel, "span, wrap");
        blurPanel.add(formPanel, "grow, wrap");
        blurPanel.add(saveBtn, "span");
        
        formPanel.add(new JLabel("Full Name:"));
        formPanel.add(name);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(email);
        formPanel.add(new JLabel("Age:"));
        formPanel.add(age);
        formPanel.add(new JLabel("Old Password:"));
        formPanel.add(oldpass);
        formPanel.add(new JLabel("New Password:"));
        formPanel.add(newpass);
        formPanel.add(new JLabel("Confirm Password:"));
        formPanel.add(confirm);
        
        
        
        //blurPanel.setLayout(new MigLayout("insets 30 30 30 30, fill", "[grow]", "[][grow]"));
        
    }

    private int display() {
        String url = raven.main.Db.URL;
        String user = raven.main.Db.USER;
        String pass = raven.main.Db.PASSWORD;
        String query = "SELECT p.user_id FROM patients p " +
                       "JOIN users u ON p.user_id = u.id " +
                       "WHERE u.username = ?";

        try (Connection conn = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = conn.prepareStatement(query)) {
            String nothmn =Login.getuser();
            ps.setString(1, nothmn);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("user_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Failed to retrieve patient ID: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
        return -1; 
    }

    private BlurChild createBlurPanel() {
        return new BlurChild(new Style()
            .setBlur(10)
            .setBorder(new StyleBorder(10).setBorderWidth(0f).setOpacity(0f))
            .setOverlay(new StyleOverlay(new Color(255, 255, 255), 0.08f)));
    }

    private void info() {
        //blurPanel.setLayout(new MigLayout("insets 30 30 30 30, fill", "[grow]", "[][grow]"));

//        JLabel titleLabel = new JLabel("Edit Profile");
//        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, TITLE_FONT_SIZE));
//        titleLabel.setForeground(TEXT_COLOR);

//        JPanel formPanel = new JPanel(new MigLayout("wrap 2", "[right][grow]"));
//        formPanel.setOpaque(false);

        name = createTextField("");
        email = createTextField("");
        age = createTextField("");
        oldpass = createpasstField("your current pass");
        newpass = createpasstField("new pass");
        confirm = createpasstField("new pass");

//        formPanel.add(new JLabel("Full Name:"));
//        formPanel.add(name);
//        formPanel.add(new JLabel("Email:"));
//        formPanel.add(email);
//        formPanel.add(new JLabel("Age:"));
//        formPanel.add(age);
//        formPanel.add(new JLabel("Old Password:"));
//        formPanel.add(oldpass);
//        formPanel.add(new JLabel("New Password:"));
//        formPanel.add(newpass);
//        formPanel.add(new JLabel("Confirm Password:"));
//        formPanel.add(confirm);

//        JButton saveBtn = new JButton("Save Changes");
//        saveBtn.addActionListener(e -> update());
//
//        blurPanel.add(titleLabel, "span, wrap");
//        blurPanel.add(formPanel, "grow, wrap");
//        blurPanel.add(saveBtn, "span");
    }

    private void fech() {
        if (patientId == -1) {
            JOptionPane.showMessageDialog(this,
                "Unable to load profile: Patient not found.",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String url = raven.main.Db.URL;
        String user = raven.main.Db.USER;
        String pass = raven.main.Db.PASSWORD;
        String query = "SELECT p.full_name, p.age, p.email FROM patients p WHERE p.user_id = ?";

        try (Connection conn = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, patientId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                name.setText(rs.getString("full_name"));
                age.setText(String.valueOf(rs.getInt("age")));
                email.setText(rs.getString("email"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Failed to load profile: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void update() {
        String fullname = name.getText().trim();
        String email1 = email.getText().trim();
        String ageStr = age.getText().trim();
        String oldPass = new String(oldpass.getPassword());
        String newPass = new String(newpass.getPassword());
        String confirmPass = new String(confirm.getPassword());
        String hashedPassword = passwordhash.encryptPassword(newPass);
        

        if (fullname.isEmpty() || email1.isEmpty() || ageStr.isEmpty() || oldPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!newPass.isEmpty() && !newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "New passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String url = raven.main.Db.URL;
        String user = raven.main.Db.USER;
        String pass = raven.main.Db.PASSWORD;

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            String checkSql = "SELECT u.password, u.username FROM users u " +
                              "JOIN patients p ON u.id = p.user_id " +
                              "WHERE p.user_id = ?";
            PreparedStatement psCheck = conn.prepareStatement(checkSql);
            psCheck.setInt(1, patientId);
            ResultSet rs = psCheck.executeQuery();

            if (rs.next()) {
               
                String storedPass = rs.getString("password");
                String decrypted = passwordhash.decryptPassword(storedPass);

                

                if (storedPass.equals(hashedPassword)) {
                    JOptionPane.showMessageDialog(this, "Old password is incorrect.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String updatepatient = "UPDATE patients SET full_name=?, age=?, email=? WHERE user_id=?";
                PreparedStatement psUpdatePatient = conn.prepareStatement(updatepatient);
                psUpdatePatient.setString(1, fullname);
                psUpdatePatient.setInt(2, Integer.parseInt(ageStr));
                psUpdatePatient.setString(3, email1);
                psUpdatePatient.setInt(4, patientId);
                psUpdatePatient.executeUpdate();

                if (!newPass.isEmpty()) {
                    String updateUser = "UPDATE users SET password=? WHERE id=?";
                    PreparedStatement psUpdateUser = conn.prepareStatement(updateUser);
                    psUpdateUser.setString(1, hashedPassword);
                    psUpdateUser.setInt(2, patientId);
                    psUpdateUser.executeUpdate();
                }

                JOptionPane.showMessageDialog(this, "Profile updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);

            } else {
                JOptionPane.showMessageDialog(this, "Patient not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to update profile: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
    private swing.TextField createTextField(String placeholder) {
        swing.TextField txt = new swing.TextField();
        txt.setHint(placeholder);
        txt.putClientProperty(FlatClientProperties.STYLE, "focusWidth:1;innerFocusWidth:0;margin:5");
        txt.setPreferredSize(new Dimension(250, 35));
        return txt;
    }
    private swing.PasswordField createpasstField(String placeholder) {
        swing.PasswordField txt = new swing.PasswordField();
        txt.setHint(placeholder);
        txt.putClientProperty(FlatClientProperties.STYLE, "focusWidth:1;innerFocusWidth:0;margin:5");
        txt.setPreferredSize(new Dimension(250, 35));
        return txt;
    }
    
    
    
    
    
}
