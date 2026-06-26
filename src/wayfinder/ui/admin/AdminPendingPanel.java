package wayfinder.ui.admin;

import wayfinder.data.Database;
import wayfinder.model.*;
import wayfinder.ui.components.UIComponents;
import wayfinder.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AdminPendingPanel extends JPanel {
    private final Database db = Database.getInstance();
    private final AdminMainWindow nav;

    public AdminPendingPanel(AdminMainWindow nav) {
        this.nav = nav;
        setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        buildUI();
    }

    private void buildUI() {
        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setOpaque(false);

        // Header row
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        hdr.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JLabel title = UIComponents.sectionTitle("Pending Content");
        JButton backBtn = UIComponents.secondaryButton("← Dashboard");
        backBtn.setPreferredSize(new Dimension(130, 34));
        backBtn.addActionListener(e -> nav.showDashboard());
        hdr.add(title, BorderLayout.WEST);
        hdr.add(backBtn, BorderLayout.EAST);
        hdr.setAlignmentX(Component.LEFT_ALIGNMENT);
        main.add(hdr);
        main.add(Box.createVerticalStrut(16));

        List<Experience> pending = db.getPendingExperiences();

        if (pending.isEmpty()) {
            JPanel emptyCard = UIComponents.card();
            emptyCard.setAlignmentX(Component.LEFT_ALIGNMENT);
            emptyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
            emptyCard.setLayout(new FlowLayout(FlowLayout.LEFT));
            emptyCard.add(new JLabel("✅  No pending submissions — you're all caught up!"));
            main.add(emptyCard);
        } else {
            JLabel cnt = UIComponents.secondaryLabel(pending.size() + " experience(s) awaiting review");
            cnt.setAlignmentX(Component.LEFT_ALIGNMENT);
            main.add(cnt);
            main.add(Box.createVerticalStrut(14));
            for (Experience exp : pending) {
                main.add(pendingCard(exp));
                main.add(Box.createVerticalStrut(12));
            }
        }

        JScrollPane scroll = new JScrollPane(main);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel pendingCard(Experience exp) {
        JPanel card = UIComponents.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        // Title row
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        JLabel author = UIComponents.subheadLabel(exp.getAuthorName());
        JLabel badge  = UIComponents.statusBadge("Pending Review", Theme.PENDING_BG, Theme.PENDING_FG);
        topRow.add(author, BorderLayout.WEST);
        topRow.add(badge, BorderLayout.EAST);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        MedicalCondition cond = db.getConditionById(exp.getConditionId());
        String condName = cond != null ? cond.getName() : "Unknown";
        JLabel meta = UIComponents.secondaryLabel(condName + "  •  " + exp.getRegion() +
            "  •  " + exp.getSubmittedAt().toString().substring(0, 10));
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel expTitle = UIComponents.headingLabel(exp.getTitle());
        expTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea content = new JTextArea(exp.getContent());
        content.setFont(Theme.FONT_BODY);
        content.setLineWrap(true);
        content.setWrapStyleWord(true);
        content.setEditable(false);
        content.setBackground(new Color(0xFAFBFA));
        content.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        content.setRows(4);
        JScrollPane cs = UIComponents.scrollPane(content);
        cs.setAlignmentX(Component.LEFT_ALIGNMENT);
        cs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        // Note field
        JTextField noteField = UIComponents.styledField();
        noteField.putClientProperty("JTextField.placeholderText", "Add a note to the author (optional)...");
        noteField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        noteField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Separator
        JSeparator sep = UIComponents.separator();
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Action buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnRow.setOpaque(false);

        JButton approveBtn = UIComponents.primaryButton("✓ Approve");
        approveBtn.setPreferredSize(new Dimension(110, 34));

        JButton modifyBtn = UIComponents.secondaryButton("✎ Request Edit");
        modifyBtn.setPreferredSize(new Dimension(130, 34));

        JButton rejectBtn = UIComponents.dangerButton("✕ Reject");
        rejectBtn.setPreferredSize(new Dimension(90, 34));

        approveBtn.addActionListener(e -> {
            exp.setStatus(Experience.Status.PUBLISHED);
            db.saveExperience(exp);
            UIComponents.showInfo(this, "Approved ✓", "Experience is now published and visible to users.");
            refresh();
        });

        rejectBtn.addActionListener(e -> {
            exp.setStatus(Experience.Status.REJECTED);
            exp.setAdminNote(noteField.getText().trim());
            db.saveExperience(exp);
            UIComponents.showInfo(this, "Rejected", "Experience has been rejected.");
            refresh();
        });

        modifyBtn.addActionListener(e -> {
            String note = noteField.getText().trim();
            exp.setStatus(Experience.Status.NEEDS_MODIFICATION);
            exp.setAdminNote(note.isBlank() ? "Please revise your submission." : note);
            db.saveExperience(exp);
            UIComponents.showInfo(this, "Modification Requested",
                "Author will see your note and can re-submit after editing.");
            refresh();
        });

        btnRow.add(approveBtn); btnRow.add(modifyBtn); btnRow.add(rejectBtn);

        card.add(topRow);   card.add(Box.createVerticalStrut(3));
        card.add(meta);     card.add(Box.createVerticalStrut(6));
        card.add(expTitle); card.add(Box.createVerticalStrut(6));
        card.add(cs);       card.add(Box.createVerticalStrut(10));
        card.add(sep);      card.add(Box.createVerticalStrut(8));
        card.add(noteField);card.add(Box.createVerticalStrut(8));
        card.add(btnRow);
        return card;
    }

    private void refresh() {
        removeAll();
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        buildUI();
        revalidate(); repaint();
    }
}
