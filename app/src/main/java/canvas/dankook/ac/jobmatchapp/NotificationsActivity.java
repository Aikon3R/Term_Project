package canvas.dankook.ac.jobmatchapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class NotificationsActivity extends AppCompatActivity {

    private Button btnBack;
    private LinearLayout layoutNotificationsContainer;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        btnBack = findViewById(R.id.btnBack);
        layoutNotificationsContainer = findViewById(R.id.layoutNotificationsContainer);

        SharedPreferences prefs = getSharedPreferences("JobMatchPrefs", MODE_PRIVATE);
        userRole = prefs.getString("user_role", "candidate");

        // Mark all notifications as read when opening notifications screen
        NotificationRepository.markAllAsRead(userRole);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        loadNotifications();
    }

    private void loadNotifications() {
        layoutNotificationsContainer.removeAllViews();
        List<AppNotification> notifs = NotificationRepository.getNotifications(userRole);

        if (notifs.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No notifications yet.");
            tvEmpty.setPadding(16, 16, 16, 16);
            layoutNotificationsContainer.addView(tvEmpty);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (AppNotification notif : notifs) {
            View itemView = inflater.inflate(R.layout.item_notification, layoutNotificationsContainer, false);

            TextView tvNotifTitle = itemView.findViewById(R.id.tvNotifTitle);
            TextView tvNotifBody = itemView.findViewById(R.id.tvNotifBody);
            TextView tvNotifTime = itemView.findViewById(R.id.tvNotifTime);

            tvNotifTitle.setText(notif.getTitle());
            tvNotifBody.setText(notif.getMessage());
            tvNotifTime.setText(notif.getTimestamp());

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String title = notif.getTitle();
                    String msg = notif.getMessage();
                    String partnerName = null;

                    if (title.contains("New Message from")) {
                        partnerName = title.replace("New Message from", "").replace("💬", "").trim();
                    } else if (title.contains("Employer Interest")) {
                        int idx = msg.indexOf("showed interest");
                        if (idx > 0) {
                            partnerName = msg.substring(0, idx).trim();
                        }
                    } else if (msg != null && msg.contains("applied for your vacancy")) {
                        int idx = msg.indexOf(" applied for your vacancy");
                        if (idx > 0) {
                            partnerName = msg.substring(0, idx).trim();
                        }
                    }

                    if (partnerName != null && !partnerName.isEmpty()) {
                        Intent intent = new Intent(NotificationsActivity.this, ChatActivity.class);
                        intent.putExtra("chat_partner_name", partnerName);
                        startActivity(intent);
                    }
                }
            });

            layoutNotificationsContainer.addView(itemView);
        }
    }
}
