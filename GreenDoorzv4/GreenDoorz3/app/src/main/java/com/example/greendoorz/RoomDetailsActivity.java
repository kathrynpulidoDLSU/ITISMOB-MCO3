package com.example.greendoorz;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class RoomDetailsActivity extends AppCompatActivity {

    private String roomName = "Discussion Room 4";
    private String roomLocation = "Henry Sy Sr. Hall, 7th Floor";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_details);

        // Retrieve passed room object or name if available
        Room room = (Room) getIntent().getSerializableExtra("room");
        if (room != null) {
            roomName = room.getRoomName();
            roomLocation = room.getBuilding() + " Building · Floor " + room.getFloor() + " · " + room.getSeats() + " Seats";
        } else {
            String passedRoomName = getIntent().getStringExtra("EXTRA_ROOM_NAME");
            if (passedRoomName != null && !passedRoomName.trim().isEmpty()) {
                roomName = passedRoomName.trim();
            }
        }

        setupViews(room);
        setupActions();
    }

    private void setupViews(Room room) {
        TextView tvRoomName = findViewById(R.id.tvRoomName);
        TextView tvRoomLocation = findViewById(R.id.tvRoomLocation);

        tvRoomName.setText(roomName);
        tvRoomLocation.setText(roomLocation);

        TextView tvDetailStatus = findViewById(R.id.tvDetailStatus);
        if (tvDetailStatus != null && room != null) {
            tvDetailStatus.setText(room.getStatus());
        }
    }

    private void setupActions() {
        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        MaterialButton btnBook = findViewById(R.id.btnBookRoom);
        if (btnBook != null) {
            btnBook.setOnClickListener(v -> {
                Toast.makeText(this, "Booking " + roomName + "...", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }
}
