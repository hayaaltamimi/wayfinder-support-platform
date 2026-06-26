package wayfinder.ui.admin;

import wayfinder.data.Database;
import wayfinder.model.*;
import wayfinder.ui.components.UIComponents;
import wayfinder.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AdminFlaggedAIPanel extends JPanel {
    private final Database db = Database.getInstance();

    public AdminFlaggedAIPanel() {
        setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        buildUI();
    }

    private void buildUI() {
        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setOpaque(false);

        JLabel title = UIComponents.sectionTitle("Flagged AI Answers");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = UIComponents.secondaryLabel("Review AI-generated answers that may contain medical advice");
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        main.add(title); main.add(Box.createVerticalStrut(4));
        main.add(sub);   main.add(Box.createVerticalStrut(16));

        List<Question> flagged = db.getFlaggedQuestions();
        List<Question> allQ    = db.getAllQuestions();

        if (allQ.isEmpty()) {
            JPanel empty = UIComponents.card();
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
            empty.add(UIComponents.secondaryLabel("No AI questions have been asked yet."));
            main.add(empty);
        } else {
            if (!flagged.isEmpty()) {
                JLabel flagLbl = UIComponents.statusBadge(
                    "⚠️ " + flagged.size() + " answer(s) auto-flagged for possible medical advice",
                    Theme.REJECTED_BG, Theme.REJECTED_FG);
                flagLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
                main.add(flagLbl);
                main.add(Box.createVerticalStrut(12));
                for (Question q : flagged) {
                    main.add(questionCard(q));
                    main.add(Box.createVerticalStrut(10));
                }
                main.add(Box.createVerticalStrut(8));
                JSeparator sep = UIComponents.separator();
                sep.setAlignmentX(Component.LEFT_ALIGNMENT);
                main.add(sep);
                main.add(Box.createVerticalStrut(16));
            }

            List<Question> unflagged = allQ.stream().filter(q -> !q.isFlagged()).toList();
            if (!unflagged.isEmpty()) {
                JLabel other = UIComponents.secondaryLabel("Other recent questions:");
                other.setAlignmentX(Component.LEFT_ALIGNMENT);
                main.add(other); main.add(Box.createVerticalStrut(10));
                for (Question q : unflagged) {
                    main.add(questionCard(q));
                    main.add(Box.createVerticalStrut(10));
                }
            }
        }

        JScrollPane scroll = new JScrollPane(main);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel questionCard(Question q) {
        JPanel card = UIComponents.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));

        if (q.isFlagged()) {
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xFCA5A5), 1, true),
                BorderFactory.createEmptyBorder(Theme.PADDING, Theme.PADDING, Theme.PADDING, Theme.PADDING)));
        }

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        JLabel qLbl = new JLabel("Q: " + truncate(q.getQuestionText(), 80));
        qLbl.setFont(Theme.FONT_SUBHEAD);
        qLbl.setForeground(Theme.TEXT_PRIMARY);
        JLabel badge = q.isFlagged()
            ? UIComponents.statusBadge("⚠️ Flagged", Theme.REJECTED_BG, Theme.REJECTED_FG)
            : UIComponents.statusBadge("Review", Theme.PENDING_BG, Theme.PENDING_FG);
        topRow.add(qLbl, BorderLayout.WEST);
        topRow.add(badge, BorderLayout.EAST);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (q.isFlagged() && q.getFlagReason() != null && !q.getFlagReason().isBlank()) {
            JLabel reason = UIComponents.secondaryLabel("⚠️ " + q.getFlagReason());
            reason.setForeground(Theme.DANGER);
            reason.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(topRow); card.add(Box.createVerticalStrut(2)); card.add(reason);
        } else {
            card.add(topRow);
        }
        card.add(Box.createVerticalStrut(8));

        JTextArea ansArea = new JTextArea(q.getAnswer() != null ? q.getAnswer() : "No answer generated yet");
        ansArea.setFont(Theme.FONT_SMALL);
        ansArea.setLineWrap(true);
        ansArea.setWrapStyleWord(true);
        ansArea.setEditable(false);
        ansArea.setBackground(new Color(0xFAFBFA));
        ansArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        ansArea.setRows(3);
        JScrollPane as = UIComponents.scrollPane(ansArea);
        as.setAlignmentX(Component.LEFT_ALIGNMENT);
        as.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        card.add(as);
        card.add(Box.createVerticalStrut(8));

        JTextField editField = UIComponents.styledField();
        editField.putClientProperty("JTextField.placeholderText", "Edit the answer here...");
        editField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        editField.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(editField);
        card.add(Box.createVerticalStrut(8));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setOpaque(false);

        JButton editBtn    = UIComponents.secondaryButton("Save Edit");
        JButton approveBtn = UIComponents.primaryButton("Approve");
        editBtn.setPreferredSize(new Dimension(100, 30));
        approveBtn.setPreferredSize(new Dimension(100, 30));

        editBtn.addActionListener(e -> {
            String newAns = editField.getText().trim();
            if (!newAns.isBlank()) {
                q.setAnswer(newAns);
                q.setFlagged(false, "");
                q.setStatus(Question.Status.ANSWERED);
                db.saveQuestion(q);
                UIComponents.showInfo(this, "Updated", "Answer updated and unflagged.");
                refresh();
            }
        });
        approveBtn.addActionListener(e -> {
            q.setFlagged(false, "");
            q.setStatus(Question.Status.ANSWERED);
            db.saveQuestion(q);
            UIComponents.showInfo(this, "Approved", "Answer approved.");
            refresh();
        });

        btnRow.add(editBtn); btnRow.add(approveBtn);
        card.add(btnRow);
        return card;
    }

    private void refresh() {
        removeAll();
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        buildUI();
        revalidate(); repaint();
    }

    private String truncate(String s, int max) {
        return s != null && s.length() > max ? s.substring(0, max) + "…" : s;
    }
}
