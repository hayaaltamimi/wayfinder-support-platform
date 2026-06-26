package wayfinder.ui.user;

import wayfinder.model.User;
import wayfinder.service.SessionManager;
import wayfinder.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class UserMainWindow extends JPanel {
    private final Runnable onLogout;
    private JPanel contentArea;
    private JButton activeBtn;

    private JButton btnHome, btnSearch, btnSubmit, btnResources, btnAI, btnProfile;

    private static final Font NAV_FONT        = new Font("Segoe UI", Font.PLAIN,  14);
    private static final Font NAV_FONT_ACTIVE  = new Font("Segoe UI", Font.BOLD,   14);

    public UserMainWindow(Runnable onLogout) {
        this.onLogout = onLogout;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_MAIN);
        add(buildSidebar(), BorderLayout.WEST);
        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(Theme.BG_MAIN);
        add(contentArea, BorderLayout.CENTER);
        showHome();
    }
    private JPanel buildSidebar() {
        JPanel bar = new JPanel();
        bar.setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 0));
        bar.setBackground(Theme.BG_SIDEBAR);
        bar.setLayout(new BoxLayout(bar, BoxLayout.Y_AXIS));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JPanel logoStrip = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 14)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.PRIMARY_DARK);
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        logoStrip.setOpaque(false);
        logoStrip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JPanel circle = avatarCircle("W", Theme.PRIMARY_LIGHT, 34);
        JLabel txt = new JLabel("WayFinder");
        txt.setFont(new Font("Segoe UI", Font.BOLD, 18));
        txt.setForeground(Color.WHITE);
        logoStrip.add(circle); logoStrip.add(txt);
        bar.add(logoStrip);

        User user = SessionManager.getInstance().getCurrentUser();
        JPanel greetRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        greetRow.setOpaque(false);
        greetRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JPanel userCircle = avatarCircle(initials(user.getName()), new Color(0x52B788), 30);
        JPanel greetText = new JPanel();
        greetText.setLayout(new BoxLayout(greetText, BoxLayout.Y_AXIS));
        greetText.setOpaque(false);
        JLabel nameLbl = new JLabel(firstName(user.getName()));
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nameLbl.setForeground(Color.WHITE);
        JLabel roleLbl = new JLabel("Community Member");
        roleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        roleLbl.setForeground(new Color(0x86EFAC));
        greetText.add(nameLbl); greetText.add(roleLbl);
        greetRow.add(userCircle); greetRow.add(greetText);
        bar.add(greetRow);

        bar.add(divider()); bar.add(Box.createVerticalStrut(8));

        bar.add(sectionLabel("MAIN"));
        bar.add(Box.createVerticalStrut(2));

        btnHome = navBtn("home",    "Home",         () -> showHome());
        btnSearch= navBtn("search", "Search",        () -> showSearch());
        bar.add(btnHome);
        bar.add(btnSearch);

        bar.add(Box.createVerticalStrut(8));
        bar.add(divider());
        bar.add(Box.createVerticalStrut(8));

        bar.add(sectionLabel("COMMUNITY"));
        bar.add(Box.createVerticalStrut(2));

        btnSubmit    = navBtn("submit",    "Share Experience",  () -> showSubmit());
        btnResources = navBtn("resources", "Explore Resources", () -> showResources());
        btnAI        = navBtn("ai",        "AI Support",        () -> showAI());
        bar.add(btnSubmit);
        bar.add(btnResources);
        bar.add(btnAI);

        bar.add(Box.createVerticalStrut(8));
        bar.add(divider());
        bar.add(Box.createVerticalStrut(8));

        bar.add(sectionLabel("ACCOUNT"));
        bar.add(Box.createVerticalStrut(2));

        btnProfile = navBtn("profile", "My Profile", () -> showProfile());
        bar.add(btnProfile);

        bar.add(Box.createVerticalGlue());
        bar.add(divider());
        bar.add(Box.createVerticalStrut(6));
        bar.add(signOutBtn());

        setActive(btnHome);
        return bar;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel("  " + text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(new Color(0x6EE7B7));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel divider() {
        JPanel d = new JPanel();
        d.setBackground(new Color(0x2D6A4F));
        d.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        d.setOpaque(true);
        return d;
    }

    private JButton navBtn(String iconKey, String label, Runnable action) {
        JButton btn = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = (this == activeBtn);
                if (active) {
                    g2.setColor(new Color(0xFF, 0xFF, 0xFF, 22));
                    g2.fillRoundRect(8, 4, getWidth()-16, getHeight()-8, 8, 8);
                    g2.setColor(new Color(0x6EE7B7));
                    g2.fillRoundRect(0, 10, 3, getHeight()-20, 3, 3);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(0xFF, 0xFF, 0xFF, 10));
                    g2.fillRoundRect(8, 4, getWidth()-16, getHeight()-8, 8, 8);
                }
                int ix = 16, iy = (getHeight()-18)/2, is = 18;
                g2.setColor(active ? new Color(0xA7F3D0) : new Color(0x6EE7B7));
                g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                drawNavIcon(g2, iconKey, ix, iy, is);
                g2.setColor(active ? Color.WHITE : new Color(0xD1FAE5));
                g2.setFont(active ? NAV_FONT_ACTIVE : NAV_FONT);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, ix+is+12, (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 44));
        btn.addActionListener(e -> { setActive(btn); action.run(); });
        return btn;
    }

    private void drawNavIcon(Graphics2D g, String key, int x, int y, int s) {
        switch (key) {
            case "home" -> {
                int[] px = {x+s/2, x+1, x+2, x+s-2, x+s-1};
                int[] py = {y, y+s/2+1, y+s/2+1, y+s/2+1, y+s/2+1};
                g.drawPolyline(px, py, 5);
                g.drawRect(x+3, y+s/2, s-6, s/2-1);
                g.drawRect(x+s/2-2, y+s/2+4, 5, s/2-5);
            }
            case "search" -> {
                int r = s*5/12;
                g.drawOval(x, y+1, r*2, r*2);
                g.drawLine(x+r*2-2, y+r*2, x+s, y+s);
            }
            case "submit" -> {
                // Pencil
                g.drawLine(x+3, y+s-3, x+s-5, y+3);
                g.drawLine(x+6, y+s-3, x+s-2, y+3);
                g.drawLine(x, y+s, x+4, y+s-2);
                g.fillOval(x+s-6, y+1, 5, 5);
            }
            case "resources" -> {
                // Location pin
                g.drawOval(x+s/2-4, y, 8, 8);
                g.drawLine(x+s/2-4, y+5, x+s/2, y+s-1);
                g.drawLine(x+s/2+4, y+5, x+s/2, y+s-1);
            }
            case "ai" -> {
                g.drawRoundRect(x+2, y+3, s-4, s-5, 4, 4);
                g.drawLine(x+s/2, y, x+s/2, y+3);
                g.fillOval(x+5, y+7, 3, 3);
                g.fillOval(x+s-8, y+7, 3, 3);
                g.drawRoundRect(x+4, y+s-7, s-8, 4, 3, 3);
            }
            case "profile" -> {
                g.drawOval(x+s/2-4, y, 8, 8);
                g.drawArc(x+2, y+9, s-4, s-9, 0, 180);
            }
        }
    }

    private void setActive(JButton btn) { activeBtn = btn; repaint(); }

    private JButton signOutBtn() {
        JButton btn = new JButton("  Sign Out");
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(new Color(0xFCA5A5));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.addActionListener(e -> { SessionManager.getInstance().logout(); onLogout.run(); });
        return btn;
    }

    private JPanel avatarCircle(String text, Color bg, int size) {
        JPanel c = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg); g2.fillOval(0, 0, size, size);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, size/2-1));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text, (size-fm.stringWidth(text))/2, (size+fm.getAscent())/2-2);
                g2.dispose();
            }
        };
        c.setPreferredSize(new Dimension(size, size));
        c.setOpaque(false);
        return c;
    }

    private void show(JPanel panel) {
        contentArea.removeAll();
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    public void showHome() {
        setActive(btnHome);
        show(new UserHomePanel(
            () -> { setActive(btnSearch);    show(new SearchPanel()); },
            () -> { setActive(btnSubmit);    show(new SubmitExperiencePanel()); },
            () -> { setActive(btnResources); show(new ResourcesPanel()); },
            () -> { setActive(btnProfile);   show(new UserProfilePanel(onLogout)); }
        ));
    }
    public void showSearch()    { show(new SearchPanel()); }
    public void showSubmit()    { show(new SubmitExperiencePanel()); }
    public void showResources() { show(new ResourcesPanel()); }
    public void showAI()        { show(new AiSupportPanel()); }
    public void showProfile()   { show(new UserProfilePanel(onLogout)); }

    private String firstName(String name) {
        if (name == null || name.isBlank()) return "there";
        return name.split(" ")[0];
    }
    private String initials(String name) {
        if (name == null || name.isBlank()) return "?";
        String[] p = name.split(" ");
        return p.length == 1 ? p[0].substring(0,1).toUpperCase()
                             : (p[0].substring(0,1)+p[p.length-1].substring(0,1)).toUpperCase();
    }
}
