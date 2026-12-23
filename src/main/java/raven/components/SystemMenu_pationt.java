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
import pationt_forms.ALTRA;
import pationt_forms.Balbeek_leez_wel_nakhwe_wel_karame_doctors_view;
import pationt_forms.Bdoctors_view;
import pationt_forms.CT;
import pationt_forms.ECHO;
import pationt_forms.EditProfile;
import pationt_forms.Pimage;
import pationt_forms.XRAY;
import pationt_forms.Zdoctors_view1;
import pationt_forms.cost;
import pationt_forms.schedual_view;
import raven.forms.Login;

public class SystemMenu_pationt extends BlurChild {

    public SystemMenu_pationt() {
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

    // header
    SimpleHeader header = new SimpleHeader(getHeaderData());
    header.setOpaque(false);
    add(header);
    add(scrollPane);

//SwingUtilities.invokeLater(() -> {
//    FormManager.getInstance().showForm("Simple Read Title", new JLabel("Read", SwingConstants.CENTER));
//});
}


    private SimpleHeaderData getHeaderData() {
        String username = Login.getuser();
        return new SimpleHeaderData()
                .setTitle(username)
               // .setDescription("email of the pationt.gmail.com")
                .setIcon(new AvatarIcon(getClass().getResource("/raven/images/logo2.png"), 80, 80, 999));
    }

    private SimpleMenuOption getMenuOption() {
        raven.drawer.component.menu.data.MenuItem items[] = new raven.drawer.component.menu.data.MenuItem[]{
               // new Item.Label("MAIN"),
                //new Item("Dashboard", "dashboard.svg"),
                new Item.Label("SCANS"),
                new Item("AVAILABLE SCANS", "scan1.svg")
                        .subMenu("CT Scan")
                        .subMenu("ECO Scan")
                        .subMenu("Ultra_Sound Imiging")
                        .subMenu("XRAY Imiging"),
                //new Item("Chat", "chat.svg"),
                //new Item("Calendar", "calendar.svg"),
                new Item.Label("TECHNICIAN "),
                
                new Item("SCHEDUAL", "dashboard.svg"),
                
                new Item("REPORTS", "ui.svg"),
                
               
                
                
                new Item.Label("DIRECTORY"),
                
                
                
                new Item("LOCATION", "location.svg")
                        .subMenu("Beirut")
                        .subMenu("Baalbek")
                        
                        //.subMenu("Saida")
                       // .subMenu("Nabatieh")
                        //.subMenu("Zahle")
                ,
               
                new Item("DOCTOR_NB", "phone.svg")
                        .subMenu("Beirut")
                        .subMenu("Baalbek")
                        .subMenu("Zahle"),
                
                
               
                
                
                new Item.Label("FEE"),
                
                
                new Item("COST", "chart.svg"),
                
                new Item.Label("profile"),
                
                new Item("Edit", "profile.svg")
                        ,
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
                        
                        
                        
                         // Top-level item clicks (ints.length == 1)
                     if (ints.length == 1) {
                        int index = ints[0];

                            if (index == 1) {
                                FormManager.getInstance().showFormWithBlur("Schedule Title", new schedual_view());
    }

                            if (index == 2) {
                                FormManager.getInstance().showFormWithBlur("Reports Title",new Pimage());
    }

                            if (index == 5) {
                                FormManager.getInstance().showFormWithBlur("Cost Title", new cost());
    }  
                     
                     if (index == 6) {
                                FormManager.getInstance().showFormWithBlur("Cost Title", new EditProfile());
    }}
                     
                     else if (ints.length == 2) {
    int index = ints[0];
    int subIndex = ints[1];

    // AVAILABLE SCANS submenus
    if (index == 0 && subIndex == 0) {
        FormManager.getInstance().showFormWithBlur("CT Scan Title", new CT());
    }
    if (index == 0 && subIndex == 1) {
        FormManager.getInstance().showFormWithBlur("ECO Scan Title",new ECHO());
    }
    if (index == 0 && subIndex == 2) {
        FormManager.getInstance().showFormWithBlur("Ultrasound Title", new ALTRA());
    }
    if (index == 0 && subIndex == 3) {
        FormManager.getInstance().showFormWithBlur("X-Ray Title", new XRAY());
    }

    // LOCATION submenus
    if (index == 3 && subIndex == 1) {
        FormManager.getInstance().showFormWithBlur("Baalbek Title", new JLabel("Coming SOON", SwingConstants.CENTER));
    }
    if (index == 3 && subIndex == 0) {
        FormManager.getInstance().showFormWithBlur("Beirut Title", new JLabel("Beirut", SwingConstants.CENTER));
    }
//    if (index == 3 && subIndex == 2) {
//        FormManager.getInstance().showFormWithBlur("Saida Title", new JLabel("Saida", SwingConstants.CENTER));
//    }
//    if (index == 3 && subIndex == 3) {
//        FormManager.getInstance().showFormWithBlur("Nabatieh Title", new JLabel("Nabatieh", SwingConstants.CENTER));
//    }
//    if (index == 3 && subIndex == 4) {
//        FormManager.getInstance().showFormWithBlur("Zahle Title", new JLabel("Zahle", SwingConstants.CENTER));
//    }

    // DOCTOR_NB submenus
    if (index == 4 && subIndex == 0) {
        FormManager.getInstance().showFormWithBlur("Doctor Beirut ", new Bdoctors_view());
    }
    if (index == 4 && subIndex == 1) {
        FormManager.getInstance().showFormWithBlur("Doctor Baalbek ", new Balbeek_leez_wel_nakhwe_wel_karame_doctors_view());
    }
    if (index == 4 && subIndex == 2) {
        FormManager.getInstance().showFormWithBlur("Doctor Zahle", new Zdoctors_view1());
    }
}



                    }
                })
                ;

    }

    private SimpleMenu simpleMenu;
}
