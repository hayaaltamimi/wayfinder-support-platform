package wayfinder.ui.admin;

import wayfinder.data.Database;
import wayfinder.model.User;
import wayfinder.service.SessionManager;
import wayfinder.ui.components.UIComponents;
import wayfinder.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AdminDashboardPanel extends JPanel {
    private final Database db = Database.getInstance();
    private final AdminMainWindow nav;

    public AdminDashboardPanel(AdminMainWindow nav) {
        this.nav = nav;
        setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        buildUI();
    }

    private void buildUI() {
        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setOpaque(false);

        User admin = SessionManager.getInstance().getCurrentUser();

        JLabel greeting = new JLabel("Welcome back, " + admin.getName() + " 👋");
        greeting.setFont(Theme.FONT_TITLE);
        greeting.setForeground(Theme.TEXT_PRIMARY);
        greeting.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = UIComponents.secondaryLabel("Here's an overview of your platform activity.");
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        main.add(greeting); main.add(Box.createVerticalStrut(4));
        main.add(sub);      main.add(Box.createVerticalStrut(24));

        int pending   = db.countPendingExperiences();
        int flagged   = db.countFlaggedQuestions();
        int published = db.countPublishedExperiences();

        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        stats.add(statCard("⏳ Pending", pending, Theme.WARNING,
            pending > 0 ? "Awaiting review" : "All caught up!", nav::showPendingContent));
        stats.add(statCard("🚩 Flagged AI", flagged, Theme.DANGER,
            "AI answers to review", nav::showFlaggedAI));
        stats.add(statCard("✅ Published", published, Theme.SUCCESS,
            "Live on platform", nav::showPublished));

        main.add(stats);
        main.add(Box.createVerticalStrut(28));
        JLabel actionTitle = UIComponents.headingLabel("Content Review Queue");
        actionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        main.add(actionTitle);
        main.add(Box.createVerticalStrut(10));

        JPanel actionCard = UIComponents.card();
        actionCard.setLayout(new BorderLayout(16, 0));
        actionCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionCard.setMaximumSize(new Dimension(560, 90));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        if (pending == 0) {
            JLabel ok = UIComponents.subheadLabel("✅ No pending submissions");
            ok.setForeground(Theme.SUCCESS);
            ok.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel okSub = UIComponents.secondaryLabel("All submissions have been reviewed.");
            okSub.setAlignmentX(Component.LEFT_ALIGNMENT);
            infoPanel.add(ok); infoPanel.add(Box.createVerticalStrut(3)); infoPanel.add(okSub);
        } else {
            JLabel cnt = new JLabel(pending + " experience" + (pending != 1 ? "s" : "") + " waiting");
            cnt.setFont(Theme.FONT_HEADING);
            cnt.setForeground(Theme.WARNING);
            cnt.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel cntSub = UIComponents.secondaryLabel("Review and approve or reject submissions.");
            cntSub.setAlignmentX(Component.LEFT_ALIGNMENT);
            infoPanel.add(cnt); infoPanel.add(Box.createVerticalStrut(3)); infoPanel.add(cntSub);
        }

        JButton reviewBtn = UIComponents.primaryButton("Review Now →");
        reviewBtn.addActionListener(e -> nav.showPendingContent());

        actionCard.add(infoPanel, BorderLayout.CENTER);
        actionCard.add(reviewBtn, BorderLayout.EAST);
        main.add(actionCard);

        add(main, BorderLayout.NORTH);
    }

    private JPanel statCard(String label, int value, Color color, String subText, Runnable onClick) {
        JPanel card = UIComponents.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel val = new JLabel(String.valueOf(value));
        val.setFont(new Font("Segoe UI", Font.BOLD, 34));
        val.setForeground(color);
        val.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = UIComponents.subheadLabel(label);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = UIComponents.secondaryLabel(subText);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(val); card.add(Box.createVerticalStrut(2));
        card.add(lbl); card.add(Box.createVerticalStrut(2)); card.add(sub);

        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { onClick.run(); }
            @Override public void mouseEntered(MouseEvent e) { card.setBackground(new Color(0xF0FDF4)); card.repaint(); }
            @Override public void mouseExited(MouseEvent e)  { card.setBackground(Theme.BG_CARD); card.repaint(); }
        });
        return card;
    }
}
