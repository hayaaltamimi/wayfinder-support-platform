package wayfinder.ui.admin;

import wayfinder.data.Database;
import wayfinder.model.*;
import wayfinder.ui.components.UIComponents;
import wayfinder.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AdminPublishedPanel extends JPanel {
    private final Database db = Database.getInstance();
    private final AdminMainWindow nav;
    private JTextField searchField;
    private JPanel listPanel;

    public AdminPublishedPanel(AdminMainWindow nav) {
        this.nav = nav;
        setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout(0, 0));
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JLabel title = UIComponents.sectionTitle("Published Experiences");
        JButton back = UIComponents.secondaryButton("← Dashboard");
        back.setPreferredSize(new Dimension(130, 34));
        back.addActionListener(e -> nav.showDashboard());
        titleRow.add(title, BorderLayout.WEST);
        titleRow.add(back, BorderLayout.EAST);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(titleRow);
        header.add(Box.createVerticalStrut(14));

        // Search
        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        searchField = UIComponents.styledField();
        searchField.putClientProperty("JTextField.placeholderText", "Search by title, author, or content...");
        JButton searchBtn = UIComponents.secondaryButton("Search");
        searchBtn.setPreferredSize(new Dimension(90, 34));
        searchBtn.addActionListener(e -> loadList());
        searchField.addActionListener(e -> loadList());
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchBtn, BorderLayout.EAST);
        header.add(searchRow);
        header.add(Box.createVerticalStrut(16));

        add(header, BorderLayout.NORTH);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);

        loadList();
    }

    private void loadList() {
        listPanel.removeAll();
        String kw = searchField.getText().trim().toLowerCase();
        List<Experience> filtered = db.getAllPublishedExperiences().stream()
            .filter(e -> kw.isBlank() || e.getTitle().toLowerCase().contains(kw)
                || e.getAuthorName().toLowerCase().contains(kw)
                || e.getContent().toLowerCase().contains(kw))
            .toList();

        JLabel cnt = UIComponents.secondaryLabel(filtered.size() + " published experience(s)");
        cnt.setAlignmentX(Component.LEFT_ALIGNMENT);
        listPanel.add(cnt);
        listPanel.add(Box.createVerticalStrut(10));

        if (filtered.isEmpty()) {
            JLabel empty = UIComponents.secondaryLabel("No results match your search.");
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            listPanel.add(empty);
        } else {
            for (Experience exp : filtered) {
                listPanel.add(publishedCard(exp));
                listPanel.add(Box.createVerticalStrut(8));
            }
        }
        listPanel.revalidate(); listPanel.repaint();
    }

    private JPanel publishedCard(Experience exp) {
        JPanel card = UIComponents.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        JLabel titleL = UIComponents.subheadLabel(exp.getTitle());
        JLabel badge  = UIComponents.statusBadge("Published", Theme.PUBLISHED_BG, Theme.PUBLISHED_FG);
        topRow.add(titleL, BorderLayout.WEST);
        topRow.add(badge, BorderLayout.EAST);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        MedicalCondition cond = db.getConditionById(exp.getConditionId());
        String condName = cond != null ? cond.getName() : "?";
        JLabel meta = UIComponents.secondaryLabel(
            "👤 " + exp.getAuthorName() + "  •  " + condName + "  •  📍 " + exp.getRegion() +
            "  •  " + exp.getSubmittedAt().toString().substring(0, 10));
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton removeBtn = UIComponents.dangerButton("Remove");
        removeBtn.setPreferredSize(new Dimension(90, 28));
        removeBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        removeBtn.addActionListener(e -> {
            if (UIComponents.confirmDialog(this, "Remove Experience",
                "Remove \"" + exp.getTitle() + "\" from the platform?\nThis cannot be undone.")) {
                db.deleteExperience(exp.getExperienceId());
                UIComponents.showInfo(this, "Removed", "Experience removed from the platform.");
                refresh();
            }
        });

        card.add(topRow); card.add(Box.createVerticalStrut(4));
        card.add(meta);   card.add(Box.createVerticalStrut(6));
        card.add(removeBtn);
        return card;
    }

    private void refresh() {
        removeAll();
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        buildUI();
        revalidate(); repaint();
    }
}
