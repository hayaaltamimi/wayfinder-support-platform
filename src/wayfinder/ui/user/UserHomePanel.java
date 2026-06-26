package wayfinder.ui.user;

import wayfinder.data.Database;
import wayfinder.model.User;
import wayfinder.service.SessionManager;
import wayfinder.ui.components.UIComponents;
import wayfinder.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class UserHomePanel extends JPanel {
    private final Runnable onSearch, onSubmit, onResources, onProfile;
    private final Database db = Database.getInstance();

    public UserHomePanel(Runnable onSearch, Runnable onSubmit, Runnable onResources, Runnable onProfile) {
        this.onSearch  = onSearch;
        this.onSubmit  = onSubmit;
        this.onResources = onResources;
        this.onProfile  = onProfile;
        setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(28, 32, 32, 32));

        User user = SessionManager.getInstance().getCurrentUser();

        JPanel banner = new JPanel(new BorderLayout());
        banner.setOpaque(false);
        banner.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel bannerInner = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
             
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        bannerInner.setOpaque(false);
        bannerInner.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel bannerText = new JPanel();
        bannerText.setLayout(new BoxLayout(bannerText, BoxLayout.Y_AXIS));
        bannerText.setOpaque(false);

        JLabel greeting = new JLabel("Welcome back, " + firstName(user.getName()) + " 👋");
        greeting.setFont(new Font("Segoe UI", Font.BOLD, 20));
        greeting.setForeground(Color.WHITE);
        greeting.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel greetSub = new JLabel("Find support, share experiences, and explore resources.");
        greetSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        greetSub.setForeground(new Color(0xBBF7D0));
        greetSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        bannerText.add(greeting);
        bannerText.add(Box.createVerticalStrut(4));
        bannerText.add(greetSub);
        bannerInner.add(bannerText, BorderLayout.CENTER);
        banner.add(bannerInner, BorderLayout.CENTER);

        content.add(banner);
        content.add(Box.createVerticalStrut(20));

        JPanel statsRow = new JPanel(new GridLayout(1, 3, 14, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        statsRow.add(statCard(
            "Medical Conditions",
            db.getAllConditions().size(),
            "Available to explore",
            Theme.PRIMARY, new Color(0xECFDF5)
        ));
        statsRow.add(statCard(
            "Community Experiences",
            db.countPublishedExperiences(),
            "Shared by members",
            Theme.SUCCESS, new Color(0xF0FDF4)
        ));
        statsRow.add(statCard(
            "Your Posts",
            db.getExperiencesByUser(user.getUserId()).size(),
            "Submitted by you",
            Theme.INFO, new Color(0xEFF6FF)
        ));

        content.add(statsRow);
        content.add(Box.createVerticalStrut(28));

        JLabel actTitle = new JLabel("Quick Actions");
        actTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        actTitle.setForeground(Theme.TEXT_PRIMARY);
        actTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(actTitle);
        content.add(Box.createVerticalStrut(12));
        JPanel grid = new JPanel(new GridLayout(2, 2, 14, 14));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        grid.add(actionCard("🔍", "Search a Condition",
            "Find info and experiences for any medical condition",
            Theme.PRIMARY, onSearch));
        grid.add(actionCard("✍", "Share an Experience",
            "Help others by sharing your journey and what helped",
            new Color(0x065F46), onSubmit));
        grid.add(actionCard("📍", "Explore Resources",
            "Browse recommended doctors, schools & support centers",
            new Color(0x1D4ED8), onResources));
        grid.add(actionCard("👤", "My Profile",
            "Manage your experiences and account settings",
            new Color(0x6D28D9), onProfile));

        content.add(grid);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel statCard(String title, int value, String sub, Color accent, Color bg) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 50));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout(8, 0));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // Left: number
        JLabel numLbl = new JLabel(String.valueOf(value));
        numLbl.setFont(new Font("Segoe UI", Font.BOLD, 36));
        numLbl.setForeground(accent);
        numLbl.setVerticalAlignment(SwingConstants.CENTER);

        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setOpaque(false);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLbl.setForeground(accent);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subLbl = new JLabel(sub);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subLbl.setForeground(Theme.TEXT_SECONDARY);
        subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        right.add(Box.createVerticalGlue());
        right.add(titleLbl);
        right.add(Box.createVerticalStrut(2));
        right.add(subLbl);
        right.add(Box.createVerticalGlue());

        card.add(numLbl, BorderLayout.WEST);
        card.add(right, BorderLayout.CENTER);
        return card;
    }

    private JPanel actionCard(String icon, String title, String desc, Color accent, Runnable action) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Theme.BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                // top strip
                g2.setColor(accent);
                g2.fillRect(0, 0, getWidth(), 3);
                g2.fillRoundRect(0, 0, getWidth(), 6, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setBackground(Theme.BG_CARD);
        card.setOpaque(false);
        card.setLayout(new BorderLayout(10, 0));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 14));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel iconCircle = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 18));
                g2.fillOval(0, 0, 40, 40);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconCircle.setPreferredSize(new Dimension(40, 40));
        iconCircle.setOpaque(false);
        iconCircle.setLayout(new GridBagLayout());
        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        iconCircle.add(iconLbl);

        // Text panel
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLbl.setForeground(accent);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLbl = new JLabel("<html><body style='width:170px'>" + desc + "</body></html>");
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLbl.setForeground(Theme.TEXT_SECONDARY);
        descLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(titleLbl);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(descLbl);

        card.add(iconCircle, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);

        // Arrow
        JLabel arrow = new JLabel("›");
        arrow.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        arrow.setForeground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 100));
        card.add(arrow, BorderLayout.EAST);

        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { action.run(); }
            @Override public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(
                    accent.getRed(), accent.getGreen(), accent.getBlue(), 8));
                card.repaint();
            }
            @Override public void mouseExited(MouseEvent e) {
                card.setBackground(Theme.BG_CARD);
                card.repaint();
            }
        });
        return card;
    }

    private String firstName(String name) {
        if (name == null || name.isBlank()) return "there";
        return name.split(" ")[0];
    }
}
