package pationt_forms;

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
import raven.forms.Login;

public class Pimage extends JPanel {

    private JPanel contente;
    private final List<Integer> ssid = new ArrayList<>();
    private swing.TextField search;

    public Pimage() {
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
        search = Search("Search by Name or Patient ID");
        search.setPreferredSize(new Dimension(220, 30));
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

        try (Connection conn = DriverManager.getConnection(dburl, dbuser, dbpass)) {
            
            
            
            
            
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
            
            

            

            StringBuilder query = new StringBuilder("""
                SELECT s.id AS scheduled_id, 
                       p.full_name AS patient_name, 
                       t.full_name AS tech_name,
                       s.scan_date, s.scan_time, sc.type,
                       mi.image_url
                FROM scheduled_scans s
                JOIN patients p ON s.patient_id = p.user_id
                JOIN users u ON p.user_id = u.id
                JOIN medical_images mi ON s.id = mi.scheduled_scan_id
                JOIN technicians t ON mi.technician_id = t.user_id
                JOIN scans sc ON s.scan_id = sc.id
                WHERE s.is_active = 1 AND s.scan_id = 2
            """+
            (filter.isEmpty()?"":"AND"+filterterm));
         
            query.append(" ORDER BY s.scan_date, s.scan_time");
            
            
            
            
            
            
            
            

            SimpleDateFormat datet = new SimpleDateFormat("yyyy-MM-dd");
            SimpleDateFormat timet = new SimpleDateFormat("HH:mm:ss");
            SimpleDateFormat datey = new SimpleDateFormat("EEEE, MMMM d, yyyy");
            SimpleDateFormat timey = new SimpleDateFormat("h:mm a");

            try (PreparedStatement ps = conn.prepareStatement(query.toString())) {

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
                        String radioname = null;
                        try (PreparedStatement psReport = conn.prepareStatement(
                                "SELECT report_text, radiologist_id FROM reports WHERE scheduled_scan_id = ? AND is_active = 1 LIMIT 1"
                        )) {
                            psReport.setInt(1, schedid);
                            try (ResultSet rsrReport = psReport.executeQuery()) {
                                if (rsrReport.next()) {
                                    report = rsrReport.getString("report_text");
                                    int radid = rsrReport.getInt("radiologist_id");

                                    
                                    try (PreparedStatement psRad = conn.prepareStatement(
                                            "SELECT full_name FROM radiologists WHERE user_id = ? LIMIT 1"
                                    )) {
                                        psRad.setInt(1, radid);
                                        try (ResultSet rsrad = psRad.executeQuery()) {
                                            if (rsrad.next()) {
                                                radioname = rsrad.getString("full_name");
                                            }
                                        }
                                    }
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

                        JLabel name = new JLabel("Patient: " + patientname);
                        JLabel tech = new JLabel("Technician: " + techname);
                        JLabel radio = new JLabel("Radiologist: " + radioname);
                        JLabel date = new JLabel("Date: " + nicedate);
                        //JLabel time = new JLabel("Time: " + nicetime);

                        textBox.add(name);
                        textBox.add(tech);
                        textBox.add(radio);
                        textBox.add(date);
                        //textBox.add(time);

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

                        

                        JPanel left = new JPanel(new BorderLayout());
                        left.setOpaque(false);
                        left.add(textBox, BorderLayout.NORTH);
                        left.add(ta7t, BorderLayout.CENTER);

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

    private swing.TextField Search(String placeholder) {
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

//import radiologistForm.*;
//import net.miginfocom.swing.MigLayout;
//import raven.swing.blur.BlurChild;
//import raven.swing.blur.style.*;
//
//import javax.imageio.ImageIO;
//import javax.swing.*;
//import java.awt.*;
//import java.awt.event.MouseAdapter;
//import java.awt.event.MouseEvent;
//import java.awt.image.BufferedImage;
//import java.io.File;
//import java.sql.*;
//import java.text.SimpleDateFormat;
//import java.util.Date;
//import raven.forms.Login;
//
//public class PREPORT_WITH_IMAGE extends JPanel {
//
//    private static final Color PRIMARY_COLOR = new Color(59, 130, 246);
//    private static final Color TEXT_COLOR = new Color(50, 50, 50);
//    private static final float TITLE_FONT_SIZE = 22f;
//
//    private final JPanel contentPanel;
//
//    public PREPORT_WITH_IMAGE() {
//        setOpaque(false);
//        setLayout(new BorderLayout());
//
//        BlurChild blurPanel = createBlurPanel();
//
//        contentPanel = new JPanel();
//        contentPanel.setOpaque(false);
//        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
//
//        JScrollPane scrollPane = new JScrollPane(contentPanel);
//        scrollPane.setOpaque(false);
//        scrollPane.getViewport().setOpaque(false);
//        scrollPane.setBorder(null);
//        scrollPane.setViewportBorder(null);
//        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
//
//        JLabel titleLabel = new JLabel("Scheduled Scans with Medical Images and Reports");
//        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, TITLE_FONT_SIZE));
//        titleLabel.setForeground(TEXT_COLOR);
//
//        blurPanel.setLayout(new MigLayout("insets 30 30 30 30, fill", "[fill]", "[][grow]"));
//        blurPanel.add(titleLabel, "wrap");
//        blurPanel.add(scrollPane, "grow");
//
//        add(blurPanel, BorderLayout.CENTER);
//        loadData();
//    }
//
//    private BlurChild createBlurPanel() {
//        return new BlurChild(new Style()
//                .setBlur(15)
//                .setBorder(new StyleBorder(20).setBorderWidth(0f).setOpacity(0f))
//                .setOverlay(new StyleOverlay(new Color(255, 255, 255), 0.1f)));
//    }
//
//    private void loadData() {
//        contentPanel.removeAll();
//
//        String url = raven.main.Db.URL;
//        String user = raven.main.Db.USER;
//        String pass = raven.main.Db.PASSWORD;
//
//        String scanQuery = """
//            SELECT s.id AS scheduled_id, u.username, u.full_name, s.scheduled_time, sc.type, u.id as patient_id
//            FROM scheduled_scans s
//            JOIN users u ON s.patient_id = u.id
//            JOIN scans sc ON s.scan_id = sc.id
//            WHERE u.username = ?
//            ORDER BY s.scheduled_time
//        """;
//
//        String imageQuery = """
//            SELECT image_url FROM medical_images
//            WHERE patient_id = ? AND scheduled_scan_id = ?
//            ORDER BY uploaded_at DESC LIMIT 1
//        """;
//
//        String reportQuery = """
//            SELECT report_text FROM reports
//            WHERE patient_id = ? AND scheduled_scan_id = ?
//            ORDER BY created_at DESC LIMIT 1
//        """;
//
//        try (Connection conn = DriverManager.getConnection(url, user, pass);
//             PreparedStatement scanStmt = conn.prepareStatement(scanQuery);
//             PreparedStatement imageStmt = conn.prepareStatement(imageQuery);
//             PreparedStatement reportStmt = conn.prepareStatement(reportQuery)) {
//String itsme = Login.getuser();
//            scanStmt.setString(1, itsme);  
//            ResultSet rs = scanStmt.executeQuery();
//
//            boolean hasResults = false;
//
//            while (rs.next()) {
//                hasResults = true;
//
//                int scheduledId = rs.getInt("scheduled_id");
//                int patientId = rs.getInt("patient_id");
//                String username = rs.getString("username");
//                String fullName = rs.getString("full_name");
//                String rawDatetime = rs.getString("scheduled_time");
//                String scanType = rs.getString("type");
//
//                Date dateObj = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(rawDatetime);
//                String formattedDate = new SimpleDateFormat("EEEE, MMMM d, yyyy").format(dateObj);
//                String formattedTime = new SimpleDateFormat("h:mm a").format(dateObj);
//
//                String imageUrl = null;
//                imageStmt.setInt(1, patientId);
//                imageStmt.setInt(2, scheduledId);
//                ResultSet imageRs = imageStmt.executeQuery();
//                if (imageRs.next()) {
//                    imageUrl = imageRs.getString("image_url");
//                }
//                imageRs.close();
//
//                String reportText = null;
//                reportStmt.setInt(1, patientId);
//                reportStmt.setInt(2, scheduledId);
//                ResultSet reportRs = reportStmt.executeQuery();
//                if (reportRs.next()) {
//                    reportText = reportRs.getString("report_text");
//                }
//                reportRs.close();
//
//                JPanel card = new JPanel(new BorderLayout());
//                card.setOpaque(false);
//                card.setAlignmentX(Component.LEFT_ALIGNMENT);
//                card.setBorder(BorderFactory.createCompoundBorder(
//                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
//                        BorderFactory.createEmptyBorder(10, 10, 15, 10)
//                ));
//
//                JPanel textPanel = new JPanel();
//                textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
//                textPanel.setOpaque(false);
//
//                textPanel.add(label("Username: " + username));
//                textPanel.add(label("Full Name: " + fullName));
//                textPanel.add(label("Date: " + formattedDate));
//                textPanel.add(label("Time: " + formattedTime));
//                textPanel.add(Box.createVerticalStrut(5));
//
//                if (reportText != null) {
//                    JLabel reportLabel = new JLabel("<html><b>Report:</b> " + reportText + "</html>");
//                    reportLabel.setForeground(new Color(20, 20, 20));
//                    textPanel.add(reportLabel);
//                } else {
//                    JLabel noReportLabel = new JLabel("No Report Available");
//                    noReportLabel.setForeground(Color.GRAY);
//                    textPanel.add(noReportLabel);
//                }
//
//                JPanel imagePanel = new JPanel(new BorderLayout());
//                imagePanel.setOpaque(false);
//                imagePanel.setPreferredSize(new Dimension(150, 150));
//
//                if (imageUrl != null && !imageUrl.isEmpty()) {
//                    try {
//                        BufferedImage originalImage = ImageIO.read(new File(imageUrl));
//                        ImageIcon icon = new ImageIcon(originalImage);
//                        JLabel imageLabel = new JLabel();
//                        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
//                        imageLabel.setIcon(resizeImage(icon, 140, 140));
//                        imageLabel.addMouseListener(new MouseAdapter() {
//                            boolean expanded = false;
//
//                            @Override
//                            public void mouseClicked(MouseEvent e) {
//                                if (expanded) {
//                                    imageLabel.setIcon(resizeImage(icon, 140, 140));
//                                } else {
//                                    imageLabel.setIcon(resizeImage(icon, 300, 300));
//                                }
//                                expanded = !expanded;
//                                revalidate();
//                                repaint();
//                            }
//                        });
//
//                        BlurChild blurImg = new BlurChild(new Style()
//                                .setBlur(10)
//                                .setBorder(new StyleBorder(10).setBorderWidth(1f).setOpacity(0.4f))
//                                .setOverlay(new StyleOverlay(new Color(255, 255, 255, 80), 0.1f)));
//                        blurImg.setLayout(new BorderLayout());
//                        blurImg.add(imageLabel, BorderLayout.CENTER);
//                        imagePanel.add(blurImg, BorderLayout.CENTER);
//                    } catch (Exception ex) {
//                        ex.printStackTrace();
//                        imagePanel.add(new JLabel("Image load failed"), BorderLayout.CENTER);
//                    }
//                } else {
//                    JLabel noImageLabel = new JLabel("No Image");
//                    noImageLabel.setForeground(Color.GRAY);
//                    noImageLabel.setHorizontalAlignment(SwingConstants.CENTER);
//                    imagePanel.add(noImageLabel, BorderLayout.CENTER);
//                }
//
//                card.add(textPanel, BorderLayout.CENTER);
//                card.add(imagePanel, BorderLayout.EAST);
//
//                contentPanel.add(card);
//                contentPanel.add(Box.createVerticalStrut(10));
//            }
//
//            if (!hasResults) {
//                JLabel none = new JLabel("No scheduled scans found.");
//                none.setForeground(Color.DARK_GRAY);
//                none.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
//                none.setAlignmentX(Component.LEFT_ALIGNMENT);
//                contentPanel.add(none);
//            }
//
//            contentPanel.revalidate();
//            contentPanel.repaint();
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
//        }
//    }
//
//    private JLabel label(String text) {
//        JLabel label = new JLabel(text);
//        label.setFont(label.getFont().deriveFont(Font.PLAIN, 13f));
//        return label;
//    }
//
//    private ImageIcon resizeImage(ImageIcon icon, int width, int height) {
//        Image img = icon.getImage();
//        Image resized = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
//        return new ImageIcon(resized);
//    }
//}
