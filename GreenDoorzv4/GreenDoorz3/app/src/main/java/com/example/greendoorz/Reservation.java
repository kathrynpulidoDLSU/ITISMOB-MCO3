package com.example.greendoorz;

public class Reservation {

    private String roomName;
    private String details;
    private String dateTime;

    public Reservation(String roomName, String details, String dateTime) {
        this.roomName = roomName;
        this.details = details;
        this.dateTime = dateTime;
    }

    public String getRoomName() { return roomName; }
    public String getDetails() { return details; }
    public String getDateTime() { return dateTime; }
}
