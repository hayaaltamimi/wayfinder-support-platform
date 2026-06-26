package wayfinder.ui.user;

import wayfinder.data.Database;
import wayfinder.model.*;
import wayfinder.service.SessionManager;
import wayfinder.ui.components.UIComponents;
import wayfinder.util.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class SearchPanel extends JPanel {
    private final Database db = Database.getInstance();
    private JTextField searchField;
    private JComboBox<String> regionFilter;
    private JPanel resultsPanel;
    private JPanel searchView;

    public SearchPanel() {
        setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        buildSearchView();
        showSearchView();
    }

    private void buildSearchView() {
        searchView = new JPanel(new BorderLayout(0, 16));
        searchView.setOpaque(false);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel title = UIComponents.sectionTitle("Search Conditions");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = UIComponents.secondaryLabel("Find experiences and resources for any medical condition");
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title); header.add(Box.createVerticalStrut(4)); header.add(sub);
        header.add(Box.createVerticalStrut(16));

        JPanel searchCard = UIComponents.card();
        searchCard.setLayout(new BoxLayout(searchCard, BoxLayout.Y_AXIS));
        searchCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchField = UIComponents.styledField();
        searchField.putClientProperty("JTextField.placeholderText", "e.g. autism, bipolar, ADHD...");
        JButton searchBtn = UIComponents.primaryButton("Search");
        searchBtn.setPreferredSize(new Dimension(100, 38));
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchBtn, BorderLayout.EAST);
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filterRow.setOpaque(false);
        filterRow.add(UIComponents.secondaryLabel("Filter by region:  "));
        String[] regions = {"All", "Riyadh", "Jeddah", "Dammam", "Mecca", "Medina", "Khobar"};
        regionFilter = UIComponents.styledCombo(regions);
        regionFilter.setPreferredSize(new Dimension(160, 32));
        filterRow.add(regionFilter);
        filterRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        searchCard.add(searchRow); searchCard.add(Box.createVerticalStrut(10)); searchCard.add(filterRow);
        header.add(searchCard); header.add(Box.createVerticalStrut(8));
        searchView.add(header, BorderLayout.NORTH);

        resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setOpaque(false);
        JScrollPane scroll = new JScrollPane(resultsPanel);
        scroll.setBorder(null); scroll.setOpaque(false); scroll.getViewport().setOpaque(false);
        searchView.add(scroll, BorderLayout.CENTER);

        ActionListener doSearch = e -> performSearch();
        searchBtn.addActionListener(doSearch);
        searchField.addActionListener(doSearch);
        regionFilter.addActionListener(e -> performSearch());
        performSearch();
    }

    private void performSearch() {
        String kw = searchField.getText().trim();
        List<MedicalCondition> results = db.searchConditions(kw);
        String region = (String) regionFilter.getSelectedItem();
        resultsPanel.removeAll();
        if (results.isEmpty()) {
            resultsPanel.add(emptyState("No conditions found", "Try a different keyword."));
        } else {
            JLabel cnt = UIComponents.secondaryLabel(results.size() + " condition(s) found");
            cnt.setAlignmentX(Component.LEFT_ALIGNMENT);
            resultsPanel.add(cnt); resultsPanel.add(Box.createVerticalStrut(10));
            for (MedicalCondition cond : results) {
                int expCnt = db.getExperiencesByConditionAndRegion(cond.getConditionId(), region).size();
                resultsPanel.add(conditionCard(cond, expCnt, region));
                resultsPanel.add(Box.createVerticalStrut(8));
            }
        }
        resultsPanel.revalidate(); resultsPanel.repaint();
    }

    private JPanel conditionCard(MedicalCondition cond, int expCount, String region) {
        JPanel card = UIComponents.card();
        card.setLayout(new BorderLayout(12, 0));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel accent = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                ((Graphics2D)g).setColor(Theme.PRIMARY);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
            }
        };
        accent.setPreferredSize(new Dimension(4, 0)); accent.setOpaque(false);

        JPanel left = new JPanel(); left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS)); left.setOpaque(false);
        JLabel name = UIComponents.subheadLabel(cond.getName()); name.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel metaRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0)); metaRow.setOpaque(false);
        metaRow.add(UIComponents.statusBadge(cond.getCategory(), Theme.PRIMARY_XLIGHT, Theme.PRIMARY));
        String rStr = region != null && !region.equals("All") ? " in " + region : "";
        metaRow.add(UIComponents.secondaryLabel(expCount + " experience" + (expCount!=1?"s":"") + rStr));
        metaRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(name); left.add(Box.createVerticalStrut(4)); left.add(metaRow);

        JLabel arrow = new JLabel(" › ");
        arrow.setFont(new Font("Segoe UI", Font.BOLD, 20)); arrow.setForeground(Theme.PRIMARY_LIGHT);

        card.add(accent, BorderLayout.WEST); card.add(left, BorderLayout.CENTER); card.add(arrow, BorderLayout.EAST);
        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { openCondition(cond); }
            @Override public void mouseEntered(MouseEvent e) { card.setBackground(new Color(0xF0FDF4)); card.repaint(); }
            @Override public void mouseExited(MouseEvent e)  { card.setBackground(Theme.BG_CARD); card.repaint(); }
        });
        return card;
    }

    private void openCondition(MedicalCondition cond) {
        removeAll();
        add(buildConditionDetail(cond), BorderLayout.CENTER);
        revalidate(); repaint();
    }

    private JPanel buildConditionDetail(MedicalCondition cond) {
        JPanel panel = new JPanel(new BorderLayout(0, 0)); panel.setOpaque(false);

        JPanel header = new JPanel(); header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS)); header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        JButton back = new JButton("← Back to results");
        back.setFont(new Font("Segoe UI", Font.PLAIN, 13)); back.setForeground(Theme.PRIMARY);
        back.setContentAreaFilled(false); back.setBorderPainted(false);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.setAlignmentX(Component.LEFT_ALIGNMENT);
        back.addActionListener(e -> showSearchView());

        JLabel nameLabel = UIComponents.sectionTitle(cond.getName()); nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel tagRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0)); tagRow.setOpaque(false);
        tagRow.add(UIComponents.statusBadge(cond.getCategory(), Theme.PRIMARY_XLIGHT, Theme.PRIMARY));
        for (String tag : cond.getTags())
            tagRow.add(UIComponents.statusBadge(tag, new Color(0xF3F4F6), Theme.TEXT_SECONDARY));
        tagRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(back); header.add(Box.createVerticalStrut(8));
        header.add(nameLabel); header.add(Box.createVerticalStrut(6)); header.add(tagRow);
        header.add(Box.createVerticalStrut(12));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(Theme.BG_MAIN);
        tabs.addTab("ℹ  About",        buildAboutTab(cond));
        tabs.addTab("💬  Experiences", buildExperiencesTab(cond));
        tabs.addTab("📍  Resources",   buildResourcesTab(cond));
        tabs.addTab("✍  Share",        buildSubmitTab(cond));

        panel.add(header, BorderLayout.NORTH); panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAboutTab(MedicalCondition cond) {
        JPanel p = tabPanel();
        JTextArea desc = UIComponents.styledTextArea(5, 40);
        desc.setText(cond.getDescription());
        desc.setEditable(false);
        desc.setBackground(new Color(0xF8FFF8));
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JScrollPane sp = UIComponents.scrollPane(desc);
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        sp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        p.add(UIComponents.subheadLabel("About this condition"));
        p.add(Box.createVerticalStrut(8)); p.add(sp);
        return p;
    }

    private JScrollPane buildExperiencesTab(MedicalCondition cond) {
        JPanel p = tabPanel();
        String region = (String) regionFilter.getSelectedItem();
        List<Experience> exps = db.getExperiencesByConditionAndRegion(cond.getConditionId(), region);
        if (exps.isEmpty()) {
            p.add(emptyState("No experiences yet",
                region.equals("All") ? "Be the first to share!" : "No experiences in " + region + " yet."));
        } else {
            JLabel cnt = UIComponents.secondaryLabel(exps.size() + " experience(s)");
            cnt.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(cnt); p.add(Box.createVerticalStrut(12));
            for (Experience exp : exps) { p.add(experienceCard(exp)); p.add(Box.createVerticalStrut(12)); }
        }
        return UIComponents.scrollPane(p);
    }

    private JPanel experienceCard(Experience exp) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                // left accent
                g2.setColor(Theme.PRIMARY_LIGHT);
                g2.fillRoundRect(0, 0, 5, getHeight(), 4, 4);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        // Row 1: title + stars
        JPanel row1 = new JPanel(new BorderLayout()); row1.setOpaque(false);
        JLabel titleLbl = new JLabel(exp.getTitle());
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLbl.setForeground(Theme.TEXT_PRIMARY);

        JPanel starsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0)); starsPanel.setOpaque(false);
        for (int i = 1; i <= 5; i++) {
            JLabel star = new JLabel(i <= exp.getRating() ? "★" : "☆");
            star.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            star.setForeground(i <= exp.getRating() ? Theme.ACCENT : new Color(0xD1D5DB));
            starsPanel.add(star);
        }
        row1.add(titleLbl, BorderLayout.WEST); row1.add(starsPanel, BorderLayout.EAST);
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Row 2: author + location pills
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2)); row2.setOpaque(false);
        JLabel authorLbl = pill("👤 " + exp.getAuthorName(), new Color(0xF3F4F6), Theme.TEXT_SECONDARY);
        JLabel locLbl    = pill("📍 " + exp.getRegion(),    new Color(0xECFDF5), Theme.PRIMARY);
        row2.add(authorLbl); row2.add(locLbl);
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Row 3: content
        JTextArea content = new JTextArea(exp.getContent());
        content.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        content.setLineWrap(true); content.setWrapStyleWord(true);
        content.setEditable(false);
        content.setBackground(Theme.BG_CARD);
        content.setForeground(new Color(0x374151));
        content.setBorder(null);
        content.setRows(3);
        JScrollPane cs = new JScrollPane(content);
        cs.setBorder(BorderFactory.createLineBorder(new Color(0xF3F4F6), 1, true));
        cs.setBackground(new Color(0xFAFBFA));
        cs.getViewport().setBackground(new Color(0xFAFBFA));
        cs.setAlignmentX(Component.LEFT_ALIGNMENT);
        cs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        card.add(row1); card.add(Box.createVerticalStrut(6));
        card.add(row2); card.add(Box.createVerticalStrut(8));
        card.add(cs);
        return card;
    }

    private JScrollPane buildResourcesTab(MedicalCondition cond) {
        JPanel p = tabPanel();
        String region = (String) regionFilter.getSelectedItem();
        List<Resource> resources = db.getResourcesByCondition(cond.getConditionId(), region);
        if (resources.isEmpty()) {
            p.add(emptyState("No resources listed", "No resources found yet for this condition."));
        } else {
            for (Resource res : resources) { p.add(resourceCard(res)); p.add(Box.createVerticalStrut(12)); }
        }
        return UIComponents.scrollPane(p);
    }

    private JPanel resourceCard(Resource res) {
        JPanel card = UIComponents.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JPanel topRow = new JPanel(new BorderLayout()); topRow.setOpaque(false);
        JLabel name = new JLabel(res.getName());
        name.setFont(new Font("Segoe UI", Font.BOLD, 14));
        name.setForeground(Theme.TEXT_PRIMARY);
        JLabel type = UIComponents.statusBadge(res.getTypeDisplay(), Theme.PUBLISHED_BG, Theme.PUBLISHED_FG);
        topRow.add(name, BorderLayout.WEST); topRow.add(type, BorderLayout.EAST);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel infoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4)); infoRow.setOpaque(false);
        infoRow.add(pill("📍 " + res.getLocation(), new Color(0xECFDF5), Theme.PRIMARY));
        infoRow.add(pill("📞 " + res.getContactInfo(), new Color(0xF0F9FF), new Color(0x0369A1)));
        infoRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Show existing feedback
        List<String> feedbacks = res.getFeedbackList();
        JPanel fbPanel = new JPanel(); fbPanel.setLayout(new BoxLayout(fbPanel, BoxLayout.Y_AXIS)); fbPanel.setOpaque(false);
        if (!feedbacks.isEmpty()) {
            JLabel fbTitle = UIComponents.secondaryLabel("Community feedback (" + feedbacks.size() + "):");
            fbTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            fbPanel.add(fbTitle); fbPanel.add(Box.createVerticalStrut(3));
            for (String fb : feedbacks) {
                JLabel l = new JLabel("• " + fb);
                l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                l.setForeground(Theme.TEXT_SECONDARY); l.setAlignmentX(Component.LEFT_ALIGNMENT);
                fbPanel.add(l);
            }
            fbPanel.add(Box.createVerticalStrut(8));
        }

        JButton fbBtn = UIComponents.secondaryButton("+ Add Feedback");
        fbBtn.setPreferredSize(new Dimension(140, 30)); fbBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        fbBtn.addActionListener(e -> {
            String fb = JOptionPane.showInputDialog(this, "Your feedback for " + res.getName() + ":",
                "Add Feedback", JOptionPane.PLAIN_MESSAGE);
            if (fb != null && !fb.isBlank()) {
                res.addFeedback(fb.trim());
                UIComponents.showInfo(this, "Thank you!", "Your feedback has been added.");
            }
        });

        card.add(topRow); card.add(Box.createVerticalStrut(6));
        card.add(infoRow); card.add(Box.createVerticalStrut(8));
        card.add(fbPanel); card.add(fbBtn);
        return card;
    }

    private JScrollPane buildSubmitTab(MedicalCondition cond) {
        JPanel p = tabPanel();
        JLabel heading = new JLabel("Share your experience with " + cond.getName());
        heading.setFont(new Font("Segoe UI", Font.BOLD, 15));
        heading.setForeground(Theme.PRIMARY); heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField expTitle = UIComponents.styledField();
        expTitle.putClientProperty("JTextField.placeholderText", "Give your story a title...");

        JTextArea content = UIComponents.styledTextArea(6, 40);
        JScrollPane cs = UIComponents.scrollPane(content);
        cs.setAlignmentX(Component.LEFT_ALIGNMENT);
        cs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        String[] regions = {"Riyadh", "Jeddah", "Dammam", "Mecca", "Medina", "Khobar", "Other"};
        JComboBox<String> regionCombo = UIComponents.styledCombo(regions);
        regionCombo.setMaximumSize(new Dimension(220, 32)); regionCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<Integer> ratingCombo = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        ratingCombo.setFont(Theme.FONT_BODY);
        ratingCombo.setMaximumSize(new Dimension(80, 32)); ratingCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel errLbl = new JLabel(" ");
        errLbl.setFont(Theme.FONT_SMALL); errLbl.setForeground(Theme.DANGER);
        errLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton submitBtn = UIComponents.primaryButton("Submit Experience");
        submitBtn.setMaximumSize(new Dimension(200, 40)); submitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        submitBtn.addActionListener(e -> {
            String t = expTitle.getText().trim(); String c = content.getText().trim();
            String r = (String) regionCombo.getSelectedItem(); int rate = (int) ratingCombo.getSelectedItem();
            User me = SessionManager.getInstance().getCurrentUser();
            if (t.isBlank())      { errLbl.setText("Title is required."); return; }
            if (c.length() < 30)  { errLbl.setText("Please write at least 30 characters."); return; }
            errLbl.setText(" ");
            Experience exp = new Experience(db.nextExperienceId(), cond.getConditionId(),
                me.getUserId(), me.getName(), t, c, r, rate);
            db.saveExperience(exp);
            UIComponents.showInfo(p, "Submitted!", "Thank you! Your experience is pending admin review.");
            expTitle.setText(""); content.setText("");
        });

        p.add(heading); p.add(Box.createVerticalStrut(18));
        p.add(UIComponents.formRow("Title", expTitle));               p.add(Box.createVerticalStrut(12));
        p.add(UIComponents.formRow("Your Experience", cs));           p.add(Box.createVerticalStrut(12));
        p.add(UIComponents.formRow("Region", regionCombo));           p.add(Box.createVerticalStrut(12));
        p.add(UIComponents.formRow("Rating  (5 = best)", ratingCombo)); p.add(Box.createVerticalStrut(10));
        p.add(errLbl); p.add(Box.createVerticalStrut(8)); p.add(submitBtn);
        return UIComponents.scrollPane(p);
    }

    private void showSearchView() {
        removeAll(); add(searchView, BorderLayout.CENTER); revalidate(); repaint(); performSearch();
    }

    private JPanel tabPanel() {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.BG_MAIN); p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        return p;
    }

    private JLabel pill(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                super.paintComponent(g); g2.dispose();
            }
        };
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12)); l.setForeground(fg);
        l.setOpaque(false); l.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return l;
    }

    private JPanel emptyState(String title, String sub) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false); p.setBorder(BorderFactory.createEmptyBorder(24, 0, 0, 0));
        JLabel t = UIComponents.subheadLabel(title); t.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel s = UIComponents.secondaryLabel(sub); s.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(t); p.add(Box.createVerticalStrut(4)); p.add(s);
        return p;
    }
}
