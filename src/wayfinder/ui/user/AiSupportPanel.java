package wayfinder.ui.user;

import wayfinder.data.Database;
import wayfinder.model.*;
import wayfinder.service.AiService;
import wayfinder.service.SessionManager;
import wayfinder.ui.components.UIComponents;
import wayfinder.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.Duration;
import java.util.List;

public class AiSupportPanel extends JPanel {
    private final Database db = Database.getInstance();
    private final AiService aiService = new AiService();

    private JComboBox<MedicalCondition> conditionCombo;
    private JTextField questionField;
    private JPanel chatPanel;
    private JScrollPane chatScroll;

    public AiSupportPanel() {
        setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout(0, 0));
        setBorder(BorderFactory.createEmptyBorder(24, 28, 16, 28));
        buildUI();
    }

    private void buildUI() {
        JPanel header = UIComponents.card();
        header.setLayout(new BorderLayout(12, 0));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        titleRow.setOpaque(false);
        JLabel icon = new JLabel("🤖");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        JLabel title = UIComponents.headingLabel("AI Support");
        JLabel online = UIComponents.statusBadge("● Online", Theme.PUBLISHED_BG, Theme.PUBLISHED_FG);
        titleRow.add(icon); titleRow.add(title); titleRow.add(online);

        JLabel sub = UIComponents.secondaryLabel("Answers are based on approved community experiences only");
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(titleRow); left.add(sub);

        // Condition selector
        List<MedicalCondition> conds = db.getAllConditions();
        conditionCombo = new JComboBox<>();
        for (MedicalCondition c : conds) conditionCombo.addItem(c);
        conditionCombo.setFont(Theme.FONT_BODY);
        conditionCombo.setBackground(Theme.BG_CARD);
        conditionCombo.setPreferredSize(new Dimension(220, 32));

        JPanel condRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        condRow.setOpaque(false);
        condRow.add(UIComponents.secondaryLabel("Condition:"));
        condRow.add(conditionCombo);

        header.add(left, BorderLayout.CENTER);
        header.add(condRow, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(Theme.BG_MAIN);
        chatPanel.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));

        addBotMessage("👋 Hi! I'm here to help. Select a condition above and ask me anything.\n\nI answer based on real community experiences — I'm not a medical professional. Always consult a doctor for medical decisions.");

        chatScroll = new JScrollPane(chatPanel);
        chatScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true));
        chatScroll.setBackground(Theme.BG_MAIN);
        chatScroll.getViewport().setBackground(Theme.BG_MAIN);
        add(chatScroll, BorderLayout.CENTER);
        JPanel inputCard = UIComponents.card();
        inputCard.setLayout(new BorderLayout(8, 0));
        inputCard.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        questionField = UIComponents.styledField();
        questionField.putClientProperty("JTextField.placeholderText", "Ask a question about this condition...");
        questionField.addActionListener(e -> sendQuestion());

        JButton sendBtn = UIComponents.primaryButton("Send ➤");
        sendBtn.setPreferredSize(new Dimension(100, 38));
        sendBtn.addActionListener(e -> sendQuestion());

        inputCard.add(questionField, BorderLayout.CENTER);
        inputCard.add(sendBtn, BorderLayout.EAST);

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        south.add(inputCard, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    private void sendQuestion() {
        String text = questionField.getText().trim();
        if (text.isBlank()) {
            UIComponents.showError(this, "Empty Question", "Please enter a question first."); return;
        }
        MedicalCondition cond = (MedicalCondition) conditionCombo.getSelectedItem();
        if (cond == null) {
            UIComponents.showError(this, "No Condition", "Please select a condition."); return;
        }

        addUserMessage(text);
        questionField.setText("");

        JPanel thinking = thinkingBubble();
        chatPanel.add(thinking);
        chatPanel.revalidate();
        scrollToBottom();

        String condId   = cond.getConditionId();
        String question = text;

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override protected String doInBackground() { return aiService.generateAnswer(condId, question); }
            @Override protected void done() {
                chatPanel.remove(thinking);
                try {
                    String answer = get();
                    addBotMessage(answer);
                    boolean suspicious = answer.toLowerCase().contains("medication") ||
                                        answer.toLowerCase().contains("dose") ||
                                        answer.toLowerCase().contains("diagnos");
                    String userId = SessionManager.getInstance().getCurrentUser().getUserId();
                    Question q = new Question(db.nextQuestionId(), userId, condId, question);
                    q.setAnswer(answer);
                    if (suspicious) q.setFlagged(true, "Possible medical advice — auto-flagged for review");
                    db.saveQuestion(q);
                } catch (Exception ex) {
                    addBotMessage("⚠️ Sorry, I encountered an error. Please try again.");
                }
                chatPanel.revalidate();
                scrollToBottom();
            }
        };
        worker.execute();
    }

    private void addUserMessage(String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel bubble = new JLabel("<html><div style='background:#2D6A4F;color:white;padding:10px 14px;"
            + "border-radius:14px 14px 2px 14px;max-width:320px;font-size:12px;line-height:1.5;'>"
            + escHtml(text) + "</div></html>");
        row.add(bubble);
        chatPanel.add(row);
        chatPanel.revalidate();
        scrollToBottom();
    }

    private void addBotMessage(String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        String html = "<html><div style='background:#F3F4F6;color:#111827;padding:10px 14px;"
            + "border-radius:14px 14px 14px 2px;max-width:340px;font-size:12px;line-height:1.6;'>"
            + escHtml(text).replace("\n", "<br>") + "</div></html>";
        JLabel bubble = new JLabel(html);
        row.add(bubble);
        chatPanel.add(row);
        chatPanel.revalidate();
        scrollToBottom();
    }

    private JPanel thinkingBubble() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JLabel lbl = new JLabel("<html><div style='background:#F3F4F6;color:#6B7280;padding:10px 14px;"
            + "border-radius:14px;font-size:12px;'>🤖 Thinking...</div></html>");
        row.add(lbl);
        return row;
    }

    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            JScrollBar sb = chatScroll.getVerticalScrollBar();
            sb.setValue(sb.getMaximum());
        });
    }

    private String escHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
