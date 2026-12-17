package canvas.dankook.ac.jobmatchapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnGoToRegister;
    private TextView tvError;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);
        tvError = findViewById(R.id.tvError);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    tvError.setText("Please enter email and password");
                    return;
                }

                tvError.setText("");

                // Sign in with Firebase Authentication
                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(LoginActivity.this, new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    FirebaseUser firebaseUser = mAuth.getCurrentUser();
                                    if (firebaseUser != null) {
                                        String uid = firebaseUser.getUid();

                                        // Read user profile data from Cloud Firestore database (with fallback)
                                        db.collection("users").document(uid).get()
                                                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                                    @Override
                                                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                                                        String name = "User";
                                                        String role = "candidate";

                                                        if (task.isSuccessful() && task.getResult() != null) {
                                                            DocumentSnapshot document = task.getResult();
                                                            if (document.exists()) {
                                                                String fetchedName = document.getString("name");
                                                                String fetchedRole = document.getString("role");
                                                                if (fetchedName != null) name = fetchedName;
                                                                if (fetchedRole != null) role = fetchedRole;
                                                            } else {
                                                                if (email.contains("@")) {
                                                                    name = email.split("@")[0];
                                                                }
                                                            }
                                                        }

                                                        // Save login state in SharedPreferences
                                                        SharedPreferences prefs = getSharedPreferences("JobMatchPrefs", MODE_PRIVATE);
                                                        SharedPreferences.Editor editor = prefs.edit();
                                                        editor.putBoolean("is_logged_in", true);
                                                        editor.putString("user_email", email);
                                                        editor.putString("user_name", name);
                                                        editor.putString("user_role", role);
                                                        editor.apply();

                                                        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                                                        intent.putExtra("user_name", name);
                                                        intent.putExtra("user_email", email);
                                                        intent.putExtra("user_role", role);
                                                        startActivity(intent);
                                                        finish();
                                                    }
                                                });
                                    }
                                } else {
                                    tvError.setText("Authentication failed: " + (task.getException() != null ? task.getException().getMessage() : "Unknown error"));
                                }
                            }
                        });
            }
        });

        btnGoToRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }
}
