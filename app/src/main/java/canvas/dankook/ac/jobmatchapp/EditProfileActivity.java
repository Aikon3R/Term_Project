package canvas.dankook.ac.jobmatchapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etEditName, etCurrentPassword, etEditPassword;
    private Button btnSaveProfile, btnBack;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        etEditName = findViewById(R.id.etEditName);
        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etEditPassword = findViewById(R.id.etEditPassword);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnBack = findViewById(R.id.btnBack);

        prefs = getSharedPreferences("JobMatchPrefs", MODE_PRIVATE);
        etEditName.setText(prefs.getString("user_name", ""));

        btnBack.setOnClickListener(v -> finish());
        btnSaveProfile.setOnClickListener(v -> saveChanges());
    }

    private void saveChanges() {
        String newName = etEditName.getText().toString().trim();
        // Trimmed the same way as at login and registration
        String currentPassword = etCurrentPassword.getText().toString().trim();
        String newPassword = etEditPassword.getText().toString().trim();

        if (newName.isEmpty()) {
            Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!newPassword.isEmpty() && newPassword.length() < 6) {
            Toast.makeText(this, "New password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!newPassword.isEmpty() && currentPassword.isEmpty()) {
            Toast.makeText(this, "Enter your current password to change it", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String email = prefs.getString("user_email", "");
        String role = prefs.getString("user_role", "candidate");

        // Save the name on the phone and in Firestore
        prefs.edit().putString("user_name", newName).apply();
        if (!email.isEmpty()) {
            ProfileCache.save(this, email, newName, role);
        }
        if (user != null) {
            FirebaseFirestore.getInstance().collection("users").document(user.getUid())
                    .update("name", newName);
        }

        if (newPassword.isEmpty()) {
            Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (user == null || user.getEmail() == null) {
            Toast.makeText(this, "Please log in again to change your password", Toast.LENGTH_LONG).show();
            return;
        }

        btnSaveProfile.setEnabled(false);
        // Firebase requires a recent sign-in before a password change
        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), currentPassword);
        user.reauthenticate(credential).addOnCompleteListener(this, reauth -> {
            if (!reauth.isSuccessful()) {
                btnSaveProfile.setEnabled(true);
                if (reauth.getException() instanceof FirebaseAuthInvalidCredentialsException) {
                    Toast.makeText(this, "Current password is wrong. Password not changed.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, LoginActivity.describeError(reauth.getException()), Toast.LENGTH_LONG).show();
                }
                return;
            }
            user.updatePassword(newPassword).addOnCompleteListener(this, update -> {
                btnSaveProfile.setEnabled(true);
                if (update.isSuccessful()) {
                    Toast.makeText(this, "Password changed. Use the new password next time you log in.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(this, "Password not changed: " + LoginActivity.describeError(update.getException()), Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}