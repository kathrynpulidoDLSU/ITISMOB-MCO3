package com.example.greendoorz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class RoomsActivity extends AppCompatActivity {

    private ArrayList<Room> allRooms = new ArrayList<>();    // every room
    private ArrayList<Room> shownRooms = new ArrayList<>();  // rooms after filtering
    private RoomAdapter adapter;
    private RadioGroup rgLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rooms);

        loadDummyData();
        shownRooms.addAll(allRooms);

        // Views
        RecyclerView rvRooms = findViewById(R.id.rvRooms);
        rgLocation = findViewById(R.id.rgLocation);
        MaterialButton btnReset = findViewById(R.id.btnReset);
        MaterialButton btnApply = findViewById(R.id.btnApply);
        TextView tvNavRooms = findViewById(R.id.tvNavRooms);
        TextView tvNavReservations = findViewById(R.id.tvNavReservations);
        TextView tvNavProfile = findViewById(R.id.tvNavProfile);

        // RecyclerView
        adapter = new RoomAdapter(this, shownRooms);
        rvRooms.setLayoutManager(new LinearLayoutManager(this));
        rvRooms.setAdapter(adapter);

        // Filter buttons
        btnApply.setOnClickListener(v -> applyFilters());
        btnReset.setOnClickListener(v -> {
            rgLocation.check(R.id.rbAll);
            applyFilters();
        });

        // Bottom nav
        tvNavReservations.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));
        tvNavProfile.setOnClickListener(v ->
                Toast.makeText(this, "Profile", Toast.LENGTH_SHORT).show()); // TO DO: replace with profile
    }

    private void applyFilters() {
        int checkedId = rgLocation.getCheckedRadioButtonId();

        shownRooms.clear();
        for (Room room : allRooms) {
            if (checkedId == R.id.rbAndrew && !room.getBuilding().equals("Andrew")) {
                continue;
            }
            if (checkedId == R.id.rbGokongwei && !room.getBuilding().equals("Gokongwei")) {
                continue;
            }
            shownRooms.add(room);
        }
        adapter.notifyDataSetChanged();

        if (shownRooms.isEmpty()) {
            Toast.makeText(this, "No rooms found", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadDummyData() {
        allRooms.add(new Room("G302", "Gokongwei", 3, 6, "Available"));
        allRooms.add(new Room("G303", "Gokongwei", 3, 6, "Available"));
        allRooms.add(new Room("G304", "Gokongwei", 3, 6, "Available"));
        allRooms.add(new Room("G305", "Gokongwei", 3, 8, "Reserved"));
        allRooms.add(new Room("A101", "Andrew", 1, 4, "Available"));
        allRooms.add(new Room("A205", "Andrew", 2, 10, "Occupied"));
    }
}