package tecnition_form;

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

public class ALTRA_image extends JPanel {

    private  JPanel contente;
    private final List<Integer> ssidList = new ArrayList<>();
    private swing.TextField search;

    public ALTRA_image() {
        setOpaque(false);
        setLayout(new BorderLayout());

        BlurChild blurPanel = makeBlurPanel();

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Scheduled Scans with Medical Images");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 22f));
        titleLabel.setForeground(new Color(50, 50, 50));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        topPanel.add(titleLabel, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        searchPanel.setOpaque(false);
        search = Search("search");
        search.setPreferredSize(new Dimension(180, 30)); 
        searchPanel.add(search);
        topPanel.add(searchPanel, BorderLayout.EAST);

        contente = new JPanel();
        contente.setOpaque(false);
        contente.setLayout(new BoxLayout(contente, BoxLayout.Y_AXIS));

        JScrollPane scroller = new JScrollPane(contente);
        scroller.setOpaque(false);
        scroller.getViewport().setOpaque(false);
        scroller.setBorder(null);
        scroller.setViewportBorder(null);
        scroller.getVerticalScrollBar().setUnitIncrement(16);

        blurPanel.setLayout(new MigLayout("insets 15 15 15 15, fill", "[grow]", "[][grow]"));

        blurPanel.add(topPanel, "growx,wrap");
        blurPanel.add(scroller, "grow");

        add(blurPanel, BorderLayout.CENTER);

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { refreshList(); }
            public void removeUpdate(DocumentEvent e) { refreshList(); }
            public void insertUpdate(DocumentEvent e) { refreshList(); }

            private void refreshList() {
                loadImages(search.getText().trim());
            }
        });

        loadImages("");
    }

    private BlurChild makeBlurPanel() {
        return new BlurChild(new Style()
                .setBlur(15)
                .setBorder(new StyleBorder(20).setBorderWidth(0f).setOpacity(0f))
                .setOverlay(new StyleOverlay(new Color(255, 255, 255), 0.1f)));
    }

    private void loadImages(String filter) {
        contente.removeAll();
        ssidList.clear(); 

        String dbUrl = raven.main.Db.URL;
        String dbUser = raven.main.Db.USER;
        String dbPass = raven.main.Db.PASSWORD;

        String loggedTech = T_D_login.getuser();
        String techShift = null;

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass)) {

            String shiftQuery = """
                SELECT t.shift
                FROM technicians t
                JOIN users u ON t.user_id = u.id
                WHERE u.username = ?
            """;

            try (PreparedStatement psShift = conn.prepareStatement(shiftQuery)) {
                psShift.setString(1, loggedTech);
                try (ResultSet rsShift = psShift.executeQuery()) {
                    if (rsShift.next()) {
                        techShift = rsShift.getString("shift");
                    }
                }
            }

            String time = "";
            if ("AM".equalsIgnoreCase(techShift)) {
                time = " AND s.scan_time BETWEEN '08:00:00' AND '12:00:00' ";
            } else if ("PM".equalsIgnoreCase(techShift)) {
                time = " AND s.scan_time BETWEEN '13:00:00' AND '17:00:00' ";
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

            String query = """
                SELECT s.id AS scheduled_id, u.username, p.full_name, s.scan_date, s.scan_time, sc.type
                FROM scheduled_scans s
                JOIN patients p ON s.patient_id = p.user_id
                JOIN users u ON p.user_id = u.id
                JOIN scans sc ON s.scan_id = sc.id
                WHERE s.is_active = 1
                  AND s.scan_id = 4
            """ + time +
            (filter.isEmpty()?"":"AND"+filterterm) +
            " ORDER BY s.scan_date, s.scan_time";

            String imageQuery = """
                SELECT image_url FROM medical_images
                WHERE patient_id = (SELECT patient_id FROM scheduled_scans WHERE id = ?)
                  AND scheduled_scan_id = ?
                ORDER BY uploaded_at DESC LIMIT 1
            """;
            
            
            
            
            
             
            
           
            
           



            SimpleDateFormat datet = new SimpleDateFormat("yyyy-MM-dd");//ba3mel display lal time
            SimpleDateFormat timet = new SimpleDateFormat("HH:mm:ss");
            SimpleDateFormat datey = new SimpleDateFormat("EEEE, MMMM d, yyyy");
            SimpleDateFormat timey = new SimpleDateFormat("h:mm a");

            try (PreparedStatement ps = conn.prepareStatement(query);
                 PreparedStatement psImg = conn.prepareStatement(imageQuery)) {
                
                
                
                
                 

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

                        int schedId = rs.getInt("scheduled_id");
                        String uname = rs.getString("username");
                        String patientname = rs.getString("full_name");

                        Date scanDate = datet.parse(rs.getString("scan_date"));
                        Date scanTime = timet.parse(rs.getString("scan_time"));
                        String scanType = rs.getString("type");//5aleha 3a janeb 2e7teyat

                        String nicedate = datey.format(scanDate);
                        String nicetime = timey.format(scanTime);

                        psImg.setInt(1, schedId);
                        psImg.setInt(2, schedId);

                        String imgUrl = null;
                        try (ResultSet rsImg = psImg.executeQuery()) {
                            if (rsImg.next()) {
                                imgUrl = rsImg.getString("image_url");
                            }
                        }

                        JPanel card = new JPanel(new BorderLayout());
                        card.setOpaque(false);
                        card.setAlignmentX(Component.LEFT_ALIGNMENT);
                        card.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
                                BorderFactory.createEmptyBorder(10, 10, 15, 10)
                        ));

                        JPanel textBox = new JPanel();
                        textBox.setLayout(new BoxLayout(textBox, BoxLayout.Y_AXIS));
                        textBox.setOpaque(false);

                        JLabel lblUser = new JLabel("Username: " + uname);
                        lblUser.setFont(lblUser.getFont().deriveFont(Font.BOLD, 14f));
                        JLabel lblName = new JLabel("Full Name: " + patientname);
                        JLabel lblDate = new JLabel("Date: " + nicedate);
                        JLabel lblTime = new JLabel("Time: " + nicetime);

                        textBox.add(lblUser);
                        textBox.add(Box.createVerticalStrut(2));
                        textBox.add(lblName);
                        textBox.add(Box.createVerticalStrut(2));
                        textBox.add(lblDate);
                        textBox.add(Box.createVerticalStrut(2));
                        textBox.add(lblTime);

                        JPanel imgPanel = new JPanel(new BorderLayout());
                        imgPanel.setOpaque(false);
                        imgPanel.setPreferredSize(new Dimension(400, 400));

                        if (imgUrl != null && !imgUrl.isEmpty()) {
                            try {
                                BufferedImage originalImage = ImageIO.read(new File(imgUrl));

                                ImageIcon icon = new ImageIcon(originalImage);
                                JLabel imgLabel = new JLabel();
                                imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
                                imgLabel.setIcon(resizeImage(icon, 300, 300));

                                imgLabel.addMouseListener(new MouseAdapter() {
                                    boolean expanded = false;
                                    @Override
                                    public void mouseClicked(MouseEvent e) {
                                        imgLabel.setIcon(resizeImage(icon, expanded ? 300 : 400, expanded ? 300 : 400));
                                        expanded = !expanded;
                                        revalidate();
                                        repaint();
                                    }
                                });

                                BlurChild blurredImage = new BlurChild(new Style()
                                        .setBlur(10)
                                        .setBorder(new StyleBorder(10).setBorderWidth(1f).setOpacity(0.4f))
                                        .setOverlay(new StyleOverlay(new Color(255, 255, 255, 80), 0.1f)));
                                blurredImage.setLayout(new BorderLayout());
                                blurredImage.add(imgLabel, BorderLayout.CENTER);

                                imgPanel.add(blurredImage, BorderLayout.CENTER);

                            } catch (Exception ex) {
                                ex.printStackTrace();
                                imgPanel.add(new JLabel("Image load failed"), BorderLayout.CENTER);
                            }
                        } else {
                            JLabel noimage = new JLabel("No Image");
                            noimage.setForeground(Color.GRAY);
                            noimage.setHorizontalAlignment(SwingConstants.CENTER);
                            imgPanel.add(noimage, BorderLayout.CENTER);
                        }

                        card.add(textBox, BorderLayout.CENTER);
                        card.add(imgPanel, BorderLayout.EAST);

                        contente.add(card);
                        contente.add(Box.createVerticalStrut(5));
                    }

                    if (!hasResults) {
                        JLabel none= new JLabel("No scheduled scans found.");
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

    private ImageIcon resizeImage(ImageIcon icon, int width, int height) {
        Image img = icon.getImage();
        Image scaled = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
}
