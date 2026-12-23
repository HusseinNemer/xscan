package pationt_forms;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;
import raven.swing.blur.BlurChild;
import raven.swing.blur.style.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;
import raven.forms.Login;

public class schedual_view extends JPanel {

    private static final Color PRIMARY_COLOR = new Color(59, 130, 246);
    private static final Color TEXT_COLOR = new Color(50, 50, 50);
    private static final float TITLE_FONT_SIZE = 22f;

    private final JButton deleteButton;
    private final JPanel ta7dyd;

   
    private final List<JCheckBox> checkBoxes = new ArrayList<>();//checkboxes lezem ye7tewe 3a kol l check box
    private final List<Integer> ssid = new ArrayList<>();

    public schedual_view() {
        setOpaque(false);
        setLayout(new BorderLayout());

        BlurChild blurPanel = createBlurPanel();
        deleteButton = DeleteButton();

        ta7dyd = new JPanel();
        ta7dyd.setOpaque(false);
        ta7dyd.setLayout(new BoxLayout(ta7dyd, BoxLayout.Y_AXIS));

        buildUI(blurPanel);
        loadLabels(ta7dyd);
    }

    private BlurChild createBlurPanel() {
        return new BlurChild(new Style()
            .setBlur(10)
            .setBorder(new StyleBorder(10).setBorderWidth(0f).setOpacity(0f))
            .setOverlay(new StyleOverlay(new Color(255, 255, 255), 0.08f)));
    }

    private JButton DeleteButton() {
        JButton button = new JButton("Delete");
        button.putClientProperty(FlatClientProperties.STYLE,
            "background:" + colorToHex(PRIMARY_COLOR) +
            ";foreground:white;arc:20;font:bold;focusWidth:0;insets 8 20 8 20");
        button.setPreferredSize(new Dimension(100, 35));
        button.addActionListener(e -> onDeleteSelected());
        return button;
    }

    private void buildUI(BlurChild blurPanel) {
        blurPanel.setLayout(new MigLayout("insets 30 30 30 30, fill", "[fill]", "[][grow][]"));

        JLabel titleLabel = new JLabel("Scheduled Appointments");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, TITLE_FONT_SIZE));
        titleLabel.setForeground(TEXT_COLOR);

        JScrollPane scrollPane = new JScrollPane(ta7dyd);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setViewportBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(deleteButton);

        blurPanel.add(titleLabel, "span, wrap");
        blurPanel.add(scrollPane, "grow, wrap");
        blurPanel.add(btnPanel, "align left");

        add(blurPanel, BorderLayout.CENTER);
    }

//    public void loadLabels(JPanel container) {
//        container.removeAll();
//        checkBoxes.clear();
//        ssid.clear();
//        String myname = Login.getuser();
//
//        String url = raven.main.Db.URL; 
//        String user = raven.main.Db.USER;                                                    
//        String pass = raven.main.Db.PASSWORD;                                           
//
//        String query = """
//            SELECT s.id AS scheduled_id, u.username, u.full_name, s.scheduled_time, sc.type
//            FROM scheduled_scans s
//            JOIN users u ON s.patient_id = u.id
//            JOIN scans sc ON s.scan_id = sc.id
//            WHERE u.username = ?
//            ORDER BY s.scheduled_time
//        """;
//
//        try (Connection conn = DriverManager.getConnection(url, user, pass);
//             PreparedStatement ps = conn.prepareStatement(query)) {
//
//            ps.setString(1, myname); 
//
//            try (ResultSet rs = ps.executeQuery()) {
//                SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//                SimpleDateFormat displayDateFormat = new SimpleDateFormat("EEEE, MMMM d, yyyy");
//                SimpleDateFormat displayTimeFormat = new SimpleDateFormat("h:mm a");
//
//                boolean found = false;
//                while (rs.next()) {
//                    found = true;
//                    int scheduledId = rs.getInt("scheduled_id");
//                    String username = rs.getString("username");
//                    String fullName = rs.getString("full_name");
//                    String rawDatetime = rs.getString("scheduled_time");
//                    String scanType = rs.getString("type");
//
//                    Date dateObj = dbDateFormat.parse(rawDatetime);
//                    String formattedDate = displayDateFormat.format(dateObj);
//                    String formattedTime = displayTimeFormat.format(dateObj);
//
//                    // Appointment card
//                    JPanel card = new JPanel();
//                    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
//                    card.setOpaque(false);
//                    card.setAlignmentX(Component.LEFT_ALIGNMENT);
//                    card.setBorder(BorderFactory.createCompoundBorder(
//                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
//                        BorderFactory.createEmptyBorder(10, 10, 15, 10)
//                    ));
//
//                    //halla2 lal check box
//                    JCheckBox cb = new JCheckBox(); //3mlt checkbox
//                    cb.setOpaque(false); //kramet l background
//                    cb.setAlignmentX(Component.LEFT_ALIGNMENT);//7atayta 3al left 
//                    cb.addItemListener(ev -> {
//                        if (ev.getStateChange() == ItemEvent.SELECTED) {
//                            for (JCheckBox other : checkBoxes) { //2eza lother check box ma besewo l cb 
//                                if (other != cb) other.setSelected(false);
//                            }
//                        }
//                    });
//                    checkBoxes.add(cb);
//                    ssid.add(scheduledId);
//
//                    // mna3mel tartyb w add lal tables 
//                    JLabel lblUsername = new JLabel("Username: " + username);
//                    lblUsername.setFont(lblUsername.getFont().deriveFont(Font.BOLD, 14f));
//                    JLabel lblFullName = new JLabel("Full Name: " + fullName);
//                    JLabel lblDate = new JLabel("Date: " + formattedDate);
//                    JLabel lblTime = new JLabel("Time: " + formattedTime);
//                    JLabel lblScanType = new JLabel("Scan Type: " + scanType);
//
//                    // Assemble: checkbox then fields
//                    JPanel topRow = new JPanel(new BorderLayout());
//                    topRow.setOpaque(false);
//                    topRow.add(cb, BorderLayout.WEST);
//                    JLabel header = new JLabel(""); // placeholder to keep alignment
//                    topRow.add(header, BorderLayout.CENTER);
//                    card.add(topRow);
//                    card.add(Box.createVerticalStrut(5));
//
//                    card.add(lblUsername);
//                    card.add(Box.createVerticalStrut(2));
//                    card.add(lblFullName);
//                    card.add(Box.createVerticalStrut(2));
//                    card.add(lblDate);
//                    card.add(Box.createVerticalStrut(2));
//                    card.add(lblTime);
//                    card.add(Box.createVerticalStrut(2));
//                    card.add(lblScanType);
//
//                    container.add(card);
//                    container.add(Box.createVerticalStrut(2)); //mase7a bayneton
//                }
//                
//                
//                
//                String username3 = Login.getuser();
//
//                if (!found) {
//                    JLabel none = new JLabel("No scheduled scans found for user:"+ username3);
//                    none.setForeground(Color.DARK_GRAY);
//                    none.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
//                    none.setAlignmentX(Component.LEFT_ALIGNMENT);
//                    container.add(none);
//                }
//
//                container.revalidate();
//                container.repaint();
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            JOptionPane.showMessageDialog(this,
//                "Failed to load scheduled scans: " + e.getMessage(),
//                "Error", JOptionPane.ERROR_MESSAGE);
//        }
//        
//        
//    }
    
    public void loadLabels(JPanel container) {
    container.removeAll();
    checkBoxes.clear();
    ssid.clear();
    String myname = Login.getuser();

    String url = raven.main.Db.URL; 
    String user = raven.main.Db.USER;
    String pass = raven.main.Db.PASSWORD;

    String query = """
    SELECT s.id AS scheduled_id, 
           u.username, 
           p.full_name, 
           s.scan_date, 
           s.scan_time, 
           sc.type
    FROM scheduled_scans s
    JOIN patients p ON s.patient_id = p.user_id
    JOIN users u ON p.user_id = u.id
    JOIN scans sc ON s.scan_id = sc.id
    WHERE u.username = ? AND s.is_active = TRUE
    ORDER BY s.scan_date, s.scan_time
""";// true =1 



    try (Connection conn = DriverManager.getConnection(url, user, pass);
         PreparedStatement ps = conn.prepareStatement(query)) {

        ps.setString(1, myname);
        
        

        try (ResultSet rs = ps.executeQuery()) {
            SimpleDateFormat displayDateFormat = new SimpleDateFormat("EEEE, MMMM d, yyyy");
            SimpleDateFormat displayTimeFormat = new SimpleDateFormat("h:mm a");

            boolean found = false;
            while (rs.next()) {
                found = true;
                int scheduledId = rs.getInt("scheduled_id");
                String username = rs.getString("username");
                String fullName = rs.getString("full_name");
                Date dateObj = rs.getDate("scan_date");
                Time timeObj = rs.getTime("scan_time");
                String scanType = rs.getString("type");

                String formattedDate = displayDateFormat.format(dateObj);
                String formattedTime = displayTimeFormat.format(timeObj);

                JPanel card = new JPanel();
                card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
                card.setOpaque(false);
                card.setAlignmentX(Component.LEFT_ALIGNMENT);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
                    BorderFactory.createEmptyBorder(10, 10, 15, 10)
                ));

                JCheckBox cb = new JCheckBox();
                cb.setOpaque(false);
                cb.setAlignmentX(Component.LEFT_ALIGNMENT);
                cb.addItemListener(ev -> {
                    if (ev.getStateChange() == ItemEvent.SELECTED) {
                        for (JCheckBox other : checkBoxes) {
                            if (other != cb) other.setSelected(false);
                        }
                    }
                });
                checkBoxes.add(cb);
                ssid.add(scheduledId);

                JLabel lblUsername = new JLabel("Username: " + username);
                lblUsername.setFont(lblUsername.getFont().deriveFont(Font.BOLD, 14f));
                JLabel lblFullName = new JLabel("Full Name: " + fullName);
                JLabel lblDate = new JLabel("Date: " + formattedDate);
                JLabel lblTime = new JLabel("Time: " + formattedTime);
                JLabel lblScanType = new JLabel("Scan Type: " + scanType);

                JPanel topRow = new JPanel(new BorderLayout());
                topRow.setOpaque(false);
                topRow.add(cb, BorderLayout.WEST);
                topRow.add(new JLabel(""), BorderLayout.CENTER);
                card.add(topRow);
                card.add(Box.createVerticalStrut(5));

                card.add(lblUsername);
                card.add(Box.createVerticalStrut(2));
                card.add(lblFullName);
                card.add(Box.createVerticalStrut(2));
                card.add(lblDate);
                card.add(Box.createVerticalStrut(2));
                card.add(lblTime);
                card.add(Box.createVerticalStrut(2));
                card.add(lblScanType);

                container.add(card);
                container.add(Box.createVerticalStrut(2));
            }

            if (!found) {
                JLabel none = new JLabel("No scheduled scans found for user: " + myname);
                none.setForeground(Color.DARK_GRAY);
                none.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
                none.setAlignmentX(Component.LEFT_ALIGNMENT);
                container.add(none);
            }

            container.revalidate();
            container.repaint();
        }

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this,
            "Failed to load scheduled scans: " + e.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
    }
}


    private void onDeleteSelected() {
    int selectedIndex = -1;
    for (int i = 0; i < checkBoxes.size(); i++) {
        if (checkBoxes.get(i).isSelected()) {
            selectedIndex = i;
            break;
        }
    }
    if (selectedIndex == -1) {
        JOptionPane.showMessageDialog(this, "Please select one appointment to delete.", "No selection", JOptionPane.WARNING_MESSAGE);
        return;
    }

    int scheduledId = ssid.get(selectedIndex);
    String url = raven.main.Db.URL; 
    String user = raven.main.Db.USER;                                                   
    String pass = raven.main.Db.PASSWORD;                                          

    // Soft delete: mark is_active = FALSE instead of physical delete
    String updateSql = "UPDATE scheduled_scans SET is_active = FALSE WHERE id = ?";

    int confirm = JOptionPane.showConfirmDialog(this,
        "Are you sure you want to delete the selected appointment?",
        "Confirm delete", JOptionPane.YES_NO_OPTION);
    if (confirm != JOptionPane.YES_OPTION) return;

    try (Connection conn = DriverManager.getConnection(url, user, pass);
         PreparedStatement ps = conn.prepareStatement(updateSql)) {

        ps.setInt(1, scheduledId);
        int affected = ps.executeUpdate();
        if (affected > 0) {
            JOptionPane.showMessageDialog(this, "Deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadLabels(ta7dyd);
        } else {
            JOptionPane.showMessageDialog(this, "Nothing deleted; it may have been removed already.", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Failed to delete: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}


    private String colorToHex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }
}
