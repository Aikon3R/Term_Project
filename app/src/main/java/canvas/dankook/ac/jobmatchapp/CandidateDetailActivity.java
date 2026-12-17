package canvas.dankook.ac.jobmatchapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CandidateDetailActivity extends AppCompatActivity {

    private TextView tvDetailCandidateName, tvDetailCandidateEmail, tvDetailCandidateHeadline, tvDetailCandidateSkills, tvDetailCandidateBio;
    private Button btnShowInterest, btnStartChat, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_candidate_detail);

        tvDetailCandidateName = findViewById(R.id.tvDetailCandidateName);
        tvDetailCandidateEmail = findViewById(R.id.tvDetailCandidateEmail);
        tvDetailCandidateHeadline = findViewById(R.id.tvDetailCandidateHeadline);
        tvDetailCandidateSkills = findViewById(R.id.tvDetailCandidateSkills);
        tvDetailCandidateBio = findViewById(R.id.tvDetailCandidateBio);
        btnShowInterest = findViewById(R.id.btnShowInterest);
        btnStartChat = findViewById(R.id.btnStartChat);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        CandidateIntro intro = (CandidateIntro) getIntent().getSerializableExtra("candidate_intro");
        if (intro != null) {
            tvDetailCandidateName.setText(intro.getCandidateName());
            tvDetailCandidateEmail.setText(intro.getCandidateEmail());
            tvDetailCandidateHeadline.setText(intro.getHeadline());
            tvDetailCandidateSkills.setText("Skills: " + intro.getSkills());
            tvDetailCandidateBio.setText(intro.getBio());
        }

        btnShowInterest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (intro != null) {
                    SharedPreferences prefs = getSharedPreferences("JobMatchPrefs", MODE_PRIVATE);
                    String employerName = prefs.getString("user_name", "An employer");

                    String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
                    AppNotification notif = new AppNotification(
                            "Employer Interest! 🤝",
                            employerName + " showed interest in your intro: \"" + intro.getHeadline() + "\". They want to connect!",
                            timestamp,
                            "candidate"
                    );
                    NotificationRepository.addNotification(notif);

                    Toast.makeText(CandidateDetailActivity.this, "Interest sent to " + intro.getCandidateName() + "!", Toast.LENGTH_LONG).show();
                }
            }
        });

        btnStartChat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (intro != null) {
                    Intent intent = new Intent(CandidateDetailActivity.this, ChatActivity.class);
                    intent.putExtra("chat_partner_name", intro.getCandidateName());
                    startActivity(intent);
                }
            }
        });
    }
}
