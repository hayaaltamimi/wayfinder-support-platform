package wayfinder.model;

import java.util.ArrayList;
import java.util.List;

public class MedicalCondition {
    private String conditionId;
    private String name;
    private String description;
    private String category;
    private List<String> tags;

    public MedicalCondition(String conditionId, String name, String description, String category) {
        this.conditionId = conditionId;
        this.name = name;
        this.description = description;
        this.category = category;
        this.tags = new ArrayList<>();
    }

    public String getConditionId() { return conditionId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public List<String> getTags() { return tags; }

    public void addTag(String tag) { tags.add(tag); }

    public boolean matchesKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) return true;
        String kw = keyword.toLowerCase();
        return name.toLowerCase().contains(kw)
            || description.toLowerCase().contains(kw)
            || category.toLowerCase().contains(kw)
            || tags.stream().anyMatch(t -> t.toLowerCase().contains(kw));
    }

    @Override
    public String toString() { return name; }
}
