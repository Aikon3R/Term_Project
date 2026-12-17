package canvas.dankook.ac.jobmatchapp;

import java.io.Serializable;

public class AppNotification implements Serializable {
    private String title;
    private String message;
    private String timestamp;
    private String recipientRole; // "employer" or "candidate"

    public AppNotification(String title, String message, String timestamp, String recipientRole) {
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.recipientRole = recipientRole;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getRecipientRole() {
        return recipientRole;
    }
}
