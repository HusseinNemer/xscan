package pationt_forms;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;
import raven.swing.blur.BlurChild;
import raven.swing.blur.style.*;
import swing.TextField;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import raven.alerts.MessageAlerts;
import raven.forms.Appointment;
import raven.forms.Login;
import raven.popup.component.PopupCallbackAction;
import raven.popup.component.PopupController;
import raven.toast.Notifications;

public class ECHO extends JPanel {

    private TextField txtDate, txtNotes;  
    private JButton[] timeSlots;
    private JButton submitBtn;
    private JPanel confirmationPanel;
    private JLabel confirmationLabel;
    
    private final List<Appointment> scheduledAppointments = new ArrayList<>();
    private String selectedTimeSlot = null;

    public ECHO() {
        init();
    }

    private void init() {
        setOpaque(false);
        setLayout(new MigLayout("wrap, fill", "[fill]", "[top]"));

        BlurChild blurPanel = createBlur();
        blurPanel.setLayout(new MigLayout("wrap, fillx, insets 30 30 30 30", "[fill]", "[]10[]"));

        JLabel lblTitle = new JLabel("Schedule ECHO");
        lblTitle.setFont(lblTitle.getFont().deriveFont(Font.BOLD, 22f));
        lblTitle.setForeground(new Color(50, 50, 50));

        JLabel lblSubtitle = new JLabel("Book your appointment");
        lblSubtitle.setForeground(new Color(50, 50, 50));
        
        JLabel info = new JLabel("ECHO is the ray of rayes l 3am 5abes bel katebe ya kbyr");
        lblSubtitle.setForeground(new Color(50, 50, 50));
        
        
        

        
        txtDate = createTextField("Select a date");
        txtDate.setEditable(false);
        
        
        
        
        
        
        
        
        

        JButton calendarBtn = new JButton("");
        calendarBtn.setFocusable(false);
        
        
        
        calendarBtn.putClientProperty(FlatClientProperties.STYLE,
            "[light]background:darken(@background,10%);" +
            "[dark]background:lighten(@background,10%);" +
            "margin:2,4,2,4;borderWidth:0;focusWidth:0;innerFocusWidth:0");
        calendarBtn.addActionListener(e -> showCalendarPopup());

        JPanel datePanel = new JPanel(new BorderLayout(5, 0));
        datePanel.setOpaque(false);
        datePanel.add(txtDate, BorderLayout.CENTER);
        datePanel.add(calendarBtn, BorderLayout.EAST);

        txtNotes = createTextField("Special notes (optional)");

        String[] times = {
            "08:00 AM", "09:00 AM", "10:00 AM",
            "11:00 AM", "01:00 PM", "02:00 PM",
            "03:00 PM", "04:00 PM", "05:00 PM"
        };

        JPanel timeSlotsPanel = new JPanel(new MigLayout("wrap 3, gap 10", "[fill]", ""));
        timeSlotsPanel.setOpaque(false);

        timeSlots = new JButton[times.length];
        
        
        for (int i = 0; i < times.length; i++) {
            JButton btn = new JButton(times[i]);
            int index = i;
            
            
            styleTimeSlotButton(btn, false);
            btn.addActionListener(e -> {
                selectedTimeSlot = times[index];
                for (int j = 0; j < timeSlots.length; j++) {
                    styleTimeSlotButton(timeSlots[j], j == index);
                }
            });
            timeSlots[i] = btn;
            timeSlotsPanel.add(btn);
        }

        submitBtn = new JButton("Confirm Appointment");
        submitBtn.putClientProperty(FlatClientProperties.STYLE,
            "background:$Component.accentColor;arc:999;font:bold;focusWidth:0;margin 15 0 0 0;");
        submitBtn.addActionListener(e -> onSubmit());

        confirmationLabel = new JLabel("", SwingConstants.CENTER);
        confirmationPanel = new JPanel(new BorderLayout());
        confirmationPanel.setOpaque(false);
        confirmationPanel.setVisible(false);
        confirmationPanel.add(confirmationLabel, BorderLayout.CENTER);

        blurPanel.add(lblTitle);
        blurPanel.add(lblSubtitle, "gapbottom 20");

        

        blurPanel.add(new JLabel("Select Date"));
        blurPanel.add(datePanel, "h 30!");

        blurPanel.add(new JLabel("Available Time Slots"));
        blurPanel.add(timeSlotsPanel);

        blurPanel.add(new JLabel("Special Notes (Optional)"));
        blurPanel.add(txtNotes, "h 30!"); 

        blurPanel.add(submitBtn, "span, growx");
        blurPanel.add(confirmationPanel, "span, growx, gap 20 0 0 0");

        add(blurPanel);
    }

//    private void onSubmit() {
//    String date = txtDate.getText().trim();
//    String notes = txtNotes.getText().trim();
//
//    if (date.isEmpty() || selectedTimeSlot == null) {
//        MessageAlerts.getInstance().showMessage("Missing Data", "Please select a date and a time slot.", MessageAlerts.MessageType.WARNING, MessageAlerts.OK_OPTION, new PopupCallbackAction() {
//            @Override
//            public void action(PopupController pc, int i) {
//                if (i == MessageAlerts.OK_OPTION) {
//                    System.out.println("Click ok");
//                }
//            }
//        });
//        return;
//    }
//
//    try {
//        Connection conn = DriverManager.getConnection(raven.main.Db.URL, raven.main.Db.USER, raven.main.Db.PASSWORD);
//
//        String myname = Login.getuser();
//        String getUserIdSQL = "SELECT id FROM users WHERE username = ?";
//        PreparedStatement getUserStmt = conn.prepareStatement(getUserIdSQL);
//        getUserStmt.setString(1, myname);  
//        ResultSet rs = getUserStmt.executeQuery();
//
//        if (rs.next()) {
//            int patientId = rs.getInt("id");
//            int scanId = 3; 
//
//            String scheduledDateTimeStr = date + " " + selectedTimeSlot;
//            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm a");
//            SimpleDateFormat sqlFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//            String formattedDateTime = sqlFormat.format(inputFormat.parse(scheduledDateTimeStr));
//
//            int scanDay = Integer.parseInt(date.substring(8));
//            String scanMonth = date.substring(5, 7); 
//
//            String insertSQL = "INSERT INTO scheduled_scans (patient_id, scan_id, scheduled_time, scan_month, scan_day, patient_note) VALUES (?, ?, ?, ?, ?, ?)";
//            PreparedStatement stmt = conn.prepareStatement(insertSQL);
//            stmt.setInt(1, patientId);
//            stmt.setInt(2, scanId);
//            stmt.setString(3, formattedDateTime);
//            stmt.setString(4, scanMonth);
//            stmt.setInt(5, scanDay);
//            stmt.setString(6, notes);
//
//            stmt.executeUpdate();
//
//            confirmationLabel.setText("<html><center>Your ECO is scheduled for:<br><b>" +
//                formatDate(date) + "</b> at <b>" + selectedTimeSlot + "</b>");
//            confirmationPanel.setVisible(true);
//            Notifications.getInstance().show(Notifications.Type.SUCCESS, Notifications.Location.TOP_CENTER, "X-Ray scheduled successfully!");
//
//        } else {
//            JOptionPane.showMessageDialog(this, "Logged in user not found.");
//        }
//
//        conn.close();
//
//    } catch (Exception ex) {
//        ex.printStackTrace();
//        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
//    }
//}

    
    private void onSubmit() {
    String date = txtDate.getText().trim();
    String notes = txtNotes.getText().trim();

    if (date.isEmpty() || selectedTimeSlot == null) {
        MessageAlerts.getInstance().showMessage(
            "Missing Data",
            "Please select a date and a time slot.",
            MessageAlerts.MessageType.WARNING,
            MessageAlerts.OK_OPTION,
            (pc, i) -> {
                if (i == MessageAlerts.OK_OPTION) {
                    System.out.println("Click ok");
                }
            }
        );
        return;
    }

    try (Connection conn = DriverManager.getConnection(raven.main.Db.URL, raven.main.Db.USER, raven.main.Db.PASSWORD)) {

        String myname = Login.getuser();
        String getUserIdSQL = "SELECT id FROM users WHERE username = ?";
        PreparedStatement getUserStmt = conn.prepareStatement(getUserIdSQL);
        getUserStmt.setString(1, myname);
        ResultSet rs = getUserStmt.executeQuery();

        if (!rs.next()) {
            JOptionPane.showMessageDialog(this, "Logged in user not found.");
            return;
        }
        int patientId = rs.getInt("id");

        int scanId = 3;

        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");
        Date parsedTime = timeFormat.parse(selectedTimeSlot);

        java.sql.Date sqlDate = java.sql.Date.valueOf(date);
        java.sql.Time sqlTime = new java.sql.Time(parsedTime.getTime());

        String insertSQL = "INSERT INTO scheduled_scans (patient_id, scan_id, scan_date, scan_time, patient_note) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement stmt = conn.prepareStatement(insertSQL);
        stmt.setInt(1, patientId);
        stmt.setInt(2, scanId);
        stmt.setDate(3, sqlDate);
        stmt.setTime(4, sqlTime);
        stmt.setString(5, notes);

        stmt.executeUpdate();

        confirmationLabel.setText("<html><center>Your scan is scheduled for:<br><b>" +
            formatDate(date) + "</b> at <b>" + selectedTimeSlot + "</b>");
        confirmationPanel.setVisible(true);
        Notifications.getInstance().show(Notifications.Type.SUCCESS, Notifications.Location.TOP_CENTER, "Scan scheduled successfully!");

    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
    }
}

    
    
    
    
    
    private void showCalendarPopup() {
        JPopupMenu popup = new JPopupMenu();
        popup.setOpaque(false);
        popup.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        popup.setBackground(new Color(240, 240, 240));

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JPanel calendarPanel = new JPanel(new GridLayout(0, 7, 4, 4));
        calendarPanel.setBackground(Color.WHITE);
        calendarPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Calendar cal = Calendar.getInstance();
        int currentMonth = cal.get(Calendar.MONTH);
        int currentYear = cal.get(Calendar.YEAR);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(70, 130, 180));
        header.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        JButton prev = new JButton("←");
        JButton next = new JButton("→");
        JLabel monthYear = new JLabel(new SimpleDateFormat("MMMM yyyy").format(cal.getTime()), SwingConstants.CENTER);
        monthYear.setForeground(Color.WHITE);
        monthYear.setFont(monthYear.getFont().deriveFont(Font.BOLD));

        prev.setForeground(Color.WHITE);
        prev.setBackground(new Color(70, 130, 180));
        prev.setBorder(BorderFactory.createEmptyBorder());
        next.setForeground(Color.WHITE);
        next.setBackground(new Color(70, 130, 180));
        next.setBorder(BorderFactory.createEmptyBorder());

        prev.addActionListener(e -> {
            cal.add(Calendar.MONTH, -1);
            updateCalendar(calendarPanel, cal, currentMonth, currentYear);
            monthYear.setText(new SimpleDateFormat("MMMM yyyy").format(cal.getTime()));
        });
        next.addActionListener(e -> {
            cal.add(Calendar.MONTH, 1);
            updateCalendar(calendarPanel, cal, currentMonth, currentYear);
            monthYear.setText(new SimpleDateFormat("MMMM yyyy").format(cal.getTime()));
        });

        header.add(prev, BorderLayout.WEST);
        header.add(monthYear, BorderLayout.CENTER);
        header.add(next, BorderLayout.EAST);

        updateCalendar(calendarPanel, cal, currentMonth, currentYear);

        panel.add(header, BorderLayout.NORTH);
        panel.add(calendarPanel, BorderLayout.CENTER);
        popup.add(panel);

        popup.show(txtDate, txtDate.getWidth(), 0);
    }

    private void updateCalendar(JPanel calendarPanel, Calendar cal, int originalMonth, int originalYear) {
        calendarPanel.removeAll();
        
        // day headers b7aded l day lbade bel 2asme2
        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String day : days) {
            JLabel label = new JLabel(day, SwingConstants.CENTER);
            label.setForeground(new Color(70, 130, 180));
            calendarPanel.add(label);
        }

        cal.set(Calendar.DAY_OF_MONTH, 1);
        int firstDay = cal.get(Calendar.DAY_OF_WEEK) - 1;
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        for (int i = 0; i < firstDay; i++) {
            calendarPanel.add(new JLabel(""));
        }

        for (int i = 1; i <= daysInMonth; i++) {
            final int dayIndex = i;
            JButton day = new JButton(String.valueOf(dayIndex));
            day.setFocusPainted(false);
            day.setBackground(Color.WHITE);
            day.setOpaque(true);
            day.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            
            Calendar today = Calendar.getInstance();
            if (cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                i == today.get(Calendar.DAY_OF_MONTH)) {
                day.setBackground(new Color(220, 240, 255));
                day.setBorder(BorderFactory.createLineBorder(new Color(100, 149, 237)));
            }
            
            day.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseEntered(MouseEvent e) {
            if (cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                dayIndex == today.get(Calendar.DAY_OF_MONTH)) {
                day.setBackground(new Color(220, 240, 255));
            } else {
                day.setBackground(new Color(230, 240, 255));
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            if (cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                dayIndex == today.get(Calendar.DAY_OF_MONTH)) {
                day.setBackground(new Color(220, 240, 255));
            } else {
                day.setBackground(Color.WHITE);
            }
        }
    });

            
            int dayFinal = i;
            day.addActionListener(ae -> {
                Calendar selected = Calendar.getInstance();
                selected.set(Calendar.YEAR, cal.get(Calendar.YEAR));
                selected.set(Calendar.MONTH, cal.get(Calendar.MONTH));
                selected.set(Calendar.DAY_OF_MONTH, dayFinal);
                txtDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(selected.getTime()));
                ((JPopupMenu) SwingUtilities.getAncestorOfClass(JPopupMenu.class, day)).setVisible(false);
            });
            calendarPanel.add(day);
        }
        
        calendarPanel.revalidate();
        calendarPanel.repaint();
    }

    private String formatDate(String rawDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date date = sdf.parse(rawDate);
            return new SimpleDateFormat("EEEE, MMMM d, yyyy").format(date);
        } catch (Exception ex) {
            return rawDate;
        }
    }

    private void styleTimeSlotButton(JButton btn, boolean selected) {
        if (selected) {
            btn.putClientProperty(FlatClientProperties.STYLE,
                "background:#3b82f6;foreground:white;borderWidth:1;margin:2;arc:999;font:bold");
        } else {
            btn.putClientProperty(FlatClientProperties.STYLE,
                "borderColor:gray;borderWidth:1;margin:2;arc:999;foreground:default;background:default;font:plain");
        }
    }

    private TextField createTextField(String placeholder) {
        TextField txt = new TextField();
        txt.setHint(placeholder);
        txt.putClientProperty(FlatClientProperties.STYLE, "focusWidth:1;innerFocusWidth:0;margin:5");
        return txt;
    }

    private BlurChild createBlur() {
        return new BlurChild(new Style()
            .setBlur(10)
            .setBorder(new StyleBorder(10)
                .setBorderWidth(0.8f)
                .setOpacity(0.1f)
                .setBorderColor(new GradientColor(
                    new Color(150, 150, 150),
                    new Color(200, 200, 200),
                    new Point2D.Float(0, 0),
                    new Point2D.Float(1f, 0)))
            )
            .setOverlay(new StyleOverlay(new Color(255, 255, 255), 0.08f)));
    }
}