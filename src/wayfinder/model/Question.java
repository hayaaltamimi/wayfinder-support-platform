package wayfinder.model;

import java.util.Date;

public class Question {

    public enum Status {
        PENDING, ANSWERED, FLAGGED
    }

    private String questionId;
    private String userId;
    private String conditionId;
    private String questionText;
    private String answer;
    private Status status;
    private Date askedAt;
    private boolean flagged;
    private String flagReason;

    public Question(String questionId, String userId, String conditionId, String questionText) {
        this.questionId = questionId;
        this.userId = userId;
        this.conditionId = conditionId;
        this.questionText = questionText;
        this.status = Status.PENDING;
        this.askedAt = new Date();
        this.flagged = false;
        this.flagReason = "";
    }

    public String getQuestionId() { return questionId; }
    public String getUserId() { return userId; }
    public String getConditionId() { return conditionId; }
    public String getQuestionText() { return questionText; }
    public String getAnswer() { return answer; }
    public Status getStatus() { return status; }
    public Date getAskedAt() { return askedAt; }
    public boolean isFlagged() { return flagged; }
    public String getFlagReason() { return flagReason; }

    public void setAnswer(String answer) {
        this.answer = answer;
        this.status = Status.ANSWERED;
    }

    public void setFlagged(boolean flagged, String reason) {
        this.flagged = flagged;
        this.flagReason = reason;
        if (flagged) this.status = Status.FLAGGED;
    }

    public void setStatus(Status status) { this.status = status; }

    @Override
    public String toString() { return questionText; }
}
