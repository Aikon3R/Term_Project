package canvas.dankook.ac.jobmatchapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class PostJobActivity extends AppCompatActivity {

    private EditText etJobTitle, etCompany, etLocation, etDescription;
    private Button btnSubmitJob;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_job);

        db = FirebaseFirestore.getInstance();

        etJobTitle = findViewById(R.id.etJobTitle);
        etCompany = findViewById(R.id.etCompany);
        etLocation = findViewById(R.id.etLocation);
        etDescription = findViewById(R.id.etDescription);
        btnSubmitJob = findViewById(R.id.btnSubmitJob);

        btnSubmitJob.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = etJobTitle.getText().toString().trim();
                String company = etCompany.getText().toString().trim();
                String location = etLocation.getText().toString().trim();
                String description = etDescription.getText().toString().trim();

                if (title.isEmpty() || company.isEmpty() || location.isEmpty() || description.isEmpty()) {
                    Toast.makeText(PostJobActivity.this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                Job newJob = new Job(title, company, location, description);

                // Save job vacancy to Cloud Firestore collection "jobs"
                db.collection("jobs")
                        .add(newJob)
                        .addOnSuccessListener(documentReference -> {
                            JobRepository.addJob(newJob);
                            Toast.makeText(PostJobActivity.this, "Vacancy posted successfully to Firestore!", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            // Fallback to local repo and show exact Firestore error
                            JobRepository.addJob(newJob);
                            Toast.makeText(PostJobActivity.this, "Firestore error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            finish();
                        });
            }
        });
    }
}
