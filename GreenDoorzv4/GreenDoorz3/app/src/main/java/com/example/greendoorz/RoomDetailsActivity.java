package com.example.greendoorz;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.Calendar;
import java.util.Locale;

public class RoomDetailsActivity extends AppCompatActivity {

    TextView tvRoomName, tvRoomLocation, tvDetailStatus, tvRoomSeats;
    ImageButton btnBack;
    MaterialButton btnBook;

    String roomName = "Discussion Room 2";
    private Room room;                 
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_details);

        dbHelper = new DatabaseHelper(this);

        String selectedRoom = getIntent().getStringExtra("EXTRA_ROOM_NAME");
        if (selectedRoom != null) {
            roomName = selectedRoom;
        }

        tvRoomName = findViewById(R.id.tvRoomName);
        tvRoomLocation = findViewById(R.id.tvRoomLocation);
        tvDetailStatus = findViewById(R.id.tvDetailStatus);
        tvRoomSeats = findViewById(R.id.tvRoomSeats);
        btnBack = findViewById(R.id.btnBack);
        btnBook = findViewById(R.id.btnBookRoom);

        tvRoomName.setText(roomName);

        btnBack.setOnClickListener(v -> finish());
        btnBook.setOnClickListener(v -> startBooking());
    }

    @Override
    protected void onResume() {
        super.onResume();
        showRoom(); 
    }

    // Fills in the location, seats, status pill and Reserve button from the database. 
    private void showRoom() {
        room = null;
        for (Room r : dbHelper.getAllRooms()) {
            if (r.getRoomName().equals(roomName)) {
                room = r;
                break;
            }
        }
        if (room == null) {
            btnBook.setEnabled(false);
            return;
        }

        tvRoomLocation.setText(room.getBuilding() + " · Floor " + room.getFloor());
        tvRoomSeats.setText(room.getSeats() + (room.getSeats() == 1 ? " Seat" : " Seats"));

        String status = room.getStatus();
        int color;
        if (status.equals("Available")) {
            color = Color.parseColor("#1B8E4B");
        } else if (status.equals("Occupied")) {
            color = Color.parseColor("#D32F2F");
        } else {
            color = Color.parseColor("#F9A825");   // Reserved
        }
        tvDetailStatus.setText(status);
        tvDetailStatus.setBackgroundTintList(ColorStateList.valueOf(color));

        // Only an Available room can be reserved
        boolean available = status.equals("Available");
        btnBook.setEnabled(available);
        btnBook.setText(available ? "Reserve This Room" : "Room is " + status);
    }
    
    private void startBooking() {
        if (room == null || !"Available".equals(room.getStatus())) return;
        if (DatabaseHelper.getSessionUserId(this) == -1) {
            Toast.makeText(this, "Please log in to reserve a room", Toast.LENGTH_SHORT).show();
            return;
        }
        pickDate();
    }

    private void pickDate() {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            String date = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
            boolean today = isToday(year, month, day);
            pickStartTime(date, today);
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.setTitle("Pick a date");
        dialog.show();
    }

    private void pickStartTime(String date, boolean today) {
        Calendar now = Calendar.getInstance();
        TimePickerDialog dialog = new TimePickerDialog(this, (view, hour, minute) -> {
            int startMinutes = hour * 60 + minute;
            int nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
            if (today && startMinutes <= nowMinutes) {
                Toast.makeText(this, "Start time must be in the future", Toast.LENGTH_SHORT).show();
                pickStartTime(date, today);
                return;
            }
            pickEndTime(date, startMinutes);
        }, now.get(Calendar.HOUR_OF_DAY), 0, false);
        dialog.setTitle("Start time");
        dialog.show();
    }

    private void pickEndTime(String date, int startMinutes) {
        int suggested = Math.min(startMinutes + 120, 23 * 60 + 59);
        TimePickerDialog dialog = new TimePickerDialog(this, (view, hour, minute) -> {
            int endMinutes = hour * 60 + minute;
            if (endMinutes <= startMinutes) {
                Toast.makeText(this, "End time must be after the start time", Toast.LENGTH_SHORT).show();
                pickEndTime(date, startMinutes);
                return;
            }
            confirmBooking(date, startMinutes, endMinutes);
        }, suggested / 60, suggested % 60, false);
        dialog.setTitle("End time");
        dialog.show();
    }

    private void confirmBooking(String date, int startMinutes, int endMinutes) {
        String start = String.format(Locale.US, "%02d:%02d", startMinutes / 60, startMinutes % 60);
        String end = String.format(Locale.US, "%02d:%02d", endMinutes / 60, endMinutes % 60);
        long userId = DatabaseHelper.getSessionUserId(this);

        if (dbHelper.bookRoom(userId, roomName, date, start, end)) {
            Toast.makeText(this, roomName + " reserved", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Sorry, this room is no longer available", Toast.LENGTH_SHORT).show();
            showRoom();
        }
    }

    private static boolean isToday(int year, int month, int day) {
        Calendar now = Calendar.getInstance();
        return now.get(Calendar.YEAR) == year && now.get(Calendar.MONTH) == month
                && now.get(Calendar.DAY_OF_MONTH) == day;
    }
}
