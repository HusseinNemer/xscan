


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
import pationt_forms.CT;
import pationt_forms.ECHO;
import pationt_forms.schedual_view;
import radiologistForm.ALTRA_REPORT;
import radiologistForm.ALTRA_REPORT_INSERT1;
import radiologistForm.CT_REPORT;
import radiologistForm.DCT_REPORT_INSERT1;
import radiologistForm.DECHO_REPORT_INSERT1;
import radiologistForm.DXRAY_REPORT_INSERT;
import radiologistForm.ECHO_REPORT;
import radiologistForm.Reditprofile;
import radiologistForm.XRAY_REPORT;
import raven.forms.T_D_login;

public class SystemMenu_doctor extends BlurChild {

    public SystemMenu_doctor() {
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
    setLayout(new MigLayout("wrap,fill", "[fill]", "[grow 0][fill]"));//men faw2 la ta7t menbalesh men l 0 wel 'y' howe lbyet8ayar l 'x' bedalo 0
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
// part L header 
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
                //.setDescription("email of the doctor.gmail.com") 2ensa ma 2ela 3aze kont bade 2a3mel llogin bel email bas balke ken la account mzayyaf 
                .setIcon(new AvatarIcon(getClass().getResource("/raven/images/logo2.png"), 80, 80, 999));
    }

    private SimpleMenuOption getMenuOption() {
        raven.drawer.component.menu.data.MenuItem items[] = new raven.drawer.component.menu.data.MenuItem[]{
               // new Item.Label("MAIN"),
                //new Item("Dashboard", "dashboard.svg"),
                new Item.Label("PATIENTS"),
            
                new Item("SCANS", "scan1.svg")
                        .subMenu("CT Scan")
                        .subMenu("ECO Scan")
                        .subMenu("Ultra_Sound Imiging")
                        .subMenu("XRAY Imiging"),
                
                new Item.Label("Reports"),
                
                
                new Item("REPORTS", "ui.svg")
                .subMenu("CT Scan")
                        .subMenu("ECO Scan")
                        .subMenu("Ultra_Sound Imiging")
                        .subMenu("XRAY Imiging"),
                
                
                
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
                        System.out.print("Menu select");
                        
                        
                        
                        
                        
                        if (ints.length == 1) {
                        int index = ints[0];

                            if (index == 2) {
                                FormManager.getInstance().showFormWithBlur("Schedule Title", new Reditprofile());
    }}
                        
                        
                        
                        
                        if (ints.length == 2) {
    int index = ints[0];
    int subIndex = ints[1];

    if (index == 0 && subIndex == 0) {
        FormManager.getInstance().showForm("CT Scan Title", new DCT_REPORT_INSERT1());
    }

    if (index == 0 && subIndex == 1) {
        FormManager.getInstance().showForm("ECO Scan Title", new DECHO_REPORT_INSERT1());
    }

    if (index == 0 && subIndex == 2) {
        FormManager.getInstance().showForm("Ultrasound Title", new ALTRA_REPORT_INSERT1());
    }

    if (index == 0 && subIndex == 3) {
        FormManager.getInstance().showForm("X-Ray Title", new DXRAY_REPORT_INSERT());
    }
    
    

    if (index == 1 && subIndex == 0) {
        FormManager.getInstance().showForm("CT Scan Title", new CT_REPORT());
    }

    if (index == 1 && subIndex == 1) {
        FormManager.getInstance().showForm("ECO Scan Title", new ECHO_REPORT());
    }

    if (index == 1 && subIndex == 2) {
        FormManager.getInstance().showForm("Ultrasound Title", new ALTRA_REPORT());
    }

    if (index == 1 && subIndex == 3) {
        FormManager.getInstance().showForm("X-Ray Title", new XRAY_REPORT());
    }
}
 
                        
                        
                        


                    }
                })
                ;

    }

    private SimpleMenu simpleMenu;
}
