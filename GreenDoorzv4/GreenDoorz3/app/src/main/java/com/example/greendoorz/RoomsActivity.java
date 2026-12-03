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

    private ArrayList<Room> shownRooms = new ArrayList<>();
    private RoomAdapter adapter;
    private RadioGroup rgLocation;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rooms);

        dbHelper = new DatabaseHelper(this);

        // Views
        RecyclerView rvRooms = findViewById(R.id.rvRooms);
        rgLocation = findViewById(R.id.rgLocation);
        MaterialButton btnReset = findViewById(R.id.btnReset);
        MaterialButton btnApply = findViewById(R.id.btnApply);
        TextView tvNavReservations = findViewById(R.id.tvNavReservations);
        TextView tvNavProfile = findViewById(R.id.tvNavProfile);

        // RecyclerView
        adapter = new RoomAdapter(this, shownRooms);
        rvRooms.setLayoutManager(new LinearLayoutManager(this));
        rvRooms.setAdapter(adapter);

        loadRoomsFromDb();

        // Filter buttons
        btnApply.setOnClickListener(v -> applyFilters());
        btnReset.setOnClickListener(v -> {
            rgLocation.check(R.id.rbAll);
            loadRoomsFromDb();
        });

        // Bottom nav
        tvNavReservations.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));
        tvNavProfile.setOnClickListener(v ->
                Toast.makeText(this, "Profile", Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyFilters(); // Refresh room list and statuses 
    }

    private void loadRoomsFromDb() {
        shownRooms.clear();
        shownRooms.addAll(dbHelper.getAllRooms());
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void applyFilters() {
        int checkedId = rgLocation.getCheckedRadioButtonId();

        shownRooms.clear();
        if (checkedId == R.id.rbAndrew) {
            shownRooms.addAll(dbHelper.getRoomsByBuilding("Andrew"));
        } else if (checkedId == R.id.rbGokongwei) {
            shownRooms.addAll(dbHelper.getRoomsByBuilding("Gokongwei"));
        } else {
            shownRooms.addAll(dbHelper.getAllRooms());
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        if (shownRooms.isEmpty()) {
            Toast.makeText(this, "No rooms found", Toast.LENGTH_SHORT).show();
        }
    }
}
