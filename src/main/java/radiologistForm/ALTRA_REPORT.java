package radiologistForm;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;
import raven.swing.blur.BlurChild;
import raven.swing.blur.style.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import raven.forms.T_D_login;

public class ALTRA_REPORT extends JPanel {

    private JPanel contente;
    private final List<Integer> ssid = new ArrayList<>();
    private swing.TextField search;

    public ALTRA_REPORT() {
        setOpaque(false);
        setLayout(new BorderLayout());

        BlurChild blure = makeBlurPanel();

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JLabel title = new JLabel("Scheduled Scans with Medical Images");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(new Color(50, 50, 50));
        title.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        topPanel.add(title, BorderLayout.WEST);

        JPanel searches = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        searches.setOpaque(false);
        search = Search("Name yy-mm-dd hh:mm");
        search.setPreferredSize(new Dimension(180, 30));
        searches.add(search);
        topPanel.add(searches, BorderLayout.EAST);

        contente = new JPanel();
        contente.setOpaque(false);
        contente.setLayout(new BoxLayout(contente, BoxLayout.Y_AXIS));

        JScrollPane scroller = new JScrollPane(contente);
        scroller.setOpaque(false);
        scroller.getViewport().setOpaque(false);
        scroller.setBorder(null);
        scroller.setViewportBorder(null);
        scroller.getVerticalScrollBar().setUnitIncrement(16);

        blure.setLayout(new MigLayout("insets 15 15 15 15, fill", "[grow]", "[][grow]"));

        blure.add(topPanel, "growx,wrap");
        blure.add(scroller, "grow");

        add(blure, BorderLayout.CENTER);

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { refreshList(); }
            public void removeUpdate(DocumentEvent e) { refreshList(); }
            public void insertUpdate(DocumentEvent e) { refreshList(); }
            private void refreshList() {
                load(search.getText().trim());
            }
        });

        load("");
    }

    private BlurChild makeBlurPanel() {
        return new BlurChild(new Style()
                .setBlur(15)
                .setBorder(new StyleBorder(20).setBorderWidth(0f).setOpacity(0f))
                .setOverlay(new StyleOverlay(new Color(255, 255, 255), 0.1f)));
    }

    private void load(String filter) {
        contente.removeAll();
        ssid.clear();

        String dburl = raven.main.Db.URL;
        String dbuser = raven.main.Db.USER;
        String dbpass = raven.main.Db.PASSWORD;
        String nothmn = T_D_login.getuser();
        

        try (Connection conn = DriverManager.getConnection(dburl, dbuser, dbpass)) {
            
            
//la na3mella split bel search la 2e2dar 7ot 2aktar men part ma3 ba3d
            String[] terms = filter.split("\\s+");
            
            
            StringBuilder filterterm = new StringBuilder();
for (int i = 0; i < terms.length; i++) {
    if (i > 0) filterterm.append(" AND ");
    filterterm.append("(" +
            
            "p.full_name LIKE ? OR " +
            "s.scan_date LIKE ? OR " +
            "s.scan_time LIKE ?" +
            ")");
}
            String query = """
                SELECT s.id AS scheduled_id, 
                       p.full_name AS patient_name, 
                       t.full_name AS tech_name,
                       s.scan_date, s.scan_time, sc.type,
                       mi.image_url
                FROM scheduled_scans s
                JOIN patients p ON s.patient_id = p.user_id
                JOIN medical_images mi ON s.id = mi.scheduled_scan_id
                JOIN technicians t ON mi.technician_id = t.user_id
                JOIN scans sc ON s.scan_id = sc.id
                WHERE s.is_active = 1 AND s.scan_id = 4
            """ + (filter.isEmpty()?"":"AND"+filterterm) +
            " ORDER BY s.scan_date, s.scan_time";

            SimpleDateFormat datet = new SimpleDateFormat("yyyy-MM-dd");
            SimpleDateFormat timet = new SimpleDateFormat("HH:mm:ss");
            SimpleDateFormat datey = new SimpleDateFormat("EEEE, MMMM d, yyyy");
            SimpleDateFormat timey = new SimpleDateFormat("h:mm a");

            try (PreparedStatement ps = conn.prepareStatement(query)) {
               if (!filter.isEmpty()) {
    int idx = 1;
    for (String term : terms) {
        String like = "%" + term + "%";
        ps.setString(idx++, like); 
        ps.setString(idx++, like); 
        ps.setString(idx++, like); 
    }
}

                try (ResultSet rs = ps.executeQuery()) {
                    boolean hasResults = false;

                    while (rs.next()) {
                        hasResults = true;

                        int schedid = rs.getInt("scheduled_id");
                        String patientname = rs.getString("patient_name");
                        String techname = rs.getString("tech_name");

                        Date scandate = datet.parse(rs.getString("scan_date"));
                        Date scantime = timet.parse(rs.getString("scan_time"));

                        String nicedate = datey.format(scandate);
                        String nicetime = timey.format(scantime);

                        String imgUrl = rs.getString("image_url");

                        String report = null;
                        try (PreparedStatement psReport = conn.prepareStatement(
                                "SELECT report_text FROM reports WHERE scheduled_scan_id = ? AND is_active = 1 LIMIT 1")) {
                            psReport.setInt(1, schedid);
                            try (ResultSet rsReport = psReport.executeQuery()) {
                                if (rsReport.next()) {
                                    report = rsReport.getString("report_text");
                                }
                            }
                        }

                        JPanel card = new JPanel(new BorderLayout());
                        card.setOpaque(false);
                        card.setAlignmentX(Component.LEFT_ALIGNMENT);
                        card.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
                                BorderFactory.createEmptyBorder(5, 5, 5, 5)
                        ));

                        JPanel textBox = new JPanel();
                        textBox.setLayout(new BoxLayout(textBox, BoxLayout.Y_AXIS));
                        textBox.setOpaque(false);

                        JLabel lblName = new JLabel("Patient: " + patientname);
                        JLabel lblTech = new JLabel("Technician: " + techname);
                        JLabel lblDate = new JLabel("Date: " + nicedate);
                        JLabel lblTime = new JLabel("Time: " + nicetime);

                        textBox.add(lblName);
                        textBox.add(lblTech);
                        textBox.add(lblDate);
                        textBox.add(lblTime);

                        JTextArea reportDisplay = new JTextArea(
                                report != null ? report : "No report yet"
                        );
                        reportDisplay.setLineWrap(true);
                        reportDisplay.setWrapStyleWord(true);
                        reportDisplay.setEditable(false);
                        reportDisplay.setOpaque(false);
                        reportDisplay.setFont(reportDisplay.getFont().deriveFont(Font.PLAIN, 14f));

                        JPanel ta7t = new JPanel(new BorderLayout());
                        ta7t.setOpaque(false);
                        ta7t.add(new JLabel("Report:"), BorderLayout.NORTH);
                        ta7t.add(reportDisplay, BorderLayout.CENTER);

                        
                        swing.TextField reportfieled = createTextField("Update your report.......");
                        JButton insertBtn = new JButton("Update");
                        insertBtn.addActionListener(ev -> {
                            String reportText = reportfieled.getText().trim();
                            if (reportText.isEmpty()) {
                                JOptionPane.showMessageDialog(this, "Report cannot be empty!", "Warning", JOptionPane.WARNING_MESSAGE);
                                return;
                            }
                            insertR(schedid, reportText, nothmn);
                            load(search.getText().trim()); // hed ktyyyyyyr mham halakne la l2ayto
                        });

                        JPanel insertPanel = new JPanel(new BorderLayout());
                        insertPanel.setOpaque(false);
                        insertPanel.add(reportfieled, BorderLayout.CENTER);
                        insertPanel.add(insertBtn, BorderLayout.EAST);

                        JPanel left = new JPanel(new BorderLayout());
                        left.setOpaque(false);
                        left.add(textBox, BorderLayout.NORTH);
                        left.add(ta7t, BorderLayout.CENTER);
                        left.add(insertPanel, BorderLayout.SOUTH);

                       
                        JPanel imgPanel = new JPanel(new BorderLayout());
                        imgPanel.setOpaque(false);
                        imgPanel.setPreferredSize(new Dimension(400, 400));

                        if (imgUrl != null && !imgUrl.isEmpty()) {
                            try {
                                BufferedImage originalImage = ImageIO.read(new File(imgUrl));
                                ImageIcon icon = new ImageIcon(originalImage);
                                JLabel imgLabel = new JLabel();
                                imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
                                imgLabel.setIcon(resizeimage(icon, 200, 200));

                                imgLabel.addMouseListener(new MouseAdapter() {
                                    boolean expanded = false;
                                    @Override
                                    public void mouseClicked(MouseEvent e) {
                                        imgLabel.setIcon(resizeimage(icon, expanded ? 200 : 400, expanded ? 200 : 400));
                                        expanded = !expanded;
                                        revalidate();
                                        repaint();
                                    }
                                });

                                imgPanel.add(imgLabel, BorderLayout.CENTER);
                            } catch (Exception ex) {
                                imgPanel.add(new JLabel("Image load failed"), BorderLayout.CENTER);
                            }
                        } else {
                            JLabel noimage = new JLabel("No Image");
                            noimage.setForeground(Color.GRAY);
                            noimage.setHorizontalAlignment(SwingConstants.CENTER);
                            imgPanel.add(noimage, BorderLayout.CENTER);
                        }

                        card.add(left, BorderLayout.CENTER);
                        card.add(imgPanel, BorderLayout.EAST);

                        contente.add(card);
                        contente.add(Box.createVerticalStrut(4));
                    }

                    if (!hasResults) {
                        JLabel none = new JLabel("No scheduled scans found.");
                        none.setForeground(Color.DARK_GRAY);
                        none.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
                        none.setAlignmentX(Component.LEFT_ALIGNMENT);
                        contente.add(none);
                    }
                }

                contente.revalidate();
                contente.repaint();
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Failed to load scheduled scans with images: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void insertR(int scheduledId, String reportText, String loggedRad) {
    String dbUrl = raven.main.Db.URL;
    String dbUser = raven.main.Db.USER;
    String dbPass = raven.main.Db.PASSWORD;

    try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass)) {
        int radId = -1;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT r.user_id FROM radiologists r JOIN users u ON r.user_id = u.id WHERE u.username = ?")) {
            ps.setString(1, loggedRad);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    radId = rs.getInt("user_id");
                }
            }
        }
        if (radId == -1) {
            JOptionPane.showMessageDialog(this, "Radiologist not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int patientId = -1;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT patient_id FROM scheduled_scans WHERE id = ?")) {
            ps.setInt(1, scheduledId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    patientId = rs.getInt("patient_id");
                }
            }
        }
        if (patientId == -1) {
            JOptionPane.showMessageDialog(this, "Patient not found for scheduled scan!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE reports SET report_text = ?, updated_at = NOW() " +
                "WHERE patient_id = ? AND radiologist_id = ? AND scheduled_scan_id = ?")) {
            ps.setString(1, reportText);
            ps.setInt(2, patientId);
            ps.setInt(3, radId);
            ps.setInt(4, scheduledId);
            int rowsUpdated = ps.executeUpdate();

            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this, "Report updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "No existing report found to update!", "Info", JOptionPane.WARNING_MESSAGE);
            }
        }

    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Failed to update report: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}


    private swing.TextField Search(String placeholder) {
        swing.TextField txt = new swing.TextField();
        txt.setHint(placeholder);
        txt.putClientProperty(FlatClientProperties.STYLE, "focusWidth:1;innerFocusWidth:0;margin:5");
        return txt;
    }

    private swing.TextField createTextField(String placeholder) {
        swing.TextField txt = new swing.TextField();
        txt.setHint(placeholder);
        txt.putClientProperty(FlatClientProperties.STYLE, "focusWidth:1;innerFocusWidth:0;margin:5");
        return txt;
    }

    private ImageIcon resizeimage(ImageIcon icon, int width, int height) {
        Image img = icon.getImage();
        Image scaled = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
}
