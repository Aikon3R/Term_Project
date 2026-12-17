package canvas.dankook.ac.jobmatchapp;

import java.util.ArrayList;
import java.util.List;

public class NotificationRepository {
    private static List<AppNotification> notificationList = null;
    private static boolean employerHasUnread = false;
    private static boolean candidateHasUnread = false;

    public static synchronized List<AppNotification> getNotifications(String role) {
        if (notificationList == null) {
            notificationList = new ArrayList<>();
        }
        List<AppNotification> filtered = new ArrayList<>();
        for (AppNotification notif : notificationList) {
            if (role == null || role.equals(notif.getRecipientRole())) {
                filtered.add(notif);
            }
        }
        return filtered;
    }

    public static synchronized void addNotification(AppNotification notification) {
        if (notificationList == null) {
            notificationList = new ArrayList<>();
        }
        notificationList.add(0, notification);
        if ("employer".equals(notification.getRecipientRole())) {
            employerHasUnread = true;
        } else if ("candidate".equals(notification.getRecipientRole())) {
            candidateHasUnread = true;
        }
    }

    public static synchronized boolean hasUnread(String role) {
        List<AppNotification> notifs = getNotifications(role);
        if (notifs.isEmpty()) {
            return false;
        }
        if ("employer".equals(role)) {
            return employerHasUnread;
        } else if ("candidate".equals(role)) {
            return candidateHasUnread;
        }
        return false;
    }

    public static synchronized void markAllAsRead(String role) {
        if ("employer".equals(role)) {
            employerHasUnread = false;
        } else if ("candidate".equals(role)) {
            candidateHasUnread = false;
        }
    }
}
