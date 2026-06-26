package wayfinder.ui.user;

import wayfinder.data.Database;
import wayfinder.model.*;
import wayfinder.service.SessionManager;
import wayfinder.ui.components.UIComponents;
import wayfinder.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class UserProfilePanel extends JPanel {
    private final Database db = Database.getInstance();
    private final Runnable onLogout;

    public UserProfilePanel(Runnable onLogout) {
        this.onLogout = onLogout;
        setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        buildUI();
    }

    private void buildUI() {
        User user = SessionManager.getInstance().getCurrentUser();
        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setOpaque(false);

        JLabel title = UIComponents.sectionTitle("My Profile");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        main.add(title);
        main.add(Box.createVerticalStrut(20));
        JPanel profileCard = UIComponents.card();
        profileCard.setLayout(new BorderLayout(16, 0));
        profileCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        profileCard.setMaximumSize(new Dimension(560, 120));

        // Avatar
        JPanel avatar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.PRIMARY);
                g2.fillOval(0, 0, 54, 54);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
                FontMetrics fm = g2.getFontMetrics();
                String t = initials(user.getName());
                g2.drawString(t, (54 - fm.stringWidth(t)) / 2, (54 + fm.getAscent()) / 2 - 2);
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(54, 54));
        avatar.setOpaque(false);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        JLabel nameL = UIComponents.headingLabel(user.getName());
        nameL.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel emailL = UIComponents.secondaryLabel(user.getEmail());
        emailL.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel locL = UIComponents.secondaryLabel("📍 " + user.getLocation());
        locL.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(nameL); info.add(Box.createVerticalStrut(2));
        info.add(emailL); info.add(Box.createVerticalStrut(2)); info.add(locL);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);
        JButton editBtn   = UIComponents.secondaryButton("Edit Info");
        JButton locBtn    = UIComponents.secondaryButton("Change Location");
        JButton deleteBtn = UIComponents.dangerButton("Delete Account");
        editBtn.setPreferredSize(new Dimension(100, 30));
        locBtn.setPreferredSize(new Dimension(150, 30));
        deleteBtn.setPreferredSize(new Dimension(130, 30));
        editBtn.addActionListener(e -> editProfile(user));
        locBtn.addActionListener(e -> changeLocation(user));
        deleteBtn.addActionListener(e -> deleteAccount(user));
        actions.add(editBtn); actions.add(locBtn); actions.add(deleteBtn);

        profileCard.add(avatar, BorderLayout.WEST);
        profileCard.add(info, BorderLayout.CENTER);
        profileCard.add(actions, BorderLayout.EAST);
        main.add(profileCard);
        main.add(Box.createVerticalStrut(24));

        List<Experience> myExps = db.getExperiencesByUser(user.getUserId());
        JLabel expTitle = UIComponents.headingLabel("My Experiences (" + myExps.size() + ")");
        expTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        main.add(expTitle);
        main.add(Box.createVerticalStrut(12));

        if (myExps.isEmpty()) {
            JPanel empty = UIComponents.card();
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            empty.add(UIComponents.secondaryLabel("You haven't submitted any experiences yet. Go to Search to share one!"));
            main.add(empty);
        } else {
            for (Experience exp : myExps) {
                main.add(myExpCard(exp, user));
                main.add(Box.createVerticalStrut(8));
            }
        }

        JScrollPane scroll = new JScrollPane(main);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel myExpCard(Experience exp, User user) {
        JPanel card = UIComponents.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        JLabel titleL = UIComponents.subheadLabel(exp.getTitle());

        Color bbg; Color bfg;
        switch (exp.getStatus()) {
            case PUBLISHED -> { bbg = Theme.PUBLISHED_BG; bfg = Theme.PUBLISHED_FG; }
            case REJECTED  -> { bbg = Theme.REJECTED_BG;  bfg = Theme.REJECTED_FG;  }
            case NEEDS_MODIFICATION -> { bbg = Theme.MODIFIED_BG; bfg = Theme.MODIFIED_FG; }
            default        -> { bbg = Theme.PENDING_BG;   bfg = Theme.PENDING_FG;   }
        }
        JLabel badge = UIComponents.statusBadge(exp.getStatusDisplay(), bbg, bfg);
        topRow.add(titleL, BorderLayout.WEST);
        topRow.add(badge, BorderLayout.EAST);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        MedicalCondition cond = db.getConditionById(exp.getConditionId());
        String condName = cond != null ? cond.getName() : "Unknown";
        JLabel meta = UIComponents.secondaryLabel(condName + "  •  " + exp.getRegion() + "  •  " +
            exp.getSubmittedAt().toString().substring(0, 10));
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (exp.getAdminNote() != null && !exp.getAdminNote().isBlank()) {
            JLabel note = new JLabel("💬 " + exp.getAdminNote());
            note.setFont(Theme.FONT_SMALL);
            note.setForeground(new Color(0x3730A3));
            note.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(topRow); card.add(Box.createVerticalStrut(3));
            card.add(meta);   card.add(Box.createVerticalStrut(3));
            card.add(note);
        } else {
            card.add(topRow); card.add(Box.createVerticalStrut(3));
            card.add(meta);
        }

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        btnRow.setOpaque(false);
        JButton editBtn = UIComponents.secondaryButton("Edit");
        JButton delBtn  = UIComponents.dangerButton("Remove");
        editBtn.setPreferredSize(new Dimension(75, 28));
        delBtn.setPreferredSize(new Dimension(85, 28));
        editBtn.addActionListener(e -> editExperience(exp));
        delBtn.addActionListener(e -> {
            if (UIComponents.confirmDialog(this, "Delete", "Delete this experience permanently?")) {
                db.deleteExperience(exp.getExperienceId());
                UIComponents.showInfo(this, "Deleted", "Experience removed.");
                refresh();
            }
        });
        btnRow.add(editBtn); btnRow.add(delBtn);
        card.add(btnRow);
        return card;
    }

    private void editExperience(Experience exp) {
        JTextField titleF = new JTextField(exp.getTitle(), 30);
        JTextArea  contentA = new JTextArea(exp.getContent(), 5, 30);
        contentA.setLineWrap(true);
        contentA.setWrapStyleWord(true);
        JScrollPane cs = new JScrollPane(contentA);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(new JLabel("Title:")); form.add(titleF);
        form.add(Box.createVerticalStrut(8));
        form.add(new JLabel("Content:")); form.add(cs);

        int r = JOptionPane.showConfirmDialog(this, form, "Edit Experience",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r == JOptionPane.OK_OPTION) {
            String t = titleF.getText().trim();
            String c = contentA.getText().trim();
            if (!t.isBlank() && !c.isBlank()) {
                exp.setTitle(t); exp.setContent(c);
                exp.setStatus(Experience.Status.PENDING);
                exp.setAdminNote("");
                db.saveExperience(exp);
                UIComponents.showInfo(this, "Updated", "Experience updated and re-submitted for review.");
                refresh();
            }
        }
    }

    private void editProfile(User user) {
        JTextField nameF  = new JTextField(user.getName(), 25);
        JTextField emailF = new JTextField(user.getEmail(), 25);
        JPanel form = new JPanel(new GridLayout(4, 1, 4, 4));
        form.add(new JLabel("Full Name:")); form.add(nameF);
        form.add(new JLabel("Email:"));    form.add(emailF);
        int r = JOptionPane.showConfirmDialog(this, form, "Edit Profile",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r == JOptionPane.OK_OPTION) {
            String n = nameF.getText().trim();
            String e = emailF.getText().trim();
            if (!n.isBlank()) user.setName(n);
            if (!e.isBlank() && e.contains("@")) user.setEmail(e);
            db.saveUser(user);
            UIComponents.showInfo(this, "Saved", "Profile updated successfully.");
            refresh();
        }
    }

    private void changeLocation(User user) {
        String[] regions = {"Riyadh", "Jeddah", "Dammam", "Mecca", "Medina", "Khobar", "Other"};
        JComboBox<String> combo = new JComboBox<>(regions);
        combo.setSelectedItem(user.getLocation());
        int r = JOptionPane.showConfirmDialog(this, combo, "Change Location",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r == JOptionPane.OK_OPTION) {
            user.setLocation((String) combo.getSelectedItem());
            db.saveUser(user);
            UIComponents.showInfo(this, "Updated", "Location updated.");
            refresh();
        }
    }

    private void deleteAccount(User user) {
        if (UIComponents.confirmDialog(this, "Delete Account",
            "This will permanently delete your account and all your experiences.\nAre you sure?")) {
            db.deleteUser(user.getUserId());
            SessionManager.getInstance().logout();
            onLogout.run();
        }
    }

    private void refresh() {
        removeAll();
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        buildUI();
        revalidate(); repaint();
    }

    private String initials(String name) {
        if (name == null || name.isBlank()) return "?";
        String[] parts = name.split(" ");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }
}
