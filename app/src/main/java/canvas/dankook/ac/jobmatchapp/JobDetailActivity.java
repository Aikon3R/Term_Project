package canvas.dankook.ac.jobmatchapp;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class JobDetailActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 101;
    private static final int PICK_FILE_REQUEST_CODE = 102;

    private TextView tvDetailTitle, tvDetailCompany, tvDetailLocation, tvDetailDescription, tvSelectedFileName;
    private Button btnSelectCv, btnApply, btnChatPublisher, btnBack;
    private Job job;
    private String selectedCvFileName = "No CV file selected";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_detail);

        tvDetailTitle = findViewById(R.id.tvDetailTitle);
        tvDetailCompany = findViewById(R.id.tvDetailCompany);
        tvDetailLocation = findViewById(R.id.tvDetailLocation);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        tvSelectedFileName = findViewById(R.id.tvSelectedFileName);
        btnSelectCv = findViewById(R.id.btnSelectCv);
        btnApply = findViewById(R.id.btnApply);
        btnChatPublisher = findViewById(R.id.btnChatPublisher);
        btnBack = findViewById(R.id.btnBack);

        // Request notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_REQUEST_CODE);
            }
        }

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        job = (Job) getIntent().getSerializableExtra("job_item");
        if (job != null) {
            tvDetailTitle.setText(job.getTitle());
            tvDetailCompany.setText(job.getCompany());
            tvDetailLocation.setText(job.getLocation());
            tvDetailDescription.setText(job.getDescription());
        }

        btnSelectCv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("*/*");
                String[] mimeTypes = {"application/pdf", "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "text/plain"};
                intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
                startActivityForResult(Intent.createChooser(intent, "Select CV Document"), PICK_FILE_REQUEST_CODE);
            }
        });

        btnApply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences prefs = getSharedPreferences("JobMatchPrefs", MODE_PRIVATE);
                String candidateName = prefs.getString("user_name", "A candidate");
                String candidateEmail = prefs.getString("user_email", "candidate@email.com");
                String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

                if (job != null) {
                    Application app = new Application(
                            candidateName,
                            candidateEmail,
                            job.getTitle(),
                            job.getCompany(),
                            selectedCvFileName,
                            "Pending",
                            timestamp
                    );
                    ApplicationRepository.addApplication(app);

                    FirebaseFirestore.getInstance().collection("applications")
                            .add(app);

                    AppNotification notification = new AppNotification(
                            "New Job Application! 💼",
                            candidateName + " applied with CV File: [" + selectedCvFileName + "] for vacancy: " + job.getTitle(),
                            timestamp,
                            "employer"
                    );
                    NotificationRepository.addNotification(notification);

                    NotificationHelper.showApplicationNotification(JobDetailActivity.this, candidateName, job.getTitle());
                }

                Toast.makeText(JobDetailActivity.this, "Application & CV submitted successfully! Notification sent to publisher.", Toast.LENGTH_LONG).show();
            }
        });

        btnChatPublisher.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (job != null) {
                    Intent intent = new Intent(JobDetailActivity.this, ChatActivity.class);
                    intent.putExtra("chat_partner_name", job.getCompany());
                    startActivity(intent);
                }
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                String fileName = getFileName(uri);
                selectedCvFileName = fileName != null ? fileName : "Attached CV Document";
                tvSelectedFileName.setText("Selected CV: " + selectedCvFileName);
                Toast.makeText(this, "CV file attached: " + selectedCvFileName, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme() != null && uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (index != -1) {
                        result = cursor.getString(index);
                    }
                }
            } catch (Exception ignored) {}
        }
        if (result == null) {
            result = uri.getPath();
            if (result != null) {
                int cut = result.lastIndexOf('/');
                if (cut != -1) {
                    result = result.substring(cut + 1);
                }
            }
        }
        return result;
    }
}
