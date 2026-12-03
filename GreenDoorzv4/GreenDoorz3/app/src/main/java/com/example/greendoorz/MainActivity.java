package com.example.greendoorz;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements ReservationAdapter.Listener {

    // Check in opens this long before the reservation starts, and closes when it ends.
    private static final long CHECK_IN_EARLY_MS = 30 * 60 * 1000L;
    private static final long TICK_MS = 30 * 1000L;

    // Demo data: gives a brand-new account a few sample reservations. Set to false to turn it off.
    private static final boolean SEED_SAMPLE_DATA = true;

    private DatabaseHelper dbHelper;
    private long userId = -1;

    private final ArrayList<Reservation> upcomingList = new ArrayList<>();
    private final ArrayList<Reservation> pastList = new ArrayList<>();
    private ReservationAdapter adapter;
    private Reservation nextUp;

    private TabLayout tabLayout;
    private View cardNextUp;
    private TextView tvNextRoom, tvNextDetails, tvNextTime, tvEmpty;
    private MaterialButton btnCheckIn;

    // Re-checks the Check in button (and "starts in ..." text) while the page is open,
    // so it switches on by itself when the check-in window opens.
    private final Handler ticker = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (nextUp != null && nextUp.hasEnded()) {
                loadReservations();          // it just ended: pick the next one
            } else {
                bindNextUp();
            }
            ticker.postDelayed(this, TICK_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        if (!resolveLoggedInUser()) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Views
        RecyclerView rvReservations = findViewById(R.id.rvReservations);
        tabLayout = findViewById(R.id.tabLayout);
        cardNextUp = findViewById(R.id.cardNextUp);
        tvNextRoom = findViewById(R.id.tvNextRoom);
        tvNextDetails = findViewById(R.id.tvNextDetails);
        tvNextTime = findViewById(R.id.tvNextTime);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnCheckIn = findViewById(R.id.btnCheckIn);
        FloatingActionButton fabBook = findViewById(R.id.fabBook);
        TextView tvNavRooms = findViewById(R.id.tvNavRooms);
        TextView tvNavReservations = findViewById(R.id.tvNavReservations);
        TextView tvNavProfile = findViewById(R.id.tvNavProfile);

        // RecyclerView
        adapter = new ReservationAdapter(this, upcomingList, this);
        rvReservations.setLayoutManager(new LinearLayoutManager(this));
        rvReservations.setAdapter(adapter);

        // Upcoming / Past tabs
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                showSelectedTab();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });

        // Buttons
        btnCheckIn.setOnClickListener(v -> checkIn());
        fabBook.setOnClickListener(v -> openRooms());

        // Bottom nav (Reservations is the page we're already on)
        tvNavRooms.setOnClickListener(v -> openRooms());
        tvNavReservations.setOnClickListener(v -> { });
        tvNavProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload every time we come back (from Rooms, Profile, a new booking...)
        if (userId != -1) {
            loadReservations();
            ticker.removeCallbacks(tick);
            ticker.postDelayed(tick, TICK_MS);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        ticker.removeCallbacks(tick);
    }

    // ---------------------------------------------------------------------
    // Who is logged in
    // ---------------------------------------------------------------------

    /** Reads the saved session. */
    private boolean resolveLoggedInUser() {
        userId = DatabaseHelper.getSessionUserId(this);
        if (userId == -1) {
            String identifier = getIntent().getStringExtra("logged_in_user");
            if (identifier != null) {
                userId = dbHelper.getUserIdByIdentifier(identifier);
                if (userId != -1) {
                    DatabaseHelper.saveSession(this, userId);
                }
            }
        }
        return userId != -1;
    }

    // ---------------------------------------------------------------------
    // Loading and showing reservations
    // ---------------------------------------------------------------------

    private void loadReservations() {
        if (SEED_SAMPLE_DATA) {
            dbHelper.seedSampleReservations(userId);
        }
        dbHelper.completeEndedReservations(userId);

        upcomingList.clear();
        upcomingList.addAll(dbHelper.getUpcomingReservations(userId));
        pastList.clear();
        pastList.addAll(dbHelper.getPastReservations(userId));
        nextUp = upcomingList.isEmpty() ? null : upcomingList.get(0);

        bindNextUp();
        showSelectedTab();
    }

    private void showSelectedTab() {
        boolean upcomingTab = tabLayout.getSelectedTabPosition() <= 0;
        ArrayList<Reservation> shown = upcomingTab ? upcomingList : pastList;
        adapter.setList(shown);

        tvEmpty.setText(upcomingTab ? "No upcoming reservations.\nTap + to book a room."
                : "No past reservations yet.");
        tvEmpty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ---------------------------------------------------------------------
    // Next Up card + check-in
    // ---------------------------------------------------------------------

    private void bindNextUp() {
        if (nextUp == null) {
            cardNextUp.setVisibility(View.GONE);
            return;
        }
        cardNextUp.setVisibility(View.VISIBLE);
        tvNextRoom.setText(nextUp.getRoomName());
        tvNextDetails.setText(nextUp.getDetails());
        tvNextTime.setText(describeNextUpTime(nextUp));

        updateCheckInButton();
    }

    /** Check in is only on while the reservation is within its check-in window. */
    private void updateCheckInButton() {
        long now = System.currentTimeMillis();
        long opensAt = nextUp.getStartMillis() - CHECK_IN_EARLY_MS;

        boolean enabled;
        if (nextUp.isCheckedIn()) {
            btnCheckIn.setText("Checked in");
            enabled = false;
        } else if (now < opensAt) {
            btnCheckIn.setText("Check in opens at "
                    + new SimpleDateFormat("h:mm a", Locale.US).format(opensAt));
            enabled = false;
        } else {
            btnCheckIn.setText("Check in");
            enabled = now < nextUp.getEndMillis();
        }

        btnCheckIn.setEnabled(enabled);
        // The button's tint is a plain color, so grey it out ourselves when it is off
        btnCheckIn.setBackgroundTintList(ColorStateList.valueOf(
                enabled ? getColor(R.color.green_primary) : Color.parseColor("#7C8C84")));
        btnCheckIn.setTextColor(Color.WHITE);
    }

    private void checkIn() {
        if (nextUp == null) return;

        long now = System.currentTimeMillis();
        if (now < nextUp.getStartMillis() - CHECK_IN_EARLY_MS) {
            Toast.makeText(this, "Check-in opens 30 minutes before your reservation starts",
                    Toast.LENGTH_LONG).show();
            return;
        }
        if (now >= nextUp.getEndMillis()) {
            Toast.makeText(this, "This reservation has already ended", Toast.LENGTH_SHORT).show();
            loadReservations();
            return;
        }

        // TO DO: location check goes here (confirm the user is at the building before checking in)

        if (dbHelper.checkInReservation(nextUp.getId())) {
            Toast.makeText(this, "Checked in to " + nextUp.getRoomName(), Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Couldn't check in. Please try again.", Toast.LENGTH_SHORT).show();
        }
        loadReservations();
    }

    private String describeNextUpTime(Reservation r) {
        String full = r.getDateTime();                       // "Fri, Oct 30 · 9:00 – 11:00 AM"
        String timeOnly = full.contains(" · ") ? full.substring(full.indexOf(" · ") + 3) : full;

        String text;
        if (r.getDate().equals(dateString(0))) {
            text = "Today, " + timeOnly;
        } else if (r.getDate().equals(dateString(1))) {
            text = "Tomorrow, " + timeOnly;
        } else {
            text = full;
        }

        long now = System.currentTimeMillis();
        if (r.isCheckedIn()) {
            return text + " · checked in";
        } else if (now >= r.getStartMillis()) {
            return text + " · in progress";
        }
        return text + " · starts in " + timeUntil(r.getStartMillis() - now);
    }

    private static String timeUntil(long ms) {
        long minutes = Math.max(1, ms / 60000);
        if (minutes < 60) return minutes + " min";
        long hours = minutes / 60;
        if (hours < 24) return hours + (hours == 1 ? " hr" : " hrs");
        long days = hours / 24;
        return days + (days == 1 ? " day" : " days");
    }

    private static String dateString(int daysFromToday) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, daysFromToday);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
    }

    // ---------------------------------------------------------------------
    // Card buttons (ReservationAdapter.Listener)
    // ---------------------------------------------------------------------

    @Override
    public void onDetails(Reservation r) {
        new AlertDialog.Builder(this)
                .setTitle(r.getRoomName())
                .setMessage(r.getDetails() + "\n" + r.getDateTime() + "\nStatus: " + r.getDisplayStatus())
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    public void onCancel(Reservation r) {
        new AlertDialog.Builder(this)
                .setTitle("Cancel reservation?")
                .setMessage(r.getRoomName() + "\n" + r.getDateTime())
                .setNegativeButton("Keep it", null)
                .setPositiveButton("Cancel reservation", (dialog, which) -> {
                    if (dbHelper.cancelReservation(r.getId())) {
                        Toast.makeText(this, r.getRoomName() + " reservation cancelled",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "This reservation can't be cancelled",
                                Toast.LENGTH_SHORT).show();
                    }
                    loadReservations();
                })
                .show();
    }

    // ---------------------------------------------------------------------
    // Navigation
    // ---------------------------------------------------------------------

    private void openRooms() {
        startActivity(new Intent(this, RoomsActivity.class));
    }
}
