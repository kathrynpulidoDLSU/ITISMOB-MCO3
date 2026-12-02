package com.example.greendoorz;

import java.io.Serializable;

public class Room implements Serializable {

    private String roomName;
    private String building;
    private int floor;
    private int seats;
    private String status; // "Available", "Occupied", or "Reserved"

    public Room(String roomName, String building, int floor, int seats, String status) {
        this.roomName = roomName;
        this.building = building;
        this.floor = floor;
        this.seats = seats;
        this.status = status;
    }

    public String getRoomName() { return roomName; }
    public String getBuilding() { return building; }
    public int getFloor() { return floor; }
    public int getSeats() { return seats; }
    public String getStatus() { return status; }
}
