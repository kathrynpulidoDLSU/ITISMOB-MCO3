package com.example.greendoorz;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ArrayList<Reservation> upcomingList = new ArrayList<>();
    private ArrayList<Reservation> pastList = new ArrayList<>();
    private ReservationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        loadDummyData();

        // Views
        RecyclerView rvReservations = findViewById(R.id.rvReservations);
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        MaterialButton btnCheckIn = findViewById(R.id.btnCheckIn);
        FloatingActionButton fabBook = findViewById(R.id.fabBook);
        TextView tvNavRooms = findViewById(R.id.tvNavRooms);
        TextView tvNavProfile = findViewById(R.id.tvNavProfile);

        // RecyclerView
        adapter = new ReservationAdapter(this, upcomingList);
        rvReservations.setLayoutManager(new LinearLayoutManager(this));
        rvReservations.setAdapter(adapter);

        // Upcoming / Past tabs
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    adapter.setList(upcomingList);
                } else {
                    adapter.setList(pastList);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });

        // Buttons
        btnCheckIn.setOnClickListener(v ->
                Toast.makeText(this, "Check-in: location check goes here", Toast.LENGTH_SHORT).show());
        fabBook.setOnClickListener(v ->
                startActivity(new Intent(this, RoomsActivity.class)));

        // Bottom nav
        tvNavRooms.setOnClickListener(v ->
                startActivity(new Intent(this, RoomsActivity.class)));
        tvNavProfile.setOnClickListener(v ->
                Toast.makeText(this, "Profile", Toast.LENGTH_SHORT).show()); // TO DO: replace with profile
    }

    private void loadDummyData() {
        upcomingList.add(new Reservation("G302", "Gokongwei · Floor 3 · Seats 10",
                "Fri, Oct 30 · 9:00 – 11:00 AM"));
        upcomingList.add(new Reservation("A1502", "Andrew · Floor 15 · Seats 4",
                "Mon, Nov 2 · 1:00 – 3:00 PM"));

        pastList.add(new Reservation("A1704", "Andrew · Floor 17 · Seats 2",
                "Sat, Oct 24 · 1:00 – 3:00 PM"));
        pastList.add(new Reservation("G202", "Gokongwei · Floor 2 · Seats 20",
                "Wed, Oct 21 · 10:00 AM – 12:00 PM"));
    }
}