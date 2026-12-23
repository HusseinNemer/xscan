package raven.main;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.util.UIScale;
import raven.forms.Home;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import raven.forms.Login;
import raven.popup.GlassPanePopup;

public class Main extends JFrame {
    private Home home;
    private Login login;

    public Main() {
        
        init();
    }

    private void init() {
        GlassPanePopup.install(this);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
 Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
         setSize(screenSize.width, screenSize.height);

 setLocationRelativeTo(null);
        
        //hed login with callback la ya3mel launch 3al second application(2ane msame application)
        //lsabeb 7atta ma 7atayto overlay (application) kramet 2eza sar 2aya 3otl b l home page ma yodrob kol l syst...
        login = new Login(this, () -> {
            EventQueue.invokeLater(() -> {
                new Application().setVisible(true); //byefta7 l application class
            });
        });
        
        home = new Home();
        setContentPane(home);
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                home.initOverlay(Main.this);
                home.play(0);
            }
            @Override
            public void windowClosing(WindowEvent e) {
                home.stop();
            }
        });
    }

    public static void main(String[] args) {
        FlatRobotoFont.install();
        FlatLaf.registerCustomDefaultsSource("raven.themes");
        FlatMacDarkLaf.setup();
        UIManager.put("defaultFont", new Font("Roboto", Font.PLAIN, 13));
        EventQueue.invokeLater(() -> new Main().setVisible(true));
    }
}
