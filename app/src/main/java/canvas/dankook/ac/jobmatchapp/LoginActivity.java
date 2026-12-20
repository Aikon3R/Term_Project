package canvas.dankook.ac.jobmatchapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnGoToRegister, btnForgotPassword;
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
        btnForgotPassword = findViewById(R.id.btnForgotPassword);
        tvError = findViewById(R.id.tvError);

        btnLogin.setOnClickListener(v -> attemptLogin());

        btnGoToRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        btnForgotPassword.setOnClickListener(v -> sendResetEmail());
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        // Trimmed the same way as at registration, so existing accounts still match
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            tvError.setText("Please enter email and password");
            return;
        }

        tvError.setText("");
        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (!task.isSuccessful()) {
                        resetLoginButton();
                        tvError.setText(describeError(task.getException()));
                        return;
                    }
                    FirebaseUser firebaseUser = mAuth.getCurrentUser();
                    if (firebaseUser == null) {
                        resetLoginButton();
                        tvError.setText("Login failed. Please try again.");
                        return;
                    }
                    loadProfileAndOpenHome(firebaseUser.getUid(), email);
                });
    }

    private void loadProfileAndOpenHome(String uid, String email) {
        // Profile saved on this phone at register/login, used if Firestore can't be read
        SharedPreferences profiles = getSharedPreferences(ProfileCache.PREFS, MODE_PRIVATE);
        String cachedName = profiles.getString(ProfileCache.nameKey(email), null);
        String cachedRole = profiles.getString(ProfileCache.roleKey(email), null);

        db.collection("users").document(uid).get()
                .addOnCompleteListener(task -> {
                    String name = null;
                    String role = null;

                    if (task.isSuccessful() && task.getResult() != null) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            name = document.getString("name");
                            role = document.getString("role");
                        }
                    }

                    if (name == null) name = cachedName;
                    if (role == null) role = cachedRole;
                    if (name == null) name = email.contains("@") ? email.split("@")[0] : "User";
                    if (role == null) role = "candidate";

                    ProfileCache.save(LoginActivity.this, email, name, role);

                    SharedPreferences prefs = getSharedPreferences("JobMatchPrefs", MODE_PRIVATE);
                    prefs.edit()
                            .putBoolean("is_logged_in", true)
                            .putString("user_email", email)
                            .putString("user_name", name)
                            .putString("user_role", role)
                            .apply();

                    Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                    intent.putExtra("user_name", name);
                    intent.putExtra("user_email", email);
                    intent.putExtra("user_role", role);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                });
    }

    private void sendResetEmail() {
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty()) {
            tvError.setText("Enter your email above, then tap \"Forgot password?\"");
            return;
        }
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        tvError.setText("If an account exists for " + email
                                + ", a password reset email is on its way. Check your inbox and spam folder.");
                    } else {
                        tvError.setText(describeError(task.getException()));
                    }
                });
    }

    private void resetLoginButton() {
        btnLogin.setEnabled(true);
        btnLogin.setText("Login");
    }

    static String describeError(Exception e) {
        if (e instanceof FirebaseNetworkException) {
            return "No internet connection. Check that the phone or emulator is online and try again.";
        }
        if (e instanceof FirebaseTooManyRequestsException) {
            return "Too many attempts. Wait a few minutes, or reset your password.";
        }
        if (e instanceof FirebaseAuthInvalidUserException) {
            return "No account found for this email, or it was disabled. Create an account first.";
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return "Wrong email or password, or no account exists for this email. "
                    + "Tap \"Forgot password?\" to reset it.";
        }
        return "Login failed: " + (e != null && e.getMessage() != null ? e.getMessage() : "unknown error");
    }
}