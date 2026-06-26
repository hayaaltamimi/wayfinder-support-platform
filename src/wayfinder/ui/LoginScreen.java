package wayfinder.ui;

import wayfinder.model.User;
import wayfinder.service.AuthService;
import wayfinder.ui.components.UIComponents;
import wayfinder.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginScreen extends JPanel {
    private final AuthService authService = new AuthService();
    private final Runnable onLoginSuccess, onRegister;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel errorLabel;

    public LoginScreen(Runnable onLoginSuccess, Runnable onRegister) {
        this.onLoginSuccess = onLoginSuccess;
        this.onRegister = onRegister;
        setBackground(new Color(0xF0F4F0));
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel outer = new JPanel(new GridLayout(1, 2, 0, 0));
        outer.setOpaque(false);
        outer.setPreferredSize(new Dimension(820, 520));

        JPanel brand = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.fillRect(getWidth()-20, 0, 20, getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(BorderFactory.createEmptyBorder(48, 36, 48, 36));

        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        logoRow.setOpaque(false);
        logoRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel wCircle = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x52B788)); g2.fillOval(0,0,42,42);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("W", (42-fm.stringWidth("W"))/2, (42+fm.getAscent())/2-2);
                g2.dispose();
            }
        };
        wCircle.setPreferredSize(new Dimension(42, 42)); wCircle.setOpaque(false);
        JLabel logoTxt = new JLabel("WayFinder");
        logoTxt.setFont(new Font("Segoe UI", Font.BOLD, 24));
        logoTxt.setForeground(Color.WHITE);
        logoRow.add(wCircle); logoRow.add(logoTxt);

        brand.add(logoRow);
        brand.add(Box.createVerticalStrut(28));

        JLabel tagline = new JLabel("<html><body style='width:200px;color:white;font-size:18px;font-weight:bold;line-height:1.4;'>For the ones who need guidance.</body></html>");
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(tagline);
        brand.add(Box.createVerticalStrut(16));

        JLabel tagSub = new JLabel("<html><body style='width:200px;color:#BBF7D0;font-size:13px;line-height:1.6;'>"
            + "A community platform where families and individuals share real experiences with medical conditions, "
            + "discover trusted resources, and find hope in shared journeys."
            + "</body></html>");
        tagSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.add(tagSub);
        brand.add(Box.createVerticalGlue());

        // Feature pills
        String[] features = {"🔍 Search Conditions", "💬 Read Experiences", "🤖 AI Support", "📍 Local Resources"};
        for (String f : features) {
            JPanel pill = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(new Color(0xFF,0xFF,0xFF,30));
                    g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20);
                    g2.dispose(); super.paintComponent(g);
                }
            };
            pill.setOpaque(false);
            pill.setBorder(BorderFactory.createEmptyBorder(5,12,5,12));
            pill.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel pl = new JLabel(f);
            pl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            pl.setForeground(Color.WHITE);
            pill.add(pl);
            brand.add(pill);
            brand.add(Box.createVerticalStrut(6));
        }

        JPanel form = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.fillRect(0, 0, 20, getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(48, 40, 40, 40));

        JLabel signInTitle = new JLabel("Sign in");
        signInTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        signInTitle.setForeground(Theme.TEXT_PRIMARY);
        signInTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel signInSub = new JLabel("Welcome back to WayFinder");
        signInSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        signInSub.setForeground(Theme.TEXT_SECONDARY);
        signInSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = UIComponents.styledField();
        usernameField.putClientProperty("JTextField.placeholderText", "Username or email");

        passwordField = UIComponents.styledPasswordField();
        passwordField.putClientProperty("JTextField.placeholderText", "Password");

        errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Demo accounts box
        JPanel demoBox = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xF0FDF4)); g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.setColor(new Color(0xD1FAE5)); g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
                g2.dispose(); super.paintComponent(g);
            }
        };
        demoBox.setOpaque(false);
        demoBox.setLayout(new BoxLayout(demoBox, BoxLayout.Y_AXIS));
        demoBox.setBorder(BorderFactory.createEmptyBorder(10,14,10,14));
        demoBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        demoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        JLabel demoTitle = new JLabel("Demo accounts");
        demoTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        demoTitle.setForeground(Theme.PRIMARY);
        JLabel demoUser = new JLabel("User: demo / demo123   •   Admin: admin / admin123");
        demoUser.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        demoUser.setForeground(Theme.TEXT_SECONDARY);
        demoBox.add(demoTitle); demoBox.add(Box.createVerticalStrut(3)); demoBox.add(demoUser);

        JButton signInBtn = UIComponents.primaryButton("Sign in");
        signInBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        signInBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        signInBtn.addActionListener(e -> doLogin());

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottomRow.setOpaque(false);
        bottomRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel noAccount = new JLabel("Don't have an account? ");
        noAccount.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        noAccount.setForeground(Theme.TEXT_SECONDARY);
        JButton registerBtn = new JButton("Create one →");
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        registerBtn.setForeground(Theme.PRIMARY);
        registerBtn.setBorderPainted(false); registerBtn.setContentAreaFilled(false);
        registerBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerBtn.addActionListener(e -> onRegister.run());
        bottomRow.add(noAccount); bottomRow.add(registerBtn);

        usernameField.addActionListener(e -> passwordField.requestFocus());
        passwordField.addActionListener(e -> doLogin());

        form.add(signInTitle); form.add(Box.createVerticalStrut(4));
        form.add(signInSub);   form.add(Box.createVerticalStrut(28));
        form.add(UIComponents.formRow("Username / Email", usernameField)); form.add(Box.createVerticalStrut(14));
        form.add(UIComponents.formRow("Password", passwordField));         form.add(Box.createVerticalStrut(6));
        form.add(errorLabel); form.add(Box.createVerticalStrut(16));
        form.add(signInBtn);  form.add(Box.createVerticalStrut(16));
        form.add(demoBox);    form.add(Box.createVerticalGlue());
        form.add(bottomRow);

        outer.add(brand); outer.add(form);
        add(outer);
    }

    private void doLogin() {
        String u = usernameField.getText().trim();
        String p = new String(passwordField.getPassword());
        if (u.isBlank() || p.isBlank()) { errorLabel.setText("Please enter your username and password."); return; }
        User user = authService.login(u, p);
        if (user == null) { errorLabel.setText("Incorrect username or password. Try again."); passwordField.setText(""); }
        else { errorLabel.setText(" "); onLoginSuccess.run(); }
    }
}
