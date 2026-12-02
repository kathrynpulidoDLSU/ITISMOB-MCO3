
package com.example.greendoorz;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class RoomDetailsActivity extends AppCompatActivity {

    TextView tvRoomName, tvRoomLocation;
    ImageButton btnBack;
    MaterialButton btnBook;

    String roomName = "Discussion Room 2";
    String roomLocation = "Henry Sy Sr. Hall, 7th Floor";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_details);

        String selectedRoom = getIntent().getStringExtra("EXTRA_ROOM_NAME");

        if (selectedRoom != null) {
            roomName = selectedRoom;
        }

        tvRoomName = findViewById(R.id.tvRoomName);
        tvRoomLocation = findViewById(R.id.tvRoomLocation);
        btnBack = findViewById(R.id.btnBack);
        btnBook = findViewById(R.id.btnBookRoom);

        tvRoomName.setText(roomName);
        tvRoomLocation.setText(roomLocation);

        btnBack.setOnClickListener(v -> {
            finish();
        });

        btnBook.setOnClickListener(v -> {
            Toast.makeText(
                    RoomDetailsActivity.this,
                    "Booking " + roomName + "...",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }
}

