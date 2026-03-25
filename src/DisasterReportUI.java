import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DisasterReportUI extends JFrame {

    // Enhanced Vibrant Pastel Palette
    private final Color COLOR_BG      = new Color(232, 235, 255); // Richer Soft Lavender
    private final Color COLOR_CARD    = Color.WHITE;
    private final Color COLOR_PRIMARY = new Color(85, 95, 225);   // Vibrant Indigo
    private final Color COLOR_TEXT    = new Color(50, 50, 80);    // Deep Navy Grey
    private final Color COLOR_FIELD_BG = new Color(250, 251, 255); // Very light blue tint for fields
    
    // Buttons
    private final Color COLOR_SUBMIT_BG = new Color(193, 255, 193); // Pastel Mint
    private final Color COLOR_SUBMIT_FG = new Color(45, 110, 45);   // Dark Green
    private final Color COLOR_CLEAR_BG  = new Color(255, 204, 204); // Pastel Rose
    private final Color COLOR_CLEAR_FG  = new Color(150, 50, 50);   // Dark Red

    public DisasterReportUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}

        setTitle("Disaster Report Form | Emergency Portal");
        setSize(650, 780);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        getContentPane().setBackground(COLOR_BG);

        // 1. Main Wrapper
        JPanel mainWrapper = new JPanel(new BorderLayout());
        mainWrapper.setBackground(COLOR_BG);
        mainWrapper.setBorder(new EmptyBorder(40, 60, 40, 60));

        // 2. The Elegant Card
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(COLOR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 210, 230), 1, true),
            new EmptyBorder(35, 45, 35, 45)
        ));

        // --- HEADER SECTION ---
        JLabel title = new JLabel("Disaster Report Form");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32)); // Slightly larger
        title.setForeground(COLOR_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Submit incident details for immediate emergency dispatch");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(120, 130, 160)); // Tinted grey
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // --- FORM SECTION ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(COLOR_CARD);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0); 
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        // Styled Components
        JComboBox<String> disasterType = createStyledCombo(new String[]{"Flood", "Earthquake", "Fire", "Cyclone", "Landslide"});
        JTextField locationField = createStyledTextField("e.g. 123 Maple Street, NY");
        JComboBox<String> severityBox = createStyledCombo(new String[]{"Low Priority", "Medium Priority", "High Priority", "Critical Emergency"});
        
        // DATE FORMAT UPDATED TO: yyyy/mm/dd
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        JTextField dateField = createStyledTextField(dtf.format(LocalDateTime.now()));
        
        JTextArea descArea = new JTextArea(4, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        descArea.setBackground(COLOR_FIELD_BG);
        
        JScrollPane scrollPane = new JScrollPane(descArea);
        scrollPane.setBorder(new LineBorder(new Color(180, 190, 220))); // Colorful border

        // Add fields
        addFormField(formPanel, "DISASTER CATEGORY", disasterType, gbc, 0);
        addFormField(formPanel, "INCIDENT LOCATION", locationField, gbc, 1);
        addFormField(formPanel, "SEVERITY LEVEL", severityBox, gbc, 2);
        addFormField(formPanel, "DATE (YYYY/MM/DD)", dateField, gbc, 3);
        addFormField(formPanel, "SITUATION DESCRIPTION", scrollPane, gbc, 4);

        // --- BUTTON SECTION ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 25));
        btnPanel.setBackground(COLOR_CARD);

        JButton clearBtn = createStyledButton("Clear", COLOR_CLEAR_BG, COLOR_CLEAR_FG, false);
        JButton submitBtn = createStyledButton("SUBMIT REPORT", COLOR_SUBMIT_BG, COLOR_SUBMIT_FG, true);
        
        btnPanel.add(clearBtn);
        btnPanel.add(submitBtn);

        // --- ASSEMBLE ---
        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(subtitle);
        card.add(Box.createRigidArea(new Dimension(0, 35)));
        card.add(formPanel);
        card.add(btnPanel);

        mainWrapper.add(card, BorderLayout.CENTER);
        add(mainWrapper);

        // --- ACTIONS ---
        submitBtn.addActionListener(e -> {
            if(locationField.getText().isEmpty() || descArea.getText().isEmpty()) {
                showModernDialog("Missing Information", "Please fill in all fields.", JOptionPane.WARNING_MESSAGE);
            } else {
                showModernDialog("Submission Successful", "Emergency teams notified.\nDate: " + dateField.getText(), JOptionPane.INFORMATION_MESSAGE);
            }
        });

        clearBtn.addActionListener(e -> {
            locationField.setText("");
            descArea.setText("");
            disasterType.setSelectedIndex(0);
            dateField.setText(dtf.format(LocalDateTime.now()));
        });

        setVisible(true);
    }

    private void addFormField(JPanel panel, String labelText, JComponent field, GridBagConstraints gbc, int row) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12)); 
        label.setForeground(COLOR_PRIMARY); // More colorful labels
        
        gbc.gridy = row * 2;
        gbc.insets = new Insets(12, 0, 4, 0);
        panel.add(label, gbc);
        
        gbc.gridy = (row * 2) + 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(field, gbc);
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField tf = new JTextField(placeholder);
        tf.setPreferredSize(new Dimension(0, 42));
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tf.setBackground(COLOR_FIELD_BG);
        tf.setForeground(COLOR_TEXT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(180, 190, 220), 1), // Blue-ish border
            new EmptyBorder(5, 12, 5, 12)
        ));
        return tf;
    }

    private JComboBox<String> createStyledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setPreferredSize(new Dimension(0, 42));
        cb.setBackground(COLOR_FIELD_BG);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        return cb;
    }

    private JButton createStyledButton(String text, Color bg, Color fg, boolean isPrimary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, isPrimary ? 14 : 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        int paddingSide = isPrimary ? 45 : 30;
        btn.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(bg.darker(), 1),
            new EmptyBorder(12, paddingSide, 12, paddingSide)
        ));
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.brighter()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
        
        return btn;
    }

    private void showModernDialog(String title, String msg, int type) {
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        JOptionPane.showMessageDialog(this, msg, title, type);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DisasterReportUI::new);
    }
}