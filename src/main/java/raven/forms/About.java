package raven.forms;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.util.UIScale;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.geom.RoundRectangle2D;

public class About extends JPanel {

    public About() {
        init();
    }

    private void init() {
        setOpaque(false);
        addMouseListener(new MouseAdapter() {});
        setLayout(new MigLayout("wrap,fillx,insets 45 45 50 45", "[fill]"));

        //title
        JLabel title = new JLabel("About HMN Project", SwingConstants.CENTER);
        title.putClientProperty(FlatClientProperties.STYLE, "font:bold +10");

        // description 
        JLabel about_hmn_project = new JLabel("<html>Hi, my project is about medical imaging systems."
                + "<br><br>I built a simple system to help manage and organize these scans to support faster diagnosis and better workflow.</html>");

        // hon ken fy mashkel mosh 3am yet3araf 3al flatlaf ken yemshe bas ma ken supported so 8ayarneha la hed lshakl
        about_hmn_project.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // Add components to panel
        add(title);
        add(about_hmn_project, "gapy 20");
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
