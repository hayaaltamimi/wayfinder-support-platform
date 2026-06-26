package wayfinder.model;

import java.util.Date;

public class Experience {

    public enum Status {
        PENDING, PUBLISHED, REJECTED, NEEDS_MODIFICATION
    }

    private String experienceId;
    private String conditionId;
    private String authorId;
    private String authorName;
    private String title;
    private String content;
    private String region;
    private int rating; // 1-5
    private Status status;
    private Date submittedAt;
    private Date updatedAt;
    private String adminNote;

    public Experience(String experienceId, String conditionId, String authorId,
                      String authorName, String title, String content, String region, int rating) {
        this.experienceId = experienceId;
        this.conditionId = conditionId;
        this.authorId = authorId;
        this.authorName = authorName;
        this.title = title;
        this.content = content;
        this.region = region;
        this.rating = rating;
        this.status = Status.PENDING;
        this.submittedAt = new Date();
        this.updatedAt = new Date();
        this.adminNote = "";
    }

    // Getters
    public String getExperienceId() { return experienceId; }
    public String getConditionId() { return conditionId; }
    public String getAuthorId() { return authorId; }
    public String getAuthorName() { return authorName; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getRegion() { return region; }
    public int getRating() { return rating; }
    public Status getStatus() { return status; }
    public Date getSubmittedAt() { return submittedAt; }
    public Date getUpdatedAt() { return updatedAt; }
    public String getAdminNote() { return adminNote; }

    // Setters
    public void setStatus(Status status) {
        this.status = status;
        this.updatedAt = new Date();
    }
    public void setTitle(String title) { this.title = title; }
    public void setContent(String content) { this.content = content; }
    public void setRegion(String region) { this.region = region; }
    public void setRating(int rating) { this.rating = rating; }
    public void setAdminNote(String adminNote) { this.adminNote = adminNote; }

    public String getStatusDisplay() {
        return switch (status) {
            case PENDING -> "Pending Review";
            case PUBLISHED -> "Published";
            case REJECTED -> "Rejected";
            case NEEDS_MODIFICATION -> "Needs Modification";
        };
    }

    @Override
    public String toString() { return title + " by " + authorName; }
}
