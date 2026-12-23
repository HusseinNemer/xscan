/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pationt_forms;


import net.miginfocom.swing.MigLayout;
import raven.swing.blur.BlurChild;
import raven.swing.blur.style.*;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Balbeek_leez_wel_nakhwe_wel_karame_doctors_view extends JPanel {

    private static final Color PRIMARY_COLOR = new Color(59, 130, 246);
    private static final Color TEXT_COLOR = new Color(50, 50, 50);
    private static final float TITLE_FONT_SIZE = 22f;

    private final JPanel doctorList;

    public Balbeek_leez_wel_nakhwe_wel_karame_doctors_view() {
        setOpaque(false);
        setLayout(new BorderLayout());

        BlurChild blurPanel = createBlurPanel();
        doctorList = new JPanel();
        doctorList.setOpaque(false);
        doctorList.setLayout(new BoxLayout(doctorList, BoxLayout.Y_AXIS));

        buildUI(blurPanel);
        loadDoctors(doctorList);
    }

    private BlurChild createBlurPanel() {
        return new BlurChild(new Style()
            .setBlur(10)
            .setBorder(new StyleBorder(10).setBorderWidth(0f).setOpacity(0f))
            .setOverlay(new StyleOverlay(new Color(255, 255, 255), 0.08f)));
    }

    private void buildUI(BlurChild blurPanel) {
        blurPanel.setLayout(new MigLayout("insets 30 30 30 30, fill", "[fill]", "[][grow]"));

        JLabel titleLabel = new JLabel("Doctors List");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, TITLE_FONT_SIZE));
        titleLabel.setForeground(TEXT_COLOR);

        JScrollPane scrollPane = new JScrollPane(doctorList);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setViewportBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        blurPanel.add(titleLabel, "span, wrap");
        blurPanel.add(scrollPane, "grow, wrap");

        add(blurPanel, BorderLayout.CENTER);
    }

    private void loadDoctors(JPanel container) {
        container.removeAll();
        String url = raven.main.Db.URL;
        String user = raven.main.Db.USER;
        String pass = raven.main.Db.PASSWORD;

        String query = "SELECT Dname, phonenb, country, city, specialization, urls FROM doctors WHERE city = 'Baalbek'";

        try (Connection conn = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {
                found = true;

                String dname = rs.getString("Dname");
                String phone = rs.getString("phonenb");
                String country = rs.getString("country");
                String city = rs.getString("city");
                String specialization = rs.getString("specialization");
                String docUrl = rs.getString("urls");

                JPanel card = new JPanel();
                card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
                card.setOpaque(false);
                card.setAlignmentX(Component.LEFT_ALIGNMENT);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
                    BorderFactory.createEmptyBorder(10, 10, 15, 10)
                ));

                card.add(createLabel("Name: " + dname, true));
                card.add(createLabel("Phone: " + phone));
                card.add(createLabel("Country: " + country));
                card.add(createLabel("City: " + city));
                card.add(createLabel("Specialization: " + specialization));
                card.add(createLabel("Website: " + docUrl));
                container.add(card);
                container.add(Box.createVerticalStrut(5));
            }

            if (!found) {
                JLabel none = new JLabel("No doctors found.");
                none.setForeground(Color.DARK_GRAY);
                none.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
                none.setAlignmentX(Component.LEFT_ALIGNMENT);
                container.add(none);
            }

            container.revalidate();
            container.repaint();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Failed to load doctors: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JLabel createLabel(String text) {
        return createLabel(text, false);
    }

    private JLabel createLabel(String text, boolean bold) {
        JLabel label = new JLabel(text);
        if (bold) {
            label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        }
        return label;
    }
}

