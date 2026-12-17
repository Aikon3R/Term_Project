package canvas.dankook.ac.jobmatchapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class PostCandidateIntroActivity extends AppCompatActivity {

    private EditText etHeadline, etSkills, etBio;
    private Button btnSubmitIntro, btnBack;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_candidate_intro);

        db = FirebaseFirestore.getInstance();

        etHeadline = findViewById(R.id.etHeadline);
        etSkills = findViewById(R.id.etSkills);
        etBio = findViewById(R.id.etBio);
        btnSubmitIntro = findViewById(R.id.btnSubmitIntro);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnSubmitIntro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String headline = etHeadline.getText().toString().trim();
                String skills = etSkills.getText().toString().trim();
                String bio = etBio.getText().toString().trim();

                if (headline.isEmpty() || skills.isEmpty() || bio.isEmpty()) {
                    Toast.makeText(PostCandidateIntroActivity.this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                SharedPreferences prefs = getSharedPreferences("JobMatchPrefs", MODE_PRIVATE);
                String name = prefs.getString("user_name", "Candidate");
                String email = prefs.getString("user_email", "candidate@email.com");

                CandidateIntro intro = new CandidateIntro(name, email, headline, skills, bio);

                // Save candidate intro to Cloud Firestore collection "candidate_intros"
                db.collection("candidate_intros")
                        .add(intro)
                        .addOnSuccessListener(documentReference -> {
                            CandidateIntroRepository.addIntro(intro);
                            Toast.makeText(PostCandidateIntroActivity.this, "Candidate intro published successfully to Firestore!", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            // Fallback to local repo and show exact Firestore error
                            CandidateIntroRepository.addIntro(intro);
                            Toast.makeText(PostCandidateIntroActivity.this, "Firestore error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            finish();
                        });
            }
        });
    }
}
