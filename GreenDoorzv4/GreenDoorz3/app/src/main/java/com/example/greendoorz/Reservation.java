package com.example.greendoorz;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
public class Reservation {

    private final long id;
    private final long userId;
    private final String roomName;
    private final String building;   // null if the room isn't in the rooms table
    private final int floor;
    private final int seats;
    private final String date;       // "yyyy-MM-dd"
    private final String startTime;  // "HH:mm"
    private final String endTime;    // "HH:mm"
    private final String status;     // Upcoming / Checked In / Completed / Cancelled

    public Reservation(long id, long userId, String roomName, String building, int floor,
                       int seats, String date, String startTime, String endTime, String status) {
        this.id = id;
        this.userId = userId;
        this.roomName = roomName;
        this.building = building;
        this.floor = floor;
        this.seats = seats;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public long getId() { return id; }
    public long getUserId() { return userId; }
    public String getRoomName() { return roomName; }
    public String getDate() { return date; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getStatus() { return status; }
    
    public String getDetails() {
        if (building == null) return "";
        return building + " · Floor " + floor + " · Seats " + seats;
    }
    
    public String getDateTime() {
        return DatabaseHelper.formatBookingTime(date, startTime, endTime);
    }

    public long getStartMillis() { return toMillis(date, startTime); }

    public long getEndMillis() { return toMillis(date, endTime); }

    public boolean hasEnded() { return System.currentTimeMillis() >= getEndMillis(); }

    public boolean isCheckedIn() {
        return DatabaseHelper.RES_STATUS_CHECKED_IN.equals(status);
    }

    // Only a reservation that is still Upcoming can be cancelled. */
    public boolean isCancellable() {
        return DatabaseHelper.RES_STATUS_UPCOMING.equals(status) && !hasEnded();
    }

    // The label for the status tag
    public String getDisplayStatus() {
        if (DatabaseHelper.RES_STATUS_UPCOMING.equals(status) && hasEnded()) return "Missed";
        return status;
    }

    private static long toMillis(String date, String time) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse(date + " " + time);
            return d == null ? 0 : d.getTime();
        } catch (ParseException | NullPointerException e) {
            return 0;
        }
    }
}
