package tecnition_form;

import pationt_forms.*;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;
import raven.swing.blur.BlurChild;
import raven.swing.blur.style.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.io.File;
import java.nio.file.Files;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import raven.forms.T_D_login;

public class XRAY_view extends JPanel {

    private final Color PRIMARY_COLOR = new Color(59, 130, 246);
    private final Color TEXT_COLOR = new Color(50, 50, 50);
    private final float TFONTS = 22f;

    private  JButton deleteB;
    private final JPanel ta7dyd;
    private swing.TextField search;

    private final List<JCheckBox> checkBoxes = new ArrayList<>();
    private final List<Integer> ssid = new ArrayList<>();

    public XRAY_view() {
        setOpaque(false);
        setLayout(new BorderLayout());

        BlurChild blurPanel = createBlurPanel();

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        
        JLabel titleLabel = new JLabel("Scheduled Appointments");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, TFONTS));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        topPanel.add(titleLabel, BorderLayout.WEST);

        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        searchPanel.setOpaque(false);
        search = search("Search by username...");
        search.setPreferredSize(new Dimension(180, 30));
        searchPanel.add(search);
        topPanel.add(searchPanel, BorderLayout.EAST);

        deleteB = Delete();

        ta7dyd = new JPanel();
        ta7dyd.setOpaque(false);
        ta7dyd.setLayout(new BoxLayout(ta7dyd, BoxLayout.Y_AXIS));

        JScrollPane scrollPane = new JScrollPane(ta7dyd);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(deleteB);

        
        blurPanel.setLayout(new MigLayout("insets 15 15 15 15, fill", "[grow]", "[][grow][]"));

        blurPanel.add(topPanel, "grow, wrap");
        blurPanel.add(scrollPane, "grow, wrap");
        blurPanel.add(btnPanel, "align left");

        add(blurPanel, BorderLayout.CENTER);

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { reloadWithFilter(); }
            public void removeUpdate(DocumentEvent e) { reloadWithFilter(); }
            public void insertUpdate(DocumentEvent e) { reloadWithFilter(); }

            private void reloadWithFilter() {
                list(ta7dyd, search.getText().trim());
            }
        });

        list(ta7dyd, "");
    }

    private BlurChild createBlurPanel() {
        return new BlurChild(new Style()
                .setBlur(10)
                .setBorder(new StyleBorder(10).setBorderWidth(0f).setOpacity(0f))
                .setOverlay(new StyleOverlay(new Color(255, 255, 255), 0.08f)));
    }

    private JButton Delete() {
        JButton button = new JButton("Delete");
        button.putClientProperty(FlatClientProperties.STYLE,
                "background:" + colorToHex(PRIMARY_COLOR) +
                        ";foreground:white;arc:20;font:bold;focusWidth:0;insets 8 20 8 20");
        button.setPreferredSize(new Dimension(100, 35));
        button.addActionListener(e -> Dlete());
        return button;
    }

    private swing.TextField search(String placeholder) {
        swing.TextField txt = new swing.TextField();
        txt.setHint(placeholder);
        txt.putClientProperty(FlatClientProperties.STYLE, "focusWidth:1;innerFocusWidth:0;margin:0");
        return txt;
    }

    public void list(JPanel container, String filter) {
        container.removeAll();
        checkBoxes.clear();
        ssid.clear();

        String url = raven.main.Db.URL;
        String user = raven.main.Db.USER;
        String pass = raven.main.Db.PASSWORD;

        String nothmn = T_D_login.getuser();

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {

            String shift = null;
            String shiftSql = "SELECT t.shift FROM technicians t JOIN users u ON t.user_id = u.id WHERE u.username = ?";
            try (PreparedStatement psShift = conn.prepareStatement(shiftSql)) {
                psShift.setString(1, nothmn);
                try (ResultSet rsShift = psShift.executeQuery()) {
                    if (rsShift.next()) {
                        shift = rsShift.getString("shift");
                    }
                }
            }

            String timeshift = "";
            if ("AM".equalsIgnoreCase(shift)) {
                timeshift = " AND s.scan_time BETWEEN '08:00:00' AND '12:00:00' ";
            } else if ("PM".equalsIgnoreCase(shift)) {
                timeshift = " AND s.scan_time BETWEEN '13:00:00' AND '17:00:00' ";
            }
            
            //la na3mella split bel search la 2e2dar 7ot 2aktar men part ma3 ba3d
            String[] terms = filter.split("\\s+");
            
            
            StringBuilder filterterm = new StringBuilder();
for (int i = 0; i < terms.length; i++) {
    if (i > 0) filterterm.append(" AND ");
    filterterm.append("(" +
            "u.username LIKE ? OR " +
            "p.full_name LIKE ? OR " +
            "s.scan_date LIKE ? OR " +
            "s.scan_time LIKE ?" +
            ")");
}
//nafs lshy bas lshakl 8ayr be2dar 7oton string quary w 7ototn bel sa
            StringBuilder sb = new StringBuilder();
            sb.append("SELECT s.id AS scheduled_id, u.username, p.full_name, s.scan_date, s.scan_time, sc.type, s.patient_note ");
            sb.append("FROM scheduled_scans s ");
            sb.append("JOIN patients p ON s.patient_id = p.user_id ");
            sb.append("JOIN users u ON p.user_id = u.id ");
            sb.append("JOIN scans sc ON s.scan_id = sc.id ");
            sb.append("WHERE s.is_active = 1 "); 
            sb.append("AND s.scan_id = 2 ");
            sb.append(timeshift);

            if (!filter.isEmpty()) {
    sb.append(" AND ");
    for (int i = 0; i < terms.length; i++) {
        if (i > 0) sb.append(" AND "); 
        sb.append("(" +
                "u.username LIKE ? OR " +
                "p.full_name LIKE ? OR " +
                "s.scan_date LIKE ? OR " +
                "s.scan_time LIKE ?" +
                ")");
    }
}


            sb.append("ORDER BY sc.type, s.scan_date, s.scan_time");

            String query = sb.toString();

            try (PreparedStatement ps = conn.prepareStatement(query)) {

                if (!filter.isEmpty()) {
    int idx = 1;
    for (String term : terms) {
        String like = "%" + term + "%";
        ps.setString(idx++, like); 
        ps.setString(idx++, like); 
        ps.setString(idx++, like); 
        ps.setString(idx++, like); 
    }
}


                try (ResultSet rs = ps.executeQuery()) {
                    SimpleDateFormat displayDateFormat = new SimpleDateFormat("EEEE, MMMM d, yyyy");
                    SimpleDateFormat displayTimeFormat = new SimpleDateFormat("h:mm a");

                    String scantypenow = "";
                    boolean found = false;

                    while (rs.next()) {
                        found = true;
                        int sid = rs.getInt("scheduled_id");
                        String username = rs.getString("username");
                        String fullname = rs.getString("full_name");
                        java.sql.Date scandate = rs.getDate("scan_date");
                        java.sql.Time scantime = rs.getTime("scan_time");
                        String scantype = rs.getString("type");
                        String pnote = rs.getString("patient_note");

                        if (!scantype.equals(scantypenow)) {
                            scantypenow = scantype;
                            JLabel scan = new JLabel(scantype.toUpperCase());
                            scan.setFont(scan.getFont().deriveFont(Font.BOLD, 16f));
                            scan.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 5));
                            container.add(scan);
                        }

                        String date = displayDateFormat.format(scandate);
                        String time = displayTimeFormat.format(scantime);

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
                        ssid.add(sid);

                        JPanel topRow = new JPanel();
                        topRow.setLayout(new BoxLayout(topRow, BoxLayout.X_AXIS));
                        topRow.setOpaque(false);

                        topRow.add(cb);
                        topRow.add(Box.createHorizontalStrut(10));

                        JButton insertButton = new JButton("Insert");
                        insertButton.putClientProperty(FlatClientProperties.STYLE,
                                "background:" + colorToHex(PRIMARY_COLOR) +
                                        ";foreground:white;arc:20;font:bold;focusWidth:0;insets 8 20 8 20");
                        insertButton.setPreferredSize(new Dimension(100, 35));
                        insertButton.setMaximumSize(new Dimension(100, 35));

                        insertButton.addActionListener(e -> {
                            try {
                                JFileChooser picture = new JFileChooser();
                                int result = picture.showOpenDialog(this);
                                if (result == JFileChooser.APPROVE_OPTION) {
                                    File selectedFile = picture.getSelectedFile();
                                    File uploadsFolder = new File("uploads/");
                                    if (!uploadsFolder.exists()) uploadsFolder.mkdirs();

                                    String newFileName = System.currentTimeMillis() + "_" + selectedFile.getName();
                                    File destFile = new File(uploadsFolder, newFileName);

                                    Files.copy(selectedFile.toPath(), destFile.toPath());

                                    medicalimag(sid, nothmn, destFile.getPath());

                                    JOptionPane.showMessageDialog(this, "Image uploaded successfully.");
                                }
                            } catch (Exception ex) {
                                ex.printStackTrace();
                                JOptionPane.showMessageDialog(this, "Failed to upload image: " + ex.getMessage());
                            }
                        });

                        topRow.add(insertButton);
                        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

                        card.add(topRow);
                        card.add(Box.createVerticalStrut(5));

                        card.add(new JLabel("Username: " + username));
                        card.add(Box.createVerticalStrut(2));
                        card.add(new JLabel("Full Name: " + fullname));
                        card.add(Box.createVerticalStrut(2));
                        card.add(new JLabel("Date: " + date));
                        card.add(Box.createVerticalStrut(2));
                        card.add(new JLabel("Time: " + time));
                        card.add(Box.createVerticalStrut(5));

                        JLabel noteLabel = new JLabel("Patient Note: " + (pnote != null ? pnote : ""));
                        noteLabel.setFont(noteLabel.getFont().deriveFont(Font.ITALIC, 12f));
                        noteLabel.setForeground(Color.RED);
                        card.add(noteLabel);

                        container.add(card);
                        container.add(Box.createVerticalStrut(5));
                    }

                    if (!found) {
                        JLabel mafyscaaaaaaan = new JLabel("No scheduled scans found.");
                        mafyscaaaaaaan.setForeground(Color.DARK_GRAY);
                        mafyscaaaaaaan.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
                        mafyscaaaaaaan.setAlignmentX(Component.LEFT_ALIGNMENT);
                        container.add(mafyscaaaaaaan);
                    }

                    container.revalidate();
                    container.repaint();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Failed to load scheduled scans: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void medicalimag(int scheduledScanId, String technicianUsername, String imagePath) throws SQLException {
        String url = raven.main.Db.URL;
        String user = raven.main.Db.USER;
        String pass = raven.main.Db.PASSWORD;

        int technicianId = -1;
        int patientId = -1;

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {

            String techQuery = "SELECT t.user_id FROM technicians t JOIN users u ON t.user_id = u.id WHERE u.username = ?";
            try (PreparedStatement psTech = conn.prepareStatement(techQuery)) {
                psTech.setString(1, technicianUsername);
                try (ResultSet rsTech = psTech.executeQuery()) {
                    if (rsTech.next()) {
                        technicianId = rsTech.getInt("user_id");
                    } else {
                        throw new SQLException("Technician not found for username: " + technicianUsername);
                    }
                }
            }

            String patientQuery = "SELECT patient_id FROM scheduled_scans WHERE id = ?";
            try (PreparedStatement psPat = conn.prepareStatement(patientQuery)) {
                psPat.setInt(1, scheduledScanId);
                try (ResultSet rsPat = psPat.executeQuery()) {
                    if (rsPat.next()) {
                        patientId = rsPat.getInt("patient_id");
                    } else {
                        throw new SQLException("Scheduled scan not found: " + scheduledScanId);
                    }
                }
            }

            String insertSql = "INSERT INTO medical_images (patient_id, technician_id, scheduled_scan_id, image_url) VALUES (?, ?, ?, ?)";
            try (PreparedStatement psInsert = conn.prepareStatement(insertSql)) {
                psInsert.setInt(1, patientId);
                psInsert.setInt(2, technicianId);
                psInsert.setInt(3, scheduledScanId);
                psInsert.setString(4, imagePath);
                psInsert.executeUpdate();
            }
        }
    }

    private void Dlete() {
        int select = -1;
        for (int i = 0; i < checkBoxes.size(); i++) {
            if (checkBoxes.get(i).isSelected()) {
                select = i;
                break;
            }
        }
        if (select == -1) {
            JOptionPane.showMessageDialog(this, "Please select one appointment to delete.", "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int scheduledId = ssid.get(select);
        String url = raven.main.Db.URL;
        String user = raven.main.Db.USER;
        String pass = raven.main.Db.PASSWORD;

        String deleteSql = "UPDATE scheduled_scans SET is_active = 0 WHERE id = ?";

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete the selected appointment?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = conn.prepareStatement(deleteSql)) {

            ps.setInt(1, scheduledId);
            int affected = ps.executeUpdate();
            if (affected > 0) {
                JOptionPane.showMessageDialog(this, "Deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                list(ta7dyd, search.getText().trim());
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
