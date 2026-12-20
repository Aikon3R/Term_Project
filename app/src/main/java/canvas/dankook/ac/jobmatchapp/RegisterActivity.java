package canvas.dankook.ac.jobmatchapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword;
    private RadioGroup rgUserType;
    private Button btnRegister;
    private TextView tvError;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rgUserType = findViewById(R.id.rgUserType);
        btnRegister = findViewById(R.id.btnRegister);
        tvError = findViewById(R.id.tvError);

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etName.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString().trim();
                boolean isEmployer = rgUserType.getCheckedRadioButtonId() == R.id.rbEmployer;
                String role = isEmployer ? "employer" : "candidate";

                if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    tvError.setText("Please fill out all fields");
                    return;
                }

                if (password.length() < 6) {
                    tvError.setText("Password must be at least 6 characters");
                    return;
                }

                tvError.setText("");
                btnRegister.setEnabled(false);

                // Register user with Firebase Authentication
                mAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(RegisterActivity.this, new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    FirebaseUser firebaseUser = mAuth.getCurrentUser();
                                    if (firebaseUser != null) {
                                        String uid = firebaseUser.getUid();

                                        // Save user profile data to Cloud Firestore database (with fallback)
                                        Map<String, Object> userMap = new HashMap<>();
                                        userMap.put("name", name);
                                        userMap.put("email", email);
                                        userMap.put("role", role);

                                        db.collection("users").document(uid)
                                                .set(userMap)
                                                .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                    @Override
                                                    public void onComplete(@NonNull Task<Void> firestoreTask) {
                                                        // Proceed to HomeActivity regardless of Firestore rules/network success
                                                        ProfileCache.save(RegisterActivity.this, email, name, role);
                                                        SharedPreferences prefs = getSharedPreferences("JobMatchPrefs", MODE_PRIVATE);
                                                        SharedPreferences.Editor editor = prefs.edit();
                                                        editor.putBoolean("is_logged_in", true);
                                                        editor.putString("user_email", email);
                                                        editor.putString("user_name", name);
                                                        editor.putString("user_role", role);
                                                        editor.apply();

                                                        Intent intent = new Intent(RegisterActivity.this, HomeActivity.class);
                                                        intent.putExtra("user_name", name);
                                                        intent.putExtra("user_email", email);
                                                        intent.putExtra("user_role", role);
                                                        startActivity(intent);
                                                        finishAffinity();
                                                    }
                                                });
                                    }
                                } else {
                                    btnRegister.setEnabled(true);
                                    Exception e = task.getException();
                                    if (e instanceof FirebaseAuthUserCollisionException) {
                                        tvError.setText("An account with this email already exists. Go back and log in, or use \"Forgot password?\".");
                                    } else if (e instanceof FirebaseAuthWeakPasswordException) {
                                        tvError.setText("Password is too weak. Use at least 6 characters.");
                                    } else if (e instanceof FirebaseAuthInvalidCredentialsException) {
                                        tvError.setText("Please enter a valid email address.");
                                    } else {
                                        tvError.setText(LoginActivity.describeError(e));
                                    }
                                }
                            }
                        });
            }
        });
    }
}