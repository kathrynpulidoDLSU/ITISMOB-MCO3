package com.example.greendoorz;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

/**
 * Profile page: shows the logged-in user's info and live booking stats from SQLite,
 * and handles the notifications switch, Edit Profile, Change Password and Log Out.
 *
 * Open it from the bottom nav with:
 *   startActivity(new Intent(this, ProfileActivity.class));
 *
 * The logged-in user is read from the "greendoorz_session" prefs ("userId"),
 * which Register Step 3 saves (Login should save it the same way).
 */
public class ProfileActivity extends AppCompatActivity {

    /** Same minimum as Register Step 3. */
    private static final int MIN_PASSWORD_LENGTH = 6;

    private DatabaseHelper db;
    private long userId;
    private DatabaseHelper.UserProfile user;

    private TextView tvAvatarInitials, tvFullName, tvUsername, tvRolePill;
    private TextView tvStatBookings, tvStatHours, tvStatUpcoming;
    private LinearLayout cardNextBooking, rowBookingLocation;
    private TextView tvNoBooking, tvBookingRoom, tvBookingStatus, tvBookingLocation, tvBookingTime;
    private TextView tvEmail, tvMobile;
    private MaterialSwitch switchNotifications;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db = new DatabaseHelper(this);
        userId = DatabaseHelper.getSessionUserId(this);
        if (userId == -1) {
            Toast.makeText(this, R.string.please_log_in, Toast.LENGTH_SHORT).show();
            goToLogin();
            return;
        }

        findViews();
        setUpActions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload every time the page is shown, so new bookings and cancellations show up.
        if (userId != -1) {
            loadProfile();
        }
    }

    private void findViews() {
        tvAvatarInitials = findViewById(R.id.tvAvatarInitials);
        tvFullName = findViewById(R.id.tvFullName);
        tvUsername = findViewById(R.id.tvUsername);
        tvRolePill = findViewById(R.id.tvRolePill);

        tvStatBookings = findViewById(R.id.tvStatBookings);
        tvStatHours = findViewById(R.id.tvStatHours);
        tvStatUpcoming = findViewById(R.id.tvStatUpcoming);

        cardNextBooking = findViewById(R.id.cardNextBooking);
        rowBookingLocation = findViewById(R.id.rowBookingLocation);
        tvNoBooking = findViewById(R.id.tvNoBooking);
        tvBookingRoom = findViewById(R.id.tvBookingRoom);
        tvBookingStatus = findViewById(R.id.tvBookingStatus);
        tvBookingLocation = findViewById(R.id.tvBookingLocation);
        tvBookingTime = findViewById(R.id.tvBookingTime);

        tvEmail = findViewById(R.id.tvEmail);
        tvMobile = findViewById(R.id.tvMobile);

        switchNotifications = findViewById(R.id.switchNotifications);
    }

    // ------------------------------------------------------------------
    // Loading data
    // ------------------------------------------------------------------

    private void loadProfile() {
        user = db.getUserProfile(userId);
        if (user == null) {
            // The account no longer exists (e.g. the app data was cleared).
            DatabaseHelper.clearSession(this);
            goToLogin();
            return;
        }

        tvAvatarInitials.setText(getInitials(user.firstName, user.lastName));
        tvFullName.setText(user.getFullName());
        tvUsername.setText(getString(R.string.username_handle, user.username));
        tvRolePill.setText(R.string.role_student);
        tvEmail.setText(user.email);
        tvMobile.setText(isBlank(user.mobile) ? "—" : user.mobile);

        // Set the switch without firing its listener (which would save and show a toast).
        switchNotifications.setOnCheckedChangeListener(null);
        switchNotifications.setChecked(DatabaseHelper.isNotificationsEnabled(this, userId));
        switchNotifications.setOnCheckedChangeListener(this::onNotificationsChanged);

        loadStats();
        loadNextBooking();
    }

    private void loadStats() {
        DatabaseHelper.ProfileStats stats = db.getProfileStats(userId);
        tvStatBookings.setText(String.valueOf(stats.totalBookings));
        tvStatHours.setText(formatHours(stats.totalHours));
        tvStatUpcoming.setText(String.valueOf(stats.upcomingCount));
    }

    private void loadNextBooking() {
        DatabaseHelper.NextBooking next = db.getNextBooking(userId);
        if (next == null) {
            cardNextBooking.setVisibility(View.GONE);
            tvNoBooking.setVisibility(View.VISIBLE);
            return;
        }
        cardNextBooking.setVisibility(View.VISIBLE);
        tvNoBooking.setVisibility(View.GONE);

        tvBookingRoom.setText(next.roomName);
        tvBookingStatus.setText(next.status);
        tvBookingTime.setText(DatabaseHelper.formatBookingTime(next.date, next.startTime, next.endTime));

        if (next.building != null) {
            tvBookingLocation.setText(getString(R.string.building_floor, next.building, next.floor));
            rowBookingLocation.setVisibility(View.VISIBLE);
        } else {
            rowBookingLocation.setVisibility(View.GONE); // room isn't in the rooms table
        }
    }

    // ------------------------------------------------------------------
    // Buttons
    // ------------------------------------------------------------------

    private void setUpActions() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnEditProfileTop).setOnClickListener(v -> showEditProfileDialog());
        findViewById(R.id.rowEditProfile).setOnClickListener(v -> showEditProfileDialog());
        findViewById(R.id.rowChangePassword).setOnClickListener(v -> showChangePasswordDialog());

        // "My Bookings" and the Next booking card open the Reservations page.
        findViewById(R.id.rowMyBookings).setOnClickListener(v -> openReservations());
        cardNextBooking.setOnClickListener(v -> openReservations());

        // Tapping anywhere on the row flips the switch.
        findViewById(R.id.rowNotifications).setOnClickListener(v -> switchNotifications.toggle());

        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());
    }

    private void onNotificationsChanged(CompoundButton button, boolean isChecked) {
        DatabaseHelper.setNotificationsEnabled(this, userId, isChecked);
        Toast.makeText(this, isChecked ? R.string.notifications_on : R.string.notifications_off,
                Toast.LENGTH_SHORT).show();
    }

    private void openReservations() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    // ------------------------------------------------------------------
    // Edit Profile
    // ------------------------------------------------------------------

    private void showEditProfileDialog() {
        if (user == null) return;
        View form = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);

        TextInputLayout tilFirst = form.findViewById(R.id.tilEditFirstName);
        TextInputLayout tilLast = form.findViewById(R.id.tilEditLastName);
        TextInputLayout tilEmail = form.findViewById(R.id.tilEditEmail);
        TextInputLayout tilMobile = form.findViewById(R.id.tilEditMobile);
        TextInputEditText etFirst = form.findViewById(R.id.etEditFirstName);
        TextInputEditText etLast = form.findViewById(R.id.etEditLastName);
        TextInputEditText etEmail = form.findViewById(R.id.etEditEmail);
        TextInputEditText etMobile = form.findViewById(R.id.etEditMobile);

        etFirst.setText(user.firstName);
        etLast.setText(user.lastName);
        etEmail.setText(user.email);
        etMobile.setText(user.mobile);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.edit_profile)
                .setView(form)
                .setPositiveButton(R.string.save, null)   // set below so it stays open on errors
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnSave.setOnClickListener(v -> {
                String first = text(etFirst);
                String last = text(etLast);
                String email = text(etEmail);
                String mobile = text(etMobile);

                // Same rules as Register Step 1
                tilFirst.setError(first.isEmpty() ? getString(R.string.error_first_name) : null);
                tilLast.setError(last.isEmpty() ? getString(R.string.error_last_name) : null);

                if (email.isEmpty()) {
                    tilEmail.setError(getString(R.string.error_email_required));
                } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    tilEmail.setError(getString(R.string.error_email_invalid));
                } else if (db.isEmailTakenByOtherUser(email, userId)) {
                    tilEmail.setError(getString(R.string.error_email_taken));
                } else {
                    tilEmail.setError(null);
                }

                tilMobile.setError(mobile.isEmpty() ? getString(R.string.error_mobile_required) : null);

                boolean ok = tilFirst.getError() == null && tilLast.getError() == null
                        && tilEmail.getError() == null && tilMobile.getError() == null;
                if (!ok) return;

                if (db.updateUserInfo(userId, first, last, email, mobile)) {
                    Toast.makeText(this, R.string.profile_updated, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadProfile();
                } else {
                    Toast.makeText(this, R.string.error_save_failed, Toast.LENGTH_SHORT).show();
                }
            });
        });
        dialog.show();
    }

    // ------------------------------------------------------------------
    // Change Password
    // ------------------------------------------------------------------

    private void showChangePasswordDialog() {
        View form = getLayoutInflater().inflate(R.layout.dialog_change_password, null);

        TextInputLayout tilCurrent = form.findViewById(R.id.tilCurrentPassword);
        TextInputLayout tilNew = form.findViewById(R.id.tilNewPassword);
        TextInputLayout tilRetype = form.findViewById(R.id.tilRetypePassword);
        TextInputEditText etCurrent = form.findViewById(R.id.etCurrentPassword);
        TextInputEditText etNew = form.findViewById(R.id.etNewPassword);
        TextInputEditText etRetype = form.findViewById(R.id.etRetypePassword);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.change_password)
                .setView(form)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnSave.setOnClickListener(v -> {
                String current = rawText(etCurrent);
                String newPass = rawText(etNew);
                String retype = rawText(etRetype);

                if (current.isEmpty()) {
                    tilCurrent.setError(getString(R.string.error_required));
                } else if (!db.checkPassword(userId, current)) {
                    tilCurrent.setError(getString(R.string.error_wrong_password));
                } else {
                    tilCurrent.setError(null);
                }

                if (newPass.length() < MIN_PASSWORD_LENGTH) {
                    tilNew.setError(getString(R.string.error_password_short, MIN_PASSWORD_LENGTH));
                } else if (newPass.equals(current)) {
                    tilNew.setError(getString(R.string.error_password_same));
                } else {
                    tilNew.setError(null);
                }

                tilRetype.setError(retype.equals(newPass) ? null
                        : getString(R.string.error_password_mismatch));

                boolean ok = tilCurrent.getError() == null && tilNew.getError() == null
                        && tilRetype.getError() == null;
                if (!ok) return;

                if (db.updatePassword(userId, newPass)) {
                    Toast.makeText(this, R.string.password_updated, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, R.string.error_save_failed, Toast.LENGTH_SHORT).show();
                }
            });
        });
        dialog.show();
    }

    // ------------------------------------------------------------------
    // Log Out
    // ------------------------------------------------------------------

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.log_out)
                .setMessage(R.string.log_out_confirm)
                .setPositiveButton(R.string.log_out, (d, which) -> {
                    DatabaseHelper.clearSession(this);
                    Toast.makeText(this, R.string.logged_out, Toast.LENGTH_SHORT).show();
                    goToLogin();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** Opens Login and clears the back stack, so Back can't return to the app. */
    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // ------------------------------------------------------------------
    // Small helpers
    // ------------------------------------------------------------------

    /** "Juan", "Dela Cruz" -> "JD" */
    private static String getInitials(String first, String last) {
        String a = isBlank(first) ? "" : first.trim().substring(0, 1);
        String b = isBlank(last) ? "" : last.trim().substring(0, 1);
        String initials = (a + b).toUpperCase(Locale.ROOT);
        return initials.isEmpty() ? "?" : initials;
    }

    /** 28.0 -> "28", 6.5 -> "6.5" */
    private static String formatHours(double hours) {
        if (hours == Math.floor(hours)) {
            return String.valueOf((long) hours);
        }
        return String.format(Locale.US, "%.1f", hours);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    /** Passwords are not trimmed: spaces count as characters. */
    private static String rawText(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString();
    }
}
