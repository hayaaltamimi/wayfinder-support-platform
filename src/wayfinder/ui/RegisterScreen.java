package wayfinder.ui;

import wayfinder.service.AuthService;
import wayfinder.ui.components.UIComponents;
import wayfinder.util.Theme;

import javax.swing.*;
import java.awt.*;

public class RegisterScreen extends JPanel {
    private final AuthService authService = new AuthService();
    private final Runnable onSuccess;
    private final Runnable onBack;

    private JTextField nameField, usernameField, emailField;
    private JPasswordField passwordField, confirmField;
    private JComboBox<String> locationCombo;
    private JLabel errorLabel;

    public RegisterScreen(Runnable onSuccess, Runnable onBack) {
        this.onSuccess = onSuccess;
        this.onBack    = onBack;
        setBackground(Theme.BG_MAIN);
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel outer = new JPanel();
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS));
        outer.setOpaque(false);

        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        logoRow.setOpaque(false);
        JPanel logoCircle = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.PRIMARY);
                g2.fillOval(0, 0, 38, 38);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
                FontMetrics fm = g2.getFontMetrics();
                String t = "W";
                g2.drawString(t, (38 - fm.stringWidth(t)) / 2, (38 + fm.getAscent()) / 2 - 2);
                g2.dispose();
            }
        };
        logoCircle.setPreferredSize(new Dimension(38, 38));
        logoCircle.setOpaque(false);
        JLabel logoText = new JLabel("WayFinder");
        logoText.setFont(Theme.FONT_LOGO);
        logoText.setForeground(Theme.PRIMARY);
        logoRow.add(logoCircle); logoRow.add(logoText);
        logoRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel card = UIComponents.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.setPreferredSize(new Dimension(420, 10));

        JLabel title = UIComponents.headingLabel("Create Account");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = UIComponents.secondaryLabel("Join the WayFinder community");
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameField     = UIComponents.styledField();
        usernameField = UIComponents.styledField();
        emailField    = UIComponents.styledField();
        passwordField = UIComponents.styledPasswordField();
        confirmField  = UIComponents.styledPasswordField();

        String[] regions = {"Riyadh", "Jeddah", "Dammam", "Mecca", "Medina", "Khobar", "Other"};
        locationCombo = UIComponents.styledCombo(regions);
        locationCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        errorLabel = new JLabel(" ");
        errorLabel.setFont(Theme.FONT_SMALL);
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton createBtn = UIComponents.primaryButton("Create Account");
        createBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        createBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        createBtn.addActionListener(e -> doRegister());

        JButton backBtn = new JButton("← Back to Sign in");
        backBtn.setFont(Theme.FONT_SMALL);
        backBtn.setForeground(Theme.PRIMARY);
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backBtn.addActionListener(e -> onBack.run());

        card.add(title); card.add(Box.createVerticalStrut(2));
        card.add(sub);   card.add(Box.createVerticalStrut(18));
        card.add(UIComponents.formRow("Full Name",       nameField));     card.add(Box.createVerticalStrut(10));
        card.add(UIComponents.formRow("Username",        usernameField)); card.add(Box.createVerticalStrut(10));
        card.add(UIComponents.formRow("Email Address",   emailField));    card.add(Box.createVerticalStrut(10));
        card.add(UIComponents.formRow("Password",        passwordField)); card.add(Box.createVerticalStrut(10));
        card.add(UIComponents.formRow("Confirm Password",confirmField));  card.add(Box.createVerticalStrut(10));
        card.add(UIComponents.formRow("Region / City",   locationCombo)); card.add(Box.createVerticalStrut(10));
        card.add(errorLabel); card.add(Box.createVerticalStrut(8));
        card.add(createBtn);  card.add(Box.createVerticalStrut(10));
        card.add(backBtn);

        JScrollPane scroll = new JScrollPane(card);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setPreferredSize(new Dimension(440, 560));

        outer.add(logoRow); outer.add(Box.createVerticalStrut(18)); outer.add(scroll);
        add(outer);
    }

    private void doRegister() {
        String name    = nameField.getText().trim();
        String user    = usernameField.getText().trim();
        String email   = emailField.getText().trim();
        String pass    = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());
        String loc     = (String) locationCombo.getSelectedItem();

        if (!pass.equals(confirm)) { errorLabel.setText("Passwords do not match."); return; }

        AuthService.RegisterResult r = authService.register(user, email, pass, name, loc);
        if (r.success()) {
            UIComponents.showInfo(this, "Account Created", r.message() + "\nYou can now log in.");
            onSuccess.run();
        } else {
            errorLabel.setText(r.message());
        }
    }
}
