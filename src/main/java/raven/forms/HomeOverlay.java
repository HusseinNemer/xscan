package raven.forms;

import raven.main.Application;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.util.Animator;
import com.formdev.flatlaf.util.CubicBezierEasing;
import net.miginfocom.swing.MigLayout;
import raven.components.EventHomeOverlay;
import raven.components.HeaderButton;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.util.List;

public class HomeOverlay extends JWindow {

    public PanelOverlay getOverlay() {
        return overlay;
    }
    private JFrame mainFrame;
    private PanelOverlay overlay;
    private List<ModelLocation> locations;

    public HomeOverlay(JFrame frame, List<ModelLocation> locations) {
        super(frame);
        this.mainFrame = frame;  // 2awel lshy ma kona mesta3mleno ka frame ba3dayn ttarayna kramet ne2dar nente2el men page la page 
        this.locations = locations;
        init();
    }

    private void init() {
        setBackground(new Color(35, 96, 135, 80));
        setLayout(new BorderLayout());
        overlay = new PanelOverlay();
        add(overlay);
    }

    public class PanelOverlay extends JPanel {

        public void setEventHomeOverlay(EventHomeOverlay eventHomeOverlay) {
            this.eventHomeOverlay = eventHomeOverlay;
        }

        private MigLayout migLayout;
        private EventHomeOverlay eventHomeOverlay;
        private AnimationType animationType = AnimationType.NONE;
        private Animator animator;
        private Animator loginAnimator;
        private Animator signupAnimator;
        private Animator AboutAnimator;
        private Animator TDloginAnimator;
        private float animate;
        private int index;
        private boolean showLogin;
        private boolean showsignup;
        private boolean showAbout;
        private boolean showTDlogin;
        

        public void setIndex(int index) {
            this.index = index;
            ModelLocation location = locations.get(index);
            textTitle.setText(location.getTitle());
            textDescription.setText(location.getDescription());
        }

        public PanelOverlay() {
            init();
        }

        private void init() {
            setOpaque(false);
            migLayout = new MigLayout("fill,insets 10 180 10 180", "fill", "[grow 0][]");
            setLayout(migLayout);
            createHeader();
            createPageButton();
            createLogin();
            createsignup();
            createAbout();//appeard la2eno se set the x position to 100%
            createTDlogin();
            JPanel panel = new JPanel(new MigLayout("wrap", "", "[]30[]"));
            panel.setOpaque(false);
            textTitle = new JTextPane();
            textDescription = new JTextPane();
            
            
            cmdReadMore = new JButton("Read More");
            
            
            textTitle.setOpaque(false);//kramet l background color
            textTitle.setEditable(false);
            textTitle.putClientProperty(FlatClientProperties.STYLE, "" +
                    "font:bold +40;" +
                    "border:0,0,0,0");

            textDescription.setOpaque(false);
            textDescription.setEditable(false);
            textDescription.putClientProperty(FlatClientProperties.STYLE, "" +
                    "font:bold +2;" +
                    "border:0,0,0,0");
            cmdReadMore.putClientProperty(FlatClientProperties.STYLE, "" +
                    "background:$Component.accentColor;" +
                    "borderWidth:0;" +
                    "margin:5,15,5,15;" +
                    "focusWidth:0;" +
                    "innerFocusWidth:0;" +
                    "arc:999");
            panel.add(textTitle);
            panel.add(textDescription);
            panel.add(cmdReadMore);
            add(panel, "width 50%!");
            
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseReleased(MouseEvent e) {
                    runLoginAnimation(false);
                }
            });
            
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseReleased(MouseEvent e) {
                    runsignupAnimation(false);
                }
            });
            
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseReleased(MouseEvent e) {
                    runAboutAnimation(false);
                }
            });
            
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseReleased(MouseEvent e) {
                    runTDloginAnimation(false);
                }
            });
            
            
            animator = new Animator(500, new Animator.TimingTarget() {
                @Override
                public void timingEvent(float v) {
                    animate = v;
                    repaint();
                }

                @Override
                public void end() {
                    if (animationType == AnimationType.CLOSE_VIDEO) {
                        eventHomeOverlay.onChanged(index);
                        SwingUtilities.invokeLater(() -> {
                            sleep(500);
                            runAnimation(index, AnimationType.SHOW_VIDEO);
                        });
                    } else {
                        animationType = AnimationType.NONE;
                    }
                }
            });
            
            loginAnimator = new Animator(500, new Animator.TimingTarget() {
                @Override
                public void timingEvent(float v) {
                    float f = showLogin ? v : 1f - v;
                    int x = (int) ((350 + 180) * f);
                    migLayout.setComponentConstraints(panelLogin, "pos 100%-" + x + " 0.5al, w 350");
                    revalidate();
                }
            });
            animator.setInterpolator(CubicBezierEasing.EASE_IN);
            loginAnimator.setInterpolator(CubicBezierEasing.EASE);
            
            
            TDloginAnimator = new Animator(500, new Animator.TimingTarget() {
                @Override
                public void timingEvent(float v) {
                    float f = showTDlogin ? v : 1f - v;
                    int x = (int) ((350 + 180) * f);
                    migLayout.setComponentConstraints(panelTDlogin, "pos 100%-" + x + " 0.5al, w 350");
                    revalidate();
                }
            });
            animator.setInterpolator(CubicBezierEasing.EASE_IN);
            TDloginAnimator.setInterpolator(CubicBezierEasing.EASE);
            
            
            
            
            signupAnimator = new Animator(500, new Animator.TimingTarget() {
                @Override
                public void timingEvent(float v) {
                    float f = showsignup ? v : 1f - v;
                    int x = (int) ((350 + 180) * f);
                    migLayout.setComponentConstraints(panelsignup, "pos 100%-" + x + " 0.5al, w 350");
                    revalidate();
                }
            });
            animator.setInterpolator(CubicBezierEasing.EASE_IN);
            signupAnimator.setInterpolator(CubicBezierEasing.EASE);
            
            
            AboutAnimator = new Animator(500, new Animator.TimingTarget() {
                @Override
                public void timingEvent(float v) {
                    float f = showAbout ? v : 1f - v;
                    int x = (int) ((350 + 180) * f);
                    migLayout.setComponentConstraints(panelabout, "pos 100%-" + x + " 0.5al, w 350");
                    revalidate();
                }
            });
            animator.setInterpolator(CubicBezierEasing.EASE_IN);
            AboutAnimator.setInterpolator(CubicBezierEasing.EASE);
            
            
        }
        

        private void sleep(long l) {
            try {
                Thread.sleep(l);
            } catch (Exception e) {
                System.err.println(e);
            }
        }

        private void createHeader() {
            header = new JPanel(new MigLayout("fill", "[]push[][]"));
            header.setOpaque(false);
            JLabel title = new JLabel("XSCAN");
            title.putClientProperty(FlatClientProperties.STYLE, "" +
                    "font:bold +10");
            
            HeaderButton about = new HeaderButton("About");
            HeaderButton TD = new HeaderButton("T/R Login");
            HeaderButton Signup = new HeaderButton("Sign up");
            HeaderButton login = new HeaderButton("Login");

            login.addActionListener(e -> {
                runLoginAnimation(true);
            });
            
            Signup.addActionListener(e -> {
                runsignupAnimation(true);
            });
            
            about.addActionListener(e -> {
                runAboutAnimation(true);
            });
            
            TD.addActionListener(e -> {
                runTDloginAnimation(true);
            });

            header.add(title);
            
            header.add(about);
            header.add(TD);
            
            header.add(Signup);
            header.add(login);
            add(header, "wrap");
        }

        
        
        
        
        
       private void createLogin() {
    // pss both mainFrame and the login 
    panelLogin = new Login(mainFrame, () -> {
        // this will run after successful login
        mainFrame.dispose(); // bsaker the login window
        new Application().setVisible(true); // befta7 lapplication class
    });
    add(panelLogin, "pos 100% 0.5al,w 350");
}
        
        private void createsignup() {
            panelsignup = new signup();
            add(panelsignup, "pos 100% 0.5al,w 350");
        }
        
        private void createAbout() {
            panelabout = new About();
            add(panelabout, "pos 100% 0.5al,w 350");
        }// set position on 100% la 7atta ne5feha
        
        private void createTDlogin() {
    // pss both mainFrame and the login 
    panelTDlogin = new T_D_login(mainFrame, () -> {
        // this will run after successful login
        mainFrame.dispose(); // bsaker the login window
        new Application().setVisible(true); // befta7 lapplication class
    });
    add(panelTDlogin, "pos 100% 0.5al,w 350");//ma 7a tbayen 3al screen
}

        
        
        

        private void createPageButton() {
            JPanel panel = new JPanel(new MigLayout("gapx 20"));
            panel.setOpaque(false);
            for (int i = 0; i < locations.size(); i++) {
                JButton cmd = new JButton("");
                cmd.putClientProperty(FlatClientProperties.STYLE, "" +
                        "margin:5,5,5,5;" +
                        "arc:999;" +
                        "borderWidth:0;" +
                        "focusWidth:0;" +
                        "innerFocusWidth:0;" +
                        "selectedBackground:$Component.accentColor");
                cmd.setCursor(new Cursor(Cursor.HAND_CURSOR));
                final int index = i;
                cmd.addActionListener(e -> {
                    if (this.index != index) {
                        boolean act = runAnimation(index, AnimationType.CLOSE_VIDEO);
                        if (act) {
                            setSelectedButton(panel, index);
                        }
                    }
                });
                panel.add(cmd);
            }
            add(panel, "pos 0.5al 80%");
            setSelectedButton(panel, index);
        }

        private void setSelectedButton(JPanel panel, int index) {
            int count = panel.getComponentCount();
            for (int i = 0; i < count; i++) {
                JButton cmd = (JButton) panel.getComponent(i);
                if (i == index) {
                    cmd.setSelected(true);
                } else {
                    cmd.setSelected(false);
                }
            }
        }

        private boolean runAnimation(int index, AnimationType animationType) {
            if (!animator.isRunning()) {
                this.animate = 0;
                this.animationType = animationType;
                this.index = index;
                animator.start();
                return true;
            } else {
                return false;
            }
        }

        private void runLoginAnimation(boolean show) {
            if (showLogin != show) {
                if (!loginAnimator.isRunning()) {
                    showLogin = show;
                    loginAnimator.start();
                }
            }
        }
        
        
        private void runTDloginAnimation(boolean show) {
            if (showTDlogin != show) {
                if (!TDloginAnimator.isRunning()) {
                    showTDlogin = show;
                    TDloginAnimator.start();
                }
            }
        }
        
        private void runsignupAnimation(boolean show) {
            if (showsignup != show) {
                if (!signupAnimator.isRunning()) {
                    showsignup = show;
                    signupAnimator.start();
                }
            }
        }
        
        private void runAboutAnimation(boolean show) {
            if (showAbout != show) {
                if (!AboutAnimator.isRunning()) {
                    showAbout = show;
                    AboutAnimator.start();
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (animationType != AnimationType.NONE) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int width = getWidth();
                int height = getHeight();
                g2.setColor(UIManager.getColor("Component.accentColor"));
                Rectangle rec = new Rectangle(0, 0, width, height);
                if (animationType == AnimationType.CLOSE_VIDEO) {
                    g2.setComposite(AlphaComposite.SrcOver.derive(animate));
                    g2.fill(rec);
                } else {
                    Area area = new Area(rec);
                    area.subtract(new Area(createHMN(rec)));
                    g2.fill(area);
                }
                g2.dispose();
            }
            super.paintComponent(g);
        }

        private Shape createHMN(Rectangle rec) {
    int maxSize = Math.max(rec.width, rec.height);
    float size = maxSize * animate;

    float x = (rec.width - size) / 2;
    float y = (rec.height - size) / 2;

    float textSize = size * 0.5f;  

    Font font = new Font("Arial", Font.BOLD, (int) textSize);
    FontRenderContext frc = new FontRenderContext(null, true, true);

    TextLayout layout = new TextLayout("omak", font, frc);
    Shape shape = layout.getOutline(null);

    AffineTransform transform = new AffineTransform();
    transform.translate(
        x + (size - shape.getBounds2D().getWidth()) / 2,
        y + (size + shape.getBounds2D().getHeight()) / 2
    );

    return transform.createTransformedShape(shape);
}


        private JPanel header;
        private JTextPane textTitle;
        private JTextPane textDescription;
        private JButton cmdReadMore;
        private Login panelLogin;
        private signup panelsignup;
        private About panelabout;
        private T_D_login panelTDlogin;
    }

    public enum AnimationType {
        CLOSE_VIDEO, SHOW_VIDEO, NONE
    }
}
