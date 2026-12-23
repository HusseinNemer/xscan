    package raven.components;

import net.miginfocom.swing.MigLayout;
import raven.swing.blur.BlurBackground;
import raven.swing.blur.style.StyleOverlay;

import javax.swing.*;
import java.awt.*;
import raven.forms.Login;
import raven.forms.T_D_login;

public class MainForm extends BlurBackground {

    public MainForm() {
        ImageIcon icon = new ImageIcon(getClass().getResource("/raven/images/background6.png"));
        setOverlay(new StyleOverlay(new Color(50, 50, 50), 0.4f));
        setImage(icon.getImage());
        init();
    }

    private void init() {
    setLayout(new MigLayout("fill,insets 0 0 6 6", "[fill]", "[fill]"));

    int x = 3;
    boolean yes_no = Login.getyes();
    boolean noo = T_D_login.getnoo();

    boolean roo = T_D_login.getroo();

    if (yes_no) {
        systemMenu1 = new SystemMenu_pationt();
        add(systemMenu1, "dock west,gap 6 6 6 6,width 280!");
    } else if (roo) {
        systemMenu2 = new SystemMenu_doctor();
        add(systemMenu2, "dock west,gap 6 6 6 6,width 280!");
    } else if (noo) {
        systemMenu3 = new SystemMenu_tecnition();
        add(systemMenu3, "dock west,gap 6 6 6 6,width 280!");
    }

    title = new Title();
    desktopPane = new JDesktopPane();
    desktopPane.setLayout(null);
    desktopPane.setOpaque(false);
    FormManager.getInstance().setDesktopPane(desktopPane);

    add(title, "dock north,gap 0 6 6 6,height 50!");
    add(desktopPane);
}


    private SystemMenu_pationt systemMenu1;
    private SystemMenu_doctor systemMenu2;
    private SystemMenu_tecnition systemMenu3;
    
    private Title title;
    private JDesktopPane desktopPane;

    private void elseif(boolean b) {
        throw new UnsupportedOperationException("Not supported yet."); 
    }
}
