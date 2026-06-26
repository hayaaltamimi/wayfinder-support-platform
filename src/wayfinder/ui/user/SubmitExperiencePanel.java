package wayfinder.ui.user;

import wayfinder.data.Database;
import wayfinder.model.*;
import wayfinder.service.SessionManager;
import wayfinder.ui.components.UIComponents;
import wayfinder.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class SubmitExperiencePanel extends JPanel {

    private final Database db = Database.getInstance();
    private JComboBox<MedicalCondition> conditionCombo;
    private JTextField titleField;
    private JTextArea  contentArea;
    private JComboBox<String>  regionCombo;
    private JComboBox<Integer> ratingCombo;
    private JLabel errorLabel;

    public SubmitExperiencePanel() {
        setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        buildUI();
    }

    private void buildUI() {
        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setOpaque(false);

        JLabel pageTitle = new JLabel("Share an Experience");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        pageTitle.setForeground(Theme.TEXT_PRIMARY);
        pageTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel pageSub = UIComponents.secondaryLabel(
            "Your story helps others. Share what worked, who helped you, and what you recommend.");
        pageSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        main.add(pageTitle);
        main.add(Box.createVerticalStrut(4));
        main.add(pageSub);
        main.add(Box.createVerticalStrut(22));

        JPanel card = UIComponents.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Condition picker
        JLabel condLabel = formLabel("Medical Condition");
        condLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        List<MedicalCondition> conds = db.getAllConditions();
        conditionCombo = new JComboBox<>();
        for (MedicalCondition c : conds) conditionCombo.addItem(c);
        conditionCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        conditionCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        conditionCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Title
        titleField = UIComponents.styledField();
        titleField.putClientProperty("JTextField.placeholderText",
            "e.g. \"Finding the right school for my son with autism\"");

        // Content
        contentArea = UIComponents.styledTextArea(7, 40);
        contentArea.putClientProperty("JTextArea.placeholderText",
            "Share your full experience: what you did, who helped, what you recommend...");
        JScrollPane contentScroll = UIComponents.scrollPane(contentArea);
        contentScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

        // Region
        String[] regions = {"Riyadh", "Jeddah", "Dammam", "Mecca", "Medina", "Khobar", "Other"};
        regionCombo = UIComponents.styledCombo(regions);
        regionCombo.setMaximumSize(new Dimension(260, 34));
        regionCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Rating
        ratingCombo = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        ratingCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        ratingCombo.setMaximumSize(new Dimension(120, 34));
        ratingCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Rating hint
        JLabel ratingHint = UIComponents.secondaryLabel("5 ★★★★★  Extremely helpful   3 ★★★  Somewhat helpful   1 ★  Not helpful");
        ratingHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Submit button
        JButton submitBtn = UIComponents.primaryButton("Submit Experience");
        submitBtn.setPreferredSize(new Dimension(200, 42));
        submitBtn.setMaximumSize(new Dimension(200, 42));
        submitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        submitBtn.addActionListener(e -> doSubmit());

        // Assemble card
        card.add(condLabel);                          card.add(Box.createVerticalStrut(6));
        card.add(conditionCombo);                     card.add(Box.createVerticalStrut(16));
        card.add(UIComponents.formRow("Title", titleField));         card.add(Box.createVerticalStrut(14));
        card.add(UIComponents.formRow("Your Experience", contentScroll)); card.add(Box.createVerticalStrut(14));

        JPanel twoCol = new JPanel(new GridLayout(1, 2, 20, 0));
        twoCol.setOpaque(false);
        twoCol.setAlignmentX(Component.LEFT_ALIGNMENT);
        twoCol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        twoCol.add(UIComponents.formRow("Your Region", regionCombo));
        twoCol.add(UIComponents.formRow("Rating (1–5)", ratingCombo));
        card.add(twoCol);                             card.add(Box.createVerticalStrut(6));
        card.add(ratingHint);                         card.add(Box.createVerticalStrut(14));
        card.add(UIComponents.separator());           card.add(Box.createVerticalStrut(14));
        card.add(errorLabel);                         card.add(Box.createVerticalStrut(8));
        card.add(submitBtn);

        main.add(card);

        main.add(Box.createVerticalStrut(20));
        JPanel tip = tipBox(
            "💡 Writing tips",
            "• Mention specific places: clinic names, school names, therapy centers\n" +
            "• Share what you tried that did NOT work — this is just as valuable\n" +
            "• Include approximate wait times or costs if relevant\n" +
            "• All submissions are reviewed by an admin before being published"
        );
        tip.setAlignmentX(Component.LEFT_ALIGNMENT);
        main.add(tip);

        JScrollPane scroll = new JScrollPane(main);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private void doSubmit() {
        MedicalCondition cond = (MedicalCondition) conditionCombo.getSelectedItem();
        String title   = titleField.getText().trim();
        String content = contentArea.getText().trim();
        String region  = (String) regionCombo.getSelectedItem();
        int    rating  = (int) ratingCombo.getSelectedItem();
        User   me      = SessionManager.getInstance().getCurrentUser();

        if (cond == null)        { errorLabel.setText("Please select a condition."); return; }
        if (title.isBlank())     { errorLabel.setText("Title is required."); return; }
        if (content.length() < 30) { errorLabel.setText("Please write at least 30 characters."); return; }
        errorLabel.setText(" ");

        Experience exp = new Experience(
            db.nextExperienceId(), cond.getConditionId(),
            me.getUserId(), me.getName(), title, content, region, rating);
        db.saveExperience(exp);

        UIComponents.showInfo(this, "Submitted! ✓",
            "Thank you for sharing your story.\nYour experience will appear after admin review.");
        titleField.setText("");
        contentArea.setText("");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────────
    private JLabel formLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(Theme.TEXT_SECONDARY);
        return l;
    }

    private JPanel tipBox(String title, String body) {
        JPanel box = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xFEF9EE));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(0xFDE68A));
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLbl.setForeground(new Color(0x92400E));
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel bodyLbl = new JLabel("<html><body style='width:500px;color:#78350F;font-size:12px;line-height:1.6;'>"
            + body.replace("\n", "<br>") + "</body></html>");
        bodyLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        box.add(titleLbl);
        box.add(Box.createVerticalStrut(6));
        box.add(bodyLbl);
        return box;
    }
}
