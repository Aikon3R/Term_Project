package canvas.dankook.ac.jobmatchapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MyApplicationsActivity extends AppCompatActivity {

    private Button btnBack;
    private LinearLayout layoutApplicationsContainer;
    private String userEmail;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_applications);

        db = FirebaseFirestore.getInstance();
        btnBack = findViewById(R.id.btnBack);
        layoutApplicationsContainer = findViewById(R.id.layoutApplicationsContainer);

        SharedPreferences prefs = getSharedPreferences("JobMatchPrefs", MODE_PRIVATE);
        userEmail = prefs.getString("user_email", "");

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        loadApplications();
    }

    private void loadApplications() {
        layoutApplicationsContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        db.collection("applications")
                .whereEqualTo("candidateEmail", userEmail)
                .get()
                .addOnCompleteListener(task -> {
                    List<Application> apps = new ArrayList<>();
                    if (task.isSuccessful() && task.getResult() != null) {
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            Application app = doc.toObject(Application.class);
                            apps.add(app);
                        }
                    }

                    // Fallback to local repository if empty
                    if (apps.isEmpty()) {
                        for (Application local : ApplicationRepository.getApplications()) {
                            if (local.getCandidateEmail() != null && local.getCandidateEmail().equals(userEmail)) {
                                apps.add(local);
                            }
                        }
                    }

                    if (apps.isEmpty()) {
                        TextView tvEmpty = new TextView(this);
                        tvEmpty.setText("You haven't applied to any jobs yet.");
                        tvEmpty.setPadding(16, 16, 16, 16);
                        layoutApplicationsContainer.addView(tvEmpty);
                        return;
                    }

                    for (Application app : apps) {
                        View itemView = inflater.inflate(R.layout.item_application, layoutApplicationsContainer, false);

                        TextView tvAppJobTitle = itemView.findViewById(R.id.tvAppJobTitle);
                        TextView tvAppCompany = itemView.findViewById(R.id.tvAppCompany);
                        TextView tvAppStatus = itemView.findViewById(R.id.tvAppStatus);
                        TextView tvAppTime = itemView.findViewById(R.id.tvAppTime);

                        tvAppJobTitle.setText(app.getJobTitle());
                        tvAppCompany.setText(app.getCompany());
                        tvAppStatus.setText("Status: " + app.getStatus());
                        tvAppTime.setText("Applied on: " + app.getTimestamp());

                        layoutApplicationsContainer.addView(itemView);
                    }
                });
    }
}
