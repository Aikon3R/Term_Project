package canvas.dankook.ac.jobmatchapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatActivity extends AppCompatActivity {

    private TextView tvChatTitle;
    private EditText etMessageInput;
    private Button btnSendMessage, btnBack;
    private LinearLayout layoutMessagesContainer;
    private ScrollView scrollViewChat;

    private String currentUserName;
    private String chatPartnerName;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        tvChatTitle = findViewById(R.id.tvChatTitle);
        etMessageInput = findViewById(R.id.etMessageInput);
        btnSendMessage = findViewById(R.id.btnSendMessage);
        btnBack = findViewById(R.id.btnBack);
        layoutMessagesContainer = findViewById(R.id.layoutMessagesContainer);
        scrollViewChat = findViewById(R.id.scrollViewChat);

        SharedPreferences prefs = getSharedPreferences("JobMatchPrefs", MODE_PRIVATE);
        currentUserName = prefs.getString("user_name", "User");
        userRole = prefs.getString("user_role", "candidate");

        chatPartnerName = getIntent().getStringExtra("chat_partner_name");
        if (chatPartnerName == null || chatPartnerName.isEmpty()) {
            chatPartnerName = "Chat Partner";
        }

        tvChatTitle.setText("Chat with " + chatPartnerName);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnSendMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String messageText = etMessageInput.getText().toString().trim();
                if (messageText.isEmpty()) {
                    return;
                }

                String timestamp = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
                ChatMessage msg = new ChatMessage(currentUserName, chatPartnerName, messageText, timestamp);
                ChatRepository.addMessage(msg);

                // Send notification to chat partner
                String partnerRole = "employer".equals(userRole) ? "candidate" : "employer";
                AppNotification notif = new AppNotification(
                        "New Message from " + currentUserName + " 💬",
                        messageText,
                        timestamp,
                        partnerRole
                );
                NotificationRepository.addNotification(notif);

                etMessageInput.setText("");
                loadMessages();
            }
        });

        loadMessages();
    }

    private void loadMessages() {
        layoutMessagesContainer.removeAllViews();
        List<ChatMessage> messages = ChatRepository.getMessages(currentUserName, chatPartnerName);

        for (ChatMessage msg : messages) {
            boolean isSentByMe = msg.getSenderName().equals(currentUserName);

            // Container for bubble + timestamp
            LinearLayout messageRow = new LinearLayout(this);
            messageRow.setOrientation(LinearLayout.VERTICAL);

            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            rowParams.setMargins(0, 8, 0, 8);
            rowParams.gravity = isSentByMe ? Gravity.END : Gravity.START;
            messageRow.setLayoutParams(rowParams);

            // Message bubble TextView (no name, just message)
            TextView tvMsg = new TextView(this);
            tvMsg.setText(msg.getMessage());
            tvMsg.setTextSize(15);
            tvMsg.setPadding(24, 16, 24, 16);
            tvMsg.setMaxWidth(800);

            LinearLayout.LayoutParams msgParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            tvMsg.setLayoutParams(msgParams);

            if (isSentByMe) {
                tvMsg.setBackgroundResource(R.drawable.bg_message_sent);
                tvMsg.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            } else {
                tvMsg.setBackgroundResource(R.drawable.bg_message_received);
                tvMsg.setTextColor(ContextCompat.getColor(this, android.R.color.black));
            }

            messageRow.addView(tvMsg);

            // Timestamp TextView below bubble
            TextView tvTime = new TextView(this);
            tvTime.setText(msg.getTimestamp());
            tvTime.setTextSize(11);
            tvTime.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));

            LinearLayout.LayoutParams timeParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            timeParams.setMargins(4, 2, 4, 0);
            timeParams.gravity = isSentByMe ? Gravity.END : Gravity.START;
            tvTime.setLayoutParams(timeParams);

            messageRow.addView(tvTime);

            layoutMessagesContainer.addView(messageRow);
        }

        scrollViewChat.post(new Runnable() {
            @Override
            public void run() {
                scrollViewChat.fullScroll(View.FOCUS_DOWN);
            }
        });
    }
}
