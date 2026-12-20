package canvas.dankook.ac.jobmatchapp;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

/**
 * Remembers each account's name and role on this phone. Unlike "JobMatchPrefs",
 * it is not cleared on logout, so an employer still logs in as an employer
 * when Firestore can't be reached.
 */
public class ProfileCache {
    public static final String PREFS = "JobMatchProfiles";

    public static String nameKey(String email) {
        return "name_" + email.toLowerCase(Locale.ROOT);
    }

    public static String roleKey(String email) {
        return "role_" + email.toLowerCase(Locale.ROOT);
    }

    public static void save(Context context, String email, String name, String role) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit()
                .putString(nameKey(email), name)
                .putString(roleKey(email), role)
                .apply();
    }
}