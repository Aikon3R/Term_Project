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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ChatListActivity extends AppCompatActivity {

    private Button btnBack;
    private LinearLayout layoutChatsContainer;
    private String currentUserName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);

        btnBack = findViewById(R.id.btnBack);
        layoutChatsContainer = findViewById(R.id.layoutChatsContainer);

        SharedPreferences prefs = getSharedPreferences("JobMatchPrefs", MODE_PRIVATE);
        currentUserName = prefs.getString("user_name", "User");

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        loadChats();
    }

    private void loadChats() {
        layoutChatsContainer.removeAllViews();

        // Get all unique chat partners for current user
        Set<String> partners = new HashSet<>();
        // To fetch all messages, we can inspect ChatRepository messages or add a helper method in ChatRepository
        List<ChatMessage> allMessages = ChatRepository.getAllMessages();
        for (ChatMessage msg : allMessages) {
            if (msg.getSenderName().equals(currentUserName)) {
                partners.add(msg.getReceiverName());
            } else if (msg.getReceiverName().equals(currentUserName)) {
                partners.add(msg.getSenderName());
            }
        }

        if (partners.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No active chats yet.\nConnect with candidates or employers to start messaging!");
            tvEmpty.setPadding(16, 24, 16, 16);
            tvEmpty.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            layoutChatsContainer.addView(tvEmpty);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (String partner : partners) {
            View itemView = inflater.inflate(android.R.layout.simple_list_item_1, layoutChatsContainer, false);
            TextView tvItem = itemView.findViewById(android.R.id.text1);
            tvItem.setText("💬 Chat with " + partner);
            tvItem.setPadding(20, 24, 20, 24);
            tvItem.setTextSize(16);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(ChatListActivity.this, ChatActivity.class);
                    intent.putExtra("chat_partner_name", partner);
                    startActivity(intent);
                }
            });

            layoutChatsContainer.addView(itemView);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadChats();
    }
}
