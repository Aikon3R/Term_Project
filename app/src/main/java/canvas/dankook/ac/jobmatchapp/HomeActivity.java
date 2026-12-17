package canvas.dankook.ac.jobmatchapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private TextView tvWelcome, tvSectionTitle;
    private Button btnLogout, btnPostJob, btnPostIntro, btnViewNotifications, btnMenu;
    private EditText etSearchJobs;
    private LinearLayout layoutJobsContainer;
    private DrawerLayout drawerLayout;
    private NavigationView navView;
    private String userRole, userName, userEmail;
    private FirebaseFirestore db;

    private List<Job> cachedJobList = new ArrayList<>();
    private List<CandidateIntro> cachedIntroList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        db = FirebaseFirestore.getInstance();

        tvWelcome = findViewById(R.id.tvWelcome);
        tvSectionTitle = findViewById(R.id.tvSectionTitle);
        btnLogout = findViewById(R.id.btnLogout);
        btnPostJob = findViewById(R.id.btnPostJob);
        btnPostIntro = findViewById(R.id.btnPostIntro);
        btnViewNotifications = findViewById(R.id.btnViewNotifications);
        btnMenu = findViewById(R.id.btnMenu);
        etSearchJobs = findViewById(R.id.etSearchJobs);
        layoutJobsContainer = findViewById(R.id.layoutJobsContainer);
        drawerLayout = findViewById(R.id.drawerLayout);
        navView = findViewById(R.id.navView);

        userName = getIntent().getStringExtra("user_name");
        userRole = getIntent().getStringExtra("user_role");
        userEmail = getIntent().getStringExtra("user_email");

        SharedPreferences prefs = getSharedPreferences("JobMatchPrefs", MODE_PRIVATE);
        if (userName == null || userName.isEmpty() || userRole == null) {
            userName = prefs.getString("user_name", "User");
            userRole = prefs.getString("user_role", "candidate");
            userEmail = prefs.getString("user_email", "user@email.com");
        }

        if ("employer".equals(userRole)) {
            tvWelcome.setText("Welcome, Employer " + userName);
            tvSectionTitle.setText("Candidate Intros (Applicant Pool)");
            btnPostJob.setVisibility(View.VISIBLE);
            btnPostIntro.setVisibility(View.GONE);
            btnViewNotifications.setVisibility(View.VISIBLE);
            etSearchJobs.setHint("Search candidates by name, headline, or skills...");
        } else {
            tvWelcome.setText("Welcome, " + userName);
            tvSectionTitle.setText("Available Job Offers");
            btnPostJob.setVisibility(View.GONE);
            btnPostIntro.setVisibility(View.VISIBLE);
            btnViewNotifications.setVisibility(View.VISIBLE);
            etSearchJobs.setHint("Search jobs by title, company, or location...");
        }

        View headerView = navView.getHeaderView(0);
        TextView navHeaderName = headerView.findViewById(R.id.navHeaderName);
        TextView navHeaderEmail = headerView.findViewById(R.id.navHeaderEmail);
        navHeaderName.setText(userName);
        navHeaderEmail.setText(userEmail);

        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });

        navView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                drawerLayout.closeDrawer(GravityCompat.START);
                int id = item.getItemId();
                if (id == R.id.nav_applications) {
                    Intent intent = new Intent(HomeActivity.this, MyApplicationsActivity.class);
                    startActivity(intent);
                    return true;
                } else if (id == R.id.nav_chats) {
                    Intent intent = new Intent(HomeActivity.this, ChatListActivity.class);
                    startActivity(intent);
                    return true;
                } else if (id == R.id.nav_edit_profile) {
                    Intent intent = new Intent(HomeActivity.this, EditProfileActivity.class);
                    startActivity(intent);
                    return true;
                } else if (id == R.id.nav_logout) {
                    performLogout();
                    return true;
                }
                return false;
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogout();
            }
        });

        btnPostJob.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, PostJobActivity.class);
                startActivity(intent);
            }
        });

        btnPostIntro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, PostCandidateIntroActivity.class);
                startActivity(intent);
            }
        });

        btnViewNotifications.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, NotificationsActivity.class);
                startActivity(intent);
            }
        });

        etSearchJobs.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterList(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void performLogout() {
        FirebaseAuth.getInstance().signOut();
        SharedPreferences prefs = getSharedPreferences("JobMatchPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();

        Intent intent = new Intent(HomeActivity.this, LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("JobMatchPrefs", MODE_PRIVATE);
        userName = prefs.getString("user_name", userName);
        if ("employer".equals(userRole)) {
            tvWelcome.setText("Welcome, Employer " + userName);
        } else {
            tvWelcome.setText("Welcome, " + userName);
        }
        View headerView = navView.getHeaderView(0);
        TextView navHeaderName = headerView.findViewById(R.id.navHeaderName);
        navHeaderName.setText(userName);

        View viewNotificationBadge = findViewById(R.id.viewNotificationBadge);
        if (NotificationRepository.hasUnread(userRole)) {
            viewNotificationBadge.setVisibility(View.VISIBLE);
        } else {
            viewNotificationBadge.setVisibility(View.GONE);
        }

        loadDataForRole();
    }

    private void loadDataForRole() {
        if ("employer".equals(userRole)) {
            db.collection("candidate_intros").get()
                    .addOnCompleteListener(task -> {
                        cachedIntroList.clear();
                        if (task.isSuccessful() && task.getResult() != null) {
                            for (QueryDocumentSnapshot doc : task.getResult()) {
                                CandidateIntro intro = doc.toObject(CandidateIntro.class);
                                cachedIntroList.add(intro);
                            }
                        }

                        List<CandidateIntro> localIntros = CandidateIntroRepository.getIntros();
                        for (CandidateIntro local : localIntros) {
                            boolean exists = false;
                            for (CandidateIntro remote : cachedIntroList) {
                                if (remote.getCandidateEmail() != null && remote.getCandidateEmail().equals(local.getCandidateEmail()) &&
                                    remote.getHeadline() != null && remote.getHeadline().equals(local.getHeadline())) {
                                    exists = true;
                                    break;
                                }
                            }
                            if (!exists) {
                                cachedIntroList.add(local);
                            }
                        }

                        displayFilteredIntros(cachedIntroList);
                    });
        } else {
            db.collection("jobs").get()
                    .addOnCompleteListener(task -> {
                        cachedJobList.clear();
                        if (task.isSuccessful() && task.getResult() != null) {
                            for (QueryDocumentSnapshot doc : task.getResult()) {
                                Job job = doc.toObject(Job.class);
                                cachedJobList.add(job);
                            }
                        }

                        List<Job> localJobs = JobRepository.getJobs();
                        for (Job local : localJobs) {
                            boolean exists = false;
                            for (Job remote : cachedJobList) {
                                if (remote.getTitle() != null && remote.getTitle().equals(local.getTitle()) &&
                                    remote.getCompany() != null && remote.getCompany().equals(local.getCompany())) {
                                    exists = true;
                                    break;
                                }
                            }
                            if (!exists) {
                                cachedJobList.add(local);
                            }
                        }

                        displayFilteredJobs(cachedJobList);
                    });
        }
    }

    private void filterList(String query) {
        String lowerQuery = query.toLowerCase().trim();
        if ("employer".equals(userRole)) {
            List<CandidateIntro> filtered = new ArrayList<>();
            for (CandidateIntro intro : cachedIntroList) {
                if ((intro.getCandidateName() != null && intro.getCandidateName().toLowerCase().contains(lowerQuery)) ||
                    (intro.getHeadline() != null && intro.getHeadline().toLowerCase().contains(lowerQuery)) ||
                    (intro.getSkills() != null && intro.getSkills().toLowerCase().contains(lowerQuery))) {
                    filtered.add(intro);
                }
            }
            displayFilteredIntros(filtered);
        } else {
            List<Job> filtered = new ArrayList<>();
            for (Job job : cachedJobList) {
                if ((job.getTitle() != null && job.getTitle().toLowerCase().contains(lowerQuery)) ||
                    (job.getCompany() != null && job.getCompany().toLowerCase().contains(lowerQuery)) ||
                    (job.getLocation() != null && job.getLocation().toLowerCase().contains(lowerQuery))) {
                    filtered.add(job);
                }
            }
            displayFilteredJobs(filtered);
        }
    }

    private void displayFilteredJobs(List<Job> jobList) {
        layoutJobsContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (Job job : jobList) {
            View itemView = inflater.inflate(R.layout.item_job, layoutJobsContainer, false);

            TextView tvJobTitle = itemView.findViewById(R.id.tvJobTitle);
            TextView tvCompany = itemView.findViewById(R.id.tvCompany);
            TextView tvLocation = itemView.findViewById(R.id.tvLocation);

            tvJobTitle.setText(job.getTitle());
            tvCompany.setText(job.getCompany());
            tvLocation.setText(job.getLocation());

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, JobDetailActivity.class);
                    intent.putExtra("job_item", job);
                    startActivity(intent);
                }
            });

            layoutJobsContainer.addView(itemView);
        }
    }

    private void displayFilteredIntros(List<CandidateIntro> intros) {
        layoutJobsContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (CandidateIntro intro : intros) {
            View itemView = inflater.inflate(R.layout.item_candidate_intro, layoutJobsContainer, false);

            TextView tvIntroHeadline = itemView.findViewById(R.id.tvIntroHeadline);
            TextView tvIntroName = itemView.findViewById(R.id.tvIntroName);
            TextView tvIntroSkills = itemView.findViewById(R.id.tvIntroSkills);

            tvIntroHeadline.setText(intro.getHeadline());
            tvIntroName.setText(intro.getCandidateName() + " (" + intro.getCandidateEmail() + ")");
            tvIntroSkills.setText("Skills: " + intro.getSkills());

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, CandidateDetailActivity.class);
                    intent.putExtra("candidate_intro", intro);
                    startActivity(intent);
                }
            });

            layoutJobsContainer.addView(itemView);
        }
    }
}
