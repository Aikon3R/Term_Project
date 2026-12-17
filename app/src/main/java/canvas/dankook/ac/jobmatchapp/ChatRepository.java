package canvas.dankook.ac.jobmatchapp;

import java.util.ArrayList;
import java.util.List;

public class ChatRepository {
    private static List<ChatMessage> messageList = null;

    public static synchronized List<ChatMessage> getMessages(String user1, String user2) {
        if (messageList == null) {
            messageList = new ArrayList<>();
        }
        List<ChatMessage> chat = new ArrayList<>();
        for (ChatMessage msg : messageList) {
            boolean betweenUsers = (msg.getSenderName().equals(user1) && msg.getReceiverName().equals(user2)) ||
                                   (msg.getSenderName().equals(user2) && msg.getReceiverName().equals(user1));
            if (betweenUsers) {
                chat.add(msg);
            }
        }
        return chat;
    }

    public static synchronized List<ChatMessage> getAllMessages() {
        if (messageList == null) {
            messageList = new ArrayList<>();
        }
        return messageList;
    }

    public static synchronized void addMessage(ChatMessage message) {
        if (messageList == null) {
            messageList = new ArrayList<>();
        }
        messageList.add(message);
    }
}
