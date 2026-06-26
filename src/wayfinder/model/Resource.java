package wayfinder.model;

import java.util.ArrayList;
import java.util.List;

public class Resource {

    public enum ResourceType {
        DOCTOR, HOSPITAL, THERAPIST, SCHOOL, SUPPORT_CENTER
    }

    private String resourceId;
    private String conditionId;
    private String name;
    private ResourceType type;
    private String location;
    private String region;
    private String contactInfo;
    private List<String> feedbackList;

    public Resource(String resourceId, String conditionId, String name,
                    ResourceType type, String location, String region, String contactInfo) {
        this.resourceId = resourceId;
        this.conditionId = conditionId;
        this.name = name;
        this.type = type;
        this.location = location;
        this.region = region;
        this.contactInfo = contactInfo;
        this.feedbackList = new ArrayList<>();
    }

    public String getResourceId() { return resourceId; }
    public String getConditionId() { return conditionId; }
    public String getName() { return name; }
    public ResourceType getType() { return type; }
    public String getLocation() { return location; }
    public String getRegion() { return region; }
    public String getContactInfo() { return contactInfo; }
    public List<String> getFeedbackList() { return feedbackList; }

    public void addFeedback(String feedback) { feedbackList.add(feedback); }

    public String getTypeDisplay() {
        return switch (type) {
            case DOCTOR -> "Doctor";
            case HOSPITAL -> "Hospital";
            case THERAPIST -> "Therapist";
            case SCHOOL -> "Specialized School";
            case SUPPORT_CENTER -> "Support Center";
        };
    }

    @Override
    public String toString() { return name + " (" + getTypeDisplay() + ") — " + region; }
}
