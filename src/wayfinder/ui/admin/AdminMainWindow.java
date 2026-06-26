package wayfinder.ui.admin;

import wayfinder.data.Database;
import wayfinder.service.SessionManager;
import wayfinder.ui.components.UIComponents;
import wayfinder.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AdminMainWindow extends JPanel {
    private final Runnable onLogout;
    private JPanel contentArea;
    private JButton activeBtn;

    private static final Font NAV_FONT        = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font NAV_FONT_ACTIVE  = new Font("Segoe UI", Font.BOLD,  14);

    public AdminMainWindow(Runnable onLogout) {
        this.onLogout = onLogout;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_MAIN);
        add(buildSidebar(), BorderLayout.WEST);
        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(Theme.BG_MAIN);
        add(contentArea, BorderLayout.CENTER);
        showDashboard();
    }

    private JPanel buildSidebar() {
        JPanel bar = new JPanel();
        bar.setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 0));
        bar.setBackground(new Color(0x0F2D1F));  
        bar.setLayout(new BoxLayout(bar, BoxLayout.Y_AXIS));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JPanel logoStrip = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 14)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(0x0A1F15));
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        logoStrip.setOpaque(false);
        logoStrip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JPanel circle = avatarCircle("W", Theme.PRIMARY_LIGHT, 34);
        JPanel logoText = new JPanel();
        logoText.setLayout(new BoxLayout(logoText, BoxLayout.Y_AXIS));
        logoText.setOpaque(false);
        JLabel logoLbl = new JLabel("WayFinder");
        logoLbl.setFont(new Font("Segoe UI", Font.BOLD, 17));
        logoLbl.setForeground(Color.WHITE);
        JLabel adminBadge = new JLabel("Admin Portal") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xD97706));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                super.paintComponent(g); g2.dispose();
            }
        };
        adminBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        adminBadge.setForeground(Color.WHITE);
        adminBadge.setOpaque(false);
        adminBadge.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        logoText.add(logoLbl); logoText.add(adminBadge);
        logoStrip.add(circle); logoStrip.add(logoText);
        bar.add(logoStrip);

        // ── Admin info ────────────────────────────────────────────────────────────
        Database db = Database.getInstance();
        int pending = db.countPendingExperiences();
        JPanel infoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        infoRow.setOpaque(false);
        infoRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JPanel adminCircle = avatarCircle("A", new Color(0xD97706), 30);
        JPanel infoText = new JPanel();
        infoText.setLayout(new BoxLayout(infoText, BoxLayout.Y_AXIS));
        infoText.setOpaque(false);
        JLabel adminName = new JLabel("Administrator");
        adminName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        adminName.setForeground(Color.WHITE);
        JLabel pendingInfo = new JLabel(pending > 0 ? pending + " pending review" : "All caught up");
        pendingInfo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        pendingInfo.setForeground(pending > 0 ? new Color(0xFCD34D) : new Color(0x6EE7B7));
        infoText.add(adminName); infoText.add(pendingInfo);
        infoRow.add(adminCircle); infoRow.add(infoText);
        bar.add(infoRow);

        // ── Divider ───────────────────────────────────────────────────────────────
        JPanel div = new JPanel(); div.setBackground(new Color(0x1B4332));
        div.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1)); div.setOpaque(true);
        bar.add(div); bar.add(Box.createVerticalStrut(8));

        JLabel navLabel = new JLabel("  MANAGEMENT");
        navLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        navLabel.setForeground(new Color(0x6EE7B7));
        bar.add(navLabel); bar.add(Box.createVerticalStrut(4));

        // ── Nav items ─────────────────────────────────────────────────────────────
        JButton dash    = navBtn("dash",    "Dashboard",            this::showDashboard);
        JButton pending2= navBtn("pending", "Pending Content",      this::showPendingContent);
        JButton flagged = navBtn("flag",    "Flagged AI Answers",   this::showFlaggedAI);
        JButton pub     = navBtn("pub",     "Published",            this::showPublished);

        setActive(dash);
        bar.add(dash); bar.add(pending2); bar.add(flagged); bar.add(pub);
        bar.add(Box.createVerticalGlue());

        JPanel div2 = new JPanel(); div2.setBackground(new Color(0x1B4332));
        div2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1)); div2.setOpaque(true);
        bar.add(div2); bar.add(Box.createVerticalStrut(6));

        JButton signOut = signOutBtn();
        bar.add(signOut);
        return bar;
    }

    private JButton navBtn(String iconKey, String label, Runnable action) {
        JButton btn = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = (this == activeBtn);
                if (active) {
                    g2.setColor(new Color(0xFF,0xFF,0xFF,18));
                    g2.fillRoundRect(8, 4, getWidth()-16, getHeight()-8, 8, 8);
                    g2.setColor(new Color(0xFCD34D));
                    g2.fillRoundRect(0, 10, 3, getHeight()-20, 3, 3);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(0xFF,0xFF,0xFF,8));
                    g2.fillRoundRect(8, 4, getWidth()-16, getHeight()-8, 8, 8);
                }
                int ix = 16, iy = (getHeight()-18)/2, is = 18;
                g2.setColor(active ? new Color(0xFCD34D) : new Color(0x6EE7B7));
                g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                drawAdminIcon(g2, iconKey, ix, iy, is);
                g2.setColor(active ? Color.WHITE : new Color(0xD1FAE5));
                g2.setFont(active ? NAV_FONT_ACTIVE : NAV_FONT);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, ix+is+12, (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 46));
        btn.addActionListener(e -> { setActive(btn); action.run(); });
        return btn;
    }

    private void drawAdminIcon(Graphics2D g, String key, int x, int y, int s) {
        switch (key) {
            case "dash" -> {
                g.drawRect(x, y, s/2-1, s/2-1);
                g.drawRect(x+s/2+1, y, s/2-1, s/2-1);
                g.drawRect(x, y+s/2+1, s/2-1, s/2-1);
                g.drawRect(x+s/2+1, y+s/2+1, s/2-1, s/2-1);
            }
            case "pending" -> {
                g.drawRoundRect(x+1, y, s-2, s, 3, 3);
                g.drawLine(x+4, y+4, x+s-4, y+4);
                g.drawLine(x+4, y+8, x+s-4, y+8);
                g.drawLine(x+4, y+12, x+s/2, y+12);
            }
            case "flag" -> {
                g.drawLine(x+3, y, x+3, y+s);
                int[] px = {x+3, x+s-1, x+s/2+3, x+3};
                int[] py = {y,   y+4,   y+8,      y+8};
                g.drawPolyline(px, py, 4);
            }
            case "pub" -> {
                g.drawOval(x+2, y+2, s-4, s-4);
                g.drawLine(x+s/2, y+6, x+s/2, y+s/2);
                g.drawLine(x+s/2, y+s/2, x+s/2+3, y+s/2+3);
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
        contentArea.revalidate(); contentArea.repaint();
    }

    public void showDashboard()      { show(new AdminDashboardPanel(this)); }
    public void showPendingContent() { show(new AdminPendingPanel(this)); }
    public void showFlaggedAI()      { show(new AdminFlaggedAIPanel()); }
    public void showPublished()      { show(new AdminPublishedPanel(this)); }
}
