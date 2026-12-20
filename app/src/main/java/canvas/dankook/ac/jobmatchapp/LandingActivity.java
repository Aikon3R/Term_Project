package canvas.dankook.ac.jobmatchapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class LandingActivity extends AppCompatActivity {

    private Button btnLoginLanding, btnRegisterLanding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Stay logged in: skip the landing screen if a session already exists
        SharedPreferences prefs = getSharedPreferences("JobMatchPrefs", MODE_PRIVATE);
        if (FirebaseAuth.getInstance().getCurrentUser() != null && prefs.getBoolean("is_logged_in", false)) {
            Intent home = new Intent(LandingActivity.this, HomeActivity.class);
            home.putExtra("user_name", prefs.getString("user_name", "User"));
            home.putExtra("user_email", prefs.getString("user_email", ""));
            home.putExtra("user_role", prefs.getString("user_role", "candidate"));
            startActivity(home);
            finish();
            return;
        }

        setContentView(R.layout.activity_landing);

        btnLoginLanding = findViewById(R.id.btnLoginLanding);
        btnRegisterLanding = findViewById(R.id.btnRegisterLanding);

        btnLoginLanding.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LandingActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });

        btnRegisterLanding.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LandingActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }
}