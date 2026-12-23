package raven.components;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import raven.swing.blur.BlurChild;
import raven.swing.blur.style.GradientColor;
import raven.swing.blur.style.Style;
import raven.swing.blur.style.StyleBorder;
import raven.swing.blur.style.StyleOverlay;

import java.awt.*;
import java.awt.geom.Point2D;
import java.net.URI;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import net.miginfocom.swing.MigLayout;



public class Title extends BlurChild  {

    
    public Title() {
    super(null); 
    setOpaque(true);
    init();
}

    private void init() {
    //3am nesta3mel one row w many horizantal ya kbyyyyyr
    setLayout(new MigLayout("insets 0, fillx", "[]push", "[]"));

    JPanel horizontalMenu = new JPanel(new MigLayout("insets 5, gap 10, align center", "", "[]"));
    horizontalMenu.setOpaque(false);

   String[] names = {"facebook", "instagram", "telegram"};
String[] urls = {
    "https://www.facebook.com/share/1AoJvadeV1/",
    "https://www.instagram.com/hus.___.nmr/profilecard/?igsh=aXh2dnRjMzNrNWc4",
    "https://t.me/+9FsbFhq1uX1mM2I0"
};
String[] icons = {
    "raven/menu/facebook.svg",
    "raven/menu/instagram.svg",
    "raven/menu/telegram.svg"
};

for (int i = 0; i < names.length; i++) {
    String name = names[i];
    String url = urls[i];
    String iconPath = icons[i];

    JButton btn = new JButton("", new FlatSVGIcon(iconPath, 20, 20));
    btn.setToolTipText(name.substring(0, 1).toUpperCase() + name.substring(1));
    btn.setFocusPainted(false);
    btn.setContentAreaFilled(false);
    btn.setBorderPainted(false);
    btn.setOpaque(false);
    btn.putClientProperty(FlatClientProperties.STYLE, "arc:20;focusWidth:0;hoverBackground:lighten(@background,5%);");

    btn.addActionListener(e -> {
        try {
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    });

    horizontalMenu.add(btn);
}



    JScrollPane scrollPane = new JScrollPane(horizontalMenu,
            JScrollPane.VERTICAL_SCROLLBAR_NEVER,
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

    scrollPane.setBorder(BorderFactory.createEmptyBorder());
    scrollPane.setOpaque(false);
    scrollPane.getViewport().setOpaque(false);
    scrollPane.getHorizontalScrollBar().setOpaque(false);
    scrollPane.getHorizontalScrollBar().setUnitIncrement(10);
    scrollPane.getHorizontalScrollBar().putClientProperty(FlatClientProperties.STYLE, "" +
            "trackArc:999;" +
            "thumbInsets:0,0,0,0;" 
            );

    // Now add to the single horizontal row
    add(scrollPane, "growx");
}
    
    
    
    
    
    
    public void  Titlewithblure() {
        new Style()
                .setBlur(30)
                .setBorder(new StyleBorder(10)
                        .setOpacity(0.15f)
                        .setBorderWidth(1.2f)
                        .setBorderColor(new GradientColor(new Color(200, 200, 200), new Color(150, 150, 150), new Point2D.Float(0, 0), new Point2D.Float(1f, 0)))
                )
                .setOverlay(new StyleOverlay(new Color(0, 0, 0), 0.2f))
        ;
        
    }//ma sta3malta halla2 5aleha la ba3dyn 


    

    

    }

   

