package wayfinder.ui.user;

import wayfinder.data.Database;
import wayfinder.model.*;
import wayfinder.ui.components.UIComponents;
import wayfinder.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class ResourcesPanel extends JPanel {

    private final Database db = Database.getInstance();
    private JComboBox<String> conditionFilter;
    private JComboBox<String> regionFilter;
    private JComboBox<String> typeFilter;
    private JPanel listPanel;

    // Map condition names for filter
    private java.util.Map<String, String> condNameToId = new java.util.LinkedHashMap<>();

    public ResourcesPanel() {
        setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        buildUI();
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setOpaque(false);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel pageTitle = new JLabel("Explore Resources");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        pageTitle.setForeground(Theme.TEXT_PRIMARY);
        pageTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel pageSub = UIComponents.secondaryLabel(
            "Recommended doctors, hospitals, schools, therapists, and support centers — filtered by your needs.");
        pageSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(pageTitle);
        header.add(Box.createVerticalStrut(4));
        header.add(pageSub);
        header.add(Box.createVerticalStrut(16));

        JPanel filterCard = UIComponents.card();
        filterCard.setLayout(new BoxLayout(filterCard, BoxLayout.Y_AXIS));
        filterCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel filterTitle = new JLabel("Filter Resources");
        filterTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        filterTitle.setForeground(Theme.TEXT_PRIMARY);
        filterTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Build condition list
        condNameToId.put("All Conditions", null);
        for (MedicalCondition c : db.getAllConditions()) condNameToId.put(c.getName(), c.getConditionId());
        String[] condNames = condNameToId.keySet().toArray(new String[0]);
        conditionFilter = UIComponents.styledCombo(condNames);
        conditionFilter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        String[] regions = {"All Regions", "Riyadh", "Jeddah", "Dammam", "Mecca", "Medina", "Khobar"};
        regionFilter = UIComponents.styledCombo(regions);
        regionFilter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        String[] types = {"All Types", "Hospital", "Doctor", "Therapist", "Specialized School", "Support Center"};
        typeFilter = UIComponents.styledCombo(types);
        typeFilter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        JPanel filterRow = new JPanel(new GridLayout(1, 3, 14, 0));
        filterRow.setOpaque(false);
        filterRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        filterRow.add(UIComponents.formRow("Condition", conditionFilter));
        filterRow.add(UIComponents.formRow("Region",    regionFilter));
        filterRow.add(UIComponents.formRow("Type",      typeFilter));

        JButton applyBtn = UIComponents.primaryButton("Apply Filters");
        applyBtn.setPreferredSize(new Dimension(140, 36));
        applyBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        applyBtn.addActionListener(e -> loadResources());

        conditionFilter.addActionListener(e -> loadResources());
        regionFilter.addActionListener(e -> loadResources());
        typeFilter.addActionListener(e -> loadResources());

        filterCard.add(filterTitle);
        filterCard.add(Box.createVerticalStrut(12));
        filterCard.add(filterRow);
        filterCard.add(Box.createVerticalStrut(12));
        filterCard.add(applyBtn);

        header.add(filterCard);
        main.add(header, BorderLayout.NORTH);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        main.add(scroll, BorderLayout.CENTER);

        add(main, BorderLayout.CENTER);
        loadResources();
    }

    private void loadResources() {
        listPanel.removeAll();

        String selectedCond   = (String) conditionFilter.getSelectedItem();
        String selectedRegion = (String) regionFilter.getSelectedItem();
        String selectedType   = (String) typeFilter.getSelectedItem();

        String condId = condNameToId.getOrDefault(selectedCond, null);
        String region = "All Regions".equals(selectedRegion) ? null : selectedRegion;
        String type   = "All Types".equals(selectedType)   ? null : selectedType;

        // Gather matching resources
        List<Resource> results = new java.util.ArrayList<>();
        if (condId != null) {
            results = db.getResourcesByCondition(condId, region);
        } else {
            // All conditions
            for (MedicalCondition c : db.getAllConditions()) {
                results.addAll(db.getResourcesByCondition(c.getConditionId(), region));
            }
        }

        // Filter by type
        if (type != null) {
            final String t = type;
            results = results.stream()
                .filter(r -> r.getTypeDisplay().equals(t))
                .collect(java.util.stream.Collectors.toList());
        }

        JLabel countLbl = UIComponents.secondaryLabel(results.size() + " resource(s) found");
        countLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        listPanel.add(countLbl);
        listPanel.add(Box.createVerticalStrut(12));

        if (results.isEmpty()) {
            listPanel.add(emptyState("No resources found",
                "Try changing your filters or selecting a different region."));
        } else {
            // Group by type for clarity
            java.util.Map<String, List<Resource>> grouped = new java.util.LinkedHashMap<>();
            for (Resource r : results) {
                grouped.computeIfAbsent(r.getTypeDisplay(), k -> new java.util.ArrayList<>()).add(r);
            }
            for (java.util.Map.Entry<String, List<Resource>> entry : grouped.entrySet()) {
                // Section header
                JLabel sectionLbl = new JLabel(typeIcon(entry.getKey()) + "  " + entry.getKey() + "s");
                sectionLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
                sectionLbl.setForeground(Theme.PRIMARY);
                sectionLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
                sectionLbl.setBorder(BorderFactory.createEmptyBorder(8, 0, 6, 0));
                listPanel.add(sectionLbl);

                for (Resource r : entry.getValue()) {
                    listPanel.add(resourceCard(r));
                    listPanel.add(Box.createVerticalStrut(8));
                }
                listPanel.add(Box.createVerticalStrut(8));
            }
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel resourceCard(Resource res) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
             
                g2.setColor(typeColor(res.getTypeDisplay()));
                g2.fillRoundRect(0, 0, 5, getHeight(), 4, 4);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout(12, 0));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

       
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        // Row 1: name + type badge
        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nameRow.setOpaque(false);
        JLabel nameLbl = new JLabel(res.getName());
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLbl.setForeground(Theme.TEXT_PRIMARY);
        JLabel typeBadge = UIComponents.statusBadge(
            typeIcon(res.getTypeDisplay()) + " " + res.getTypeDisplay(),
            typeBadgeBg(res.getTypeDisplay()),
            typeBadgeFg(res.getTypeDisplay()));
        nameRow.add(nameLbl); nameRow.add(typeBadge);
        nameRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Condition name
        MedicalCondition cond = getCond(res.getConditionId());
        JLabel condLbl = UIComponents.secondaryLabel(
            cond != null ? "For: " + cond.getName() : "");
        condLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Row 2: location + contact pills
        JPanel pillRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pillRow.setOpaque(false);
        pillRow.add(pill("📍 " + res.getLocation() + "  •  " + res.getRegion(),
            new Color(0xECFDF5), Theme.PRIMARY));
        pillRow.add(pill("📞 " + res.getContactInfo(),
            new Color(0xEFF6FF), new Color(0x1D4ED8)));
        pillRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Feedback summary
        List<String> fbs = res.getFeedbackList();
        JPanel fbRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        fbRow.setOpaque(false);
        if (!fbs.isEmpty()) {
            fbRow.add(UIComponents.secondaryLabel(
                "💬 " + fbs.size() + " community feedback" + (fbs.size()>1?"s":"")));
        }
        fbRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(nameRow);
        info.add(Box.createVerticalStrut(2));
        info.add(condLbl);
        info.add(Box.createVerticalStrut(4));
        info.add(pillRow);
        if (!fbs.isEmpty()) { info.add(fbRow); }

        // Right: feedback button
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        JButton fbBtn = UIComponents.secondaryButton("+ Feedback");
        fbBtn.setPreferredSize(new Dimension(110, 30));
        fbBtn.addActionListener(e -> {
            String fb = JOptionPane.showInputDialog(this,
                "Your feedback for " + res.getName() + ":",
                "Add Feedback", JOptionPane.PLAIN_MESSAGE);
            if (fb != null && !fb.isBlank()) {
                res.addFeedback(fb.trim());
                UIComponents.showInfo(this, "Thank you!", "Feedback added.");
                loadResources();
            }
        });
        right.add(fbBtn);

        card.add(info, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    private MedicalCondition getCond(String id) {
        return db.getConditionById(id);
    }

    private String typeIcon(String type) {
        return switch (type) {
            case "Hospital"          -> "🏥";
            case "Doctor"            -> "👨‍⚕️";
            case "Therapist"         -> "🧠";
            case "Specialized School"-> "🏫";
            case "Support Center"    -> "🤝";
            default                  -> "📍";
        };
    }

    private Color typeColor(String type) {
        return switch (type) {
            case "Hospital"          -> new Color(0x0EA5E9);
            case "Doctor"            -> new Color(0x10B981);
            case "Therapist"         -> new Color(0x8B5CF6);
            case "Specialized School"-> new Color(0xF59E0B);
            case "Support Center"    -> new Color(0xEC4899);
            default                  -> Theme.PRIMARY;
        };
    }

    private Color typeBadgeBg(String type) {
        return switch (type) {
            case "Hospital"          -> new Color(0xE0F2FE);
            case "Doctor"            -> new Color(0xD1FAE5);
            case "Therapist"         -> new Color(0xEDE9FE);
            case "Specialized School"-> new Color(0xFEF3C7);
            case "Support Center"    -> new Color(0xFCE7F3);
            default                  -> Theme.PUBLISHED_BG;
        };
    }

    private Color typeBadgeFg(String type) {
        return switch (type) {
            case "Hospital"          -> new Color(0x0369A1);
            case "Doctor"            -> new Color(0x065F46);
            case "Therapist"         -> new Color(0x5B21B6);
            case "Specialized School"-> new Color(0x92400E);
            case "Support Center"    -> new Color(0x9D174D);
            default                  -> Theme.PUBLISHED_FG;
        };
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
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(fg);
        l.setOpaque(false);
        l.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return l;
    }

    private JPanel emptyState(String title, String sub) {
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS)); p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(32, 0, 0, 0));
        JLabel t = UIComponents.subheadLabel(title); t.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel s = UIComponents.secondaryLabel(sub); s.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(t); p.add(Box.createVerticalStrut(4)); p.add(s);
        return p;
    }
}
