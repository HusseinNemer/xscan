package raven.components;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;
import raven.drawer.component.header.SimpleHeader;
import raven.drawer.component.header.SimpleHeaderData;
import raven.drawer.component.menu.*;
import raven.drawer.component.menu.data.Item;
import raven.swing.AvatarIcon;
import raven.swing.blur.BlurChild;
import raven.swing.blur.style.GradientColor;
import raven.swing.blur.style.Style;
import raven.swing.blur.style.StyleBorder;
import raven.swing.blur.style.StyleOverlay;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Point2D;
import radiologistForm.Reditprofile;
import raven.forms.T_D_login;

import tecnition_form.ALTRA_image;
import tecnition_form.ALTRA_view;
import tecnition_form.CT_image;
import tecnition_form.CT_view;
import tecnition_form.ECHO_image;
import tecnition_form.ECHO_view;
import tecnition_form.Teditprofile;
import tecnition_form.XRAY_image;
import tecnition_form.XRAY_view;

public class SystemMenu_tecnition extends BlurChild {

    public SystemMenu_tecnition() {
        super(new Style()
                .setBlur(30)
                .setBorder(new StyleBorder(10)
                        .setOpacity(0.15f)
                        .setBorderWidth(1.2f)
                        .setBorderColor(new GradientColor(new Color(200, 200, 200), new Color(150, 150, 150), new Point2D.Float(0, 0), new Point2D.Float(1f, 0)))
                )
                .setOverlay(new StyleOverlay(new Color(0, 0, 0), 0.2f))
        );
        init();
    }

    private void init() {
    setLayout(new MigLayout("wrap,fill", "[fill]", "[grow 0][fill]"));
    simpleMenu = new SimpleMenu(getMenuOption());

    simpleMenu.setOpaque(false);
    JScrollPane scrollPane = new JScrollPane(simpleMenu);
    scrollPane.setBorder(BorderFactory.createEmptyBorder());
    scrollPane.setOpaque(false);
    scrollPane.getViewport().setOpaque(false);
    scrollPane.getVerticalScrollBar().setOpaque(false);
    scrollPane.getVerticalScrollBar().setUnitIncrement(10);
    scrollPane.getVerticalScrollBar().putClientProperty(FlatClientProperties.STYLE, "" +
            "trackArc:999;" +
            "width:5;" +
            "thumbInsets:0,0,0,0");

    
    SimpleHeader header = new SimpleHeader(getHeaderData());
    header.setOpaque(false);
    add(header);
    add(scrollPane);

//SwingUtilities.invokeLater(() -> {
//    FormManager.getInstance().showForm("Simple Read Title", new JLabel("Read", SwingConstants.CENTER));
//});
}

        String nothmn = T_D_login.getuser();

    private SimpleHeaderData getHeaderData() {
        return new SimpleHeaderData()
                .setTitle(nothmn)
               // .setDescription("email of the pationt.gmail.com")
                .setIcon(new AvatarIcon(getClass().getResource("/raven/images/logo2.png"), 80, 80, 999));
    }

    private SimpleMenuOption getMenuOption() {
    raven.drawer.component.menu.data.MenuItem[] items = new raven.drawer.component.menu.data.MenuItem[]{
        new Item.Label("SCHEDULES"),
        new Item("SCHEDULED SCANS", "scan1.svg")
            .subMenu("CT Scan")
            .subMenu("ECO Scan")
            .subMenu("Ultrasound Imaging")
            .subMenu("X-Ray Imaging"),

        new Item.Label("PATIENT M_IMAGE"),
        new Item("PREVIOUS SCANS", "scan1.svg")
            .subMenu("CT Scan")
            .subMenu("ECO Scan")
            .subMenu("Ultrasound Imaging")
            .subMenu("X-Ray Imaging"),
        new Item.Label("profile"),
        new Item("Edit", "profile.svg"),
    };

    return new SimpleMenuOption()
        .setBaseIconPath("raven/menu")
        .setIconScale(0.5f)
        .setMenus(items)
        .setMenuStyle(new SimpleMenuStyle() {
            @Override
            public void styleMenuPanel(JPanel panel, int[] index) {
                panel.setOpaque(false);
            }

            @Override
            public void styleMenuItem(JButton menu, int[] index) {
                menu.setContentAreaFilled(false);
            }
        })
        .addMenuEvent(new MenuEvent() {
            @Override
            public void selected(MenuAction menuAction, int[] ints) {
                System.out.println("Menu select");
                
                
                
                
                if (ints.length == 1) {
                        int index = ints[0];

                            if (index == 2) {
                                FormManager.getInstance().showFormWithBlur("Schedule Title", new Teditprofile());
    }}

                 if (ints.length == 2) {
    int index = ints[0];
    int subIndex = ints[1];

    
    
    
    if (index == 0 && subIndex == 0) {
        FormManager.getInstance().showForm("CT Scan", new CT_view());
    }
    if (index == 0 && subIndex == 1) {
        FormManager.getInstance().showForm("ECO Scan", new ECHO_view());
    }
    if (index == 0 && subIndex == 2) {
        FormManager.getInstance().showForm("Ultrasound", new ALTRA_view());
    }
    if (index == 0 && subIndex == 3) {
        FormManager.getInstance().showForm("X-Ray", new XRAY_view());
    }
    
    
    
    if (index == 1 && subIndex == 0) {
        FormManager.getInstance().showForm("CT Scan", new CT_image());
    }
    if (index == 1 && subIndex == 1) {
        FormManager.getInstance().showForm("ECO Scan", new ECHO_image());
    }
    if (index == 1 && subIndex == 2) {
        FormManager.getInstance().showForm("Ultrasound", new ALTRA_image());
    }
    if (index == 1 && subIndex == 3) {
        FormManager.getInstance().showForm("X-Ray", new XRAY_image());
    }

    
}

                }
            }
        );
}


    private SimpleMenu simpleMenu;
}
