package canvas.dankook.ac.jobmatchapp;

import java.io.Serializable;

public class ChatMessage implements Serializable {
    private String senderName;
    private String receiverName;
    private String message;
    private String timestamp;

    public ChatMessage(String senderName, String receiverName, String message, String timestamp) {
        this.senderName = senderName;
        this.receiverName = receiverName;
        this.message = message;
        this.timestamp = timestamp;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public String getMessage() {
        return message;
    }

    public String getTimestamp() {
        return timestamp;
    }
}
