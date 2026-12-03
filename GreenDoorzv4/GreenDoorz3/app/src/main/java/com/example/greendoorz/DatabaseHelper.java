package com.example.greendoorz;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "greendoorz.db";
    public static final int DATABASE_VERSION = 1;

    // Users table
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_FIRST_NAME = "first_name";
    public static final String COL_LAST_NAME = "last_name";
    public static final String COL_EMAIL = "email";
    public static final String COL_MOBILE = "mobile";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";

    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + " (" +
                    COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_FIRST_NAME + " TEXT NOT NULL, " +
                    COL_LAST_NAME + " TEXT NOT NULL, " +
                    COL_EMAIL + " TEXT NOT NULL UNIQUE, " +
                    COL_MOBILE + " TEXT NOT NULL, " +
                    COL_USERNAME + " TEXT NOT NULL UNIQUE, " +
                    COL_PASSWORD + " TEXT NOT NULL" +
                    ");";

    // Rooms table
    public static final String TABLE_ROOMS = "rooms";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_ROOM_NAME = "room_name";
    public static final String COLUMN_BUILDING = "building";
    public static final String COLUMN_FLOOR = "floor";
    public static final String COLUMN_SEATS = "seats";
    public static final String COLUMN_STATUS = "status";

    private static final String CREATE_TABLE_ROOMS =
            "CREATE TABLE " + TABLE_ROOMS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_ROOM_NAME + " TEXT NOT NULL, " +
                    COLUMN_BUILDING + " TEXT NOT NULL, " +
                    COLUMN_FLOOR + " INTEGER NOT NULL, " +
                    COLUMN_SEATS + " INTEGER NOT NULL, " +
                    COLUMN_STATUS + " TEXT NOT NULL" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_ROOMS);
        seedRooms(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROOMS);
        onCreate(db);
    }

     private void seedRooms(SQLiteDatabase db) {
        insertRoom(db, "G302", "Gokongwei", 3, 6, "Available");
        insertRoom(db, "G303", "Gokongwei", 3, 6, "Available");
        insertRoom(db, "G304", "Gokongwei", 3, 6, "Available");
        insertRoom(db, "G305", "Gokongwei", 3, 8, "Reserved");
        insertRoom(db, "A101", "Andrew", 1, 4, "Available");
        insertRoom(db, "A205", "Andrew", 2, 10, "Occupied");
    }

    private void insertRoom(SQLiteDatabase db, String name, String building, int floor, int seats, String status) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_ROOM_NAME, name);
        values.put(COLUMN_BUILDING, building);
        values.put(COLUMN_FLOOR, floor);
        values.put(COLUMN_SEATS, seats);
        values.put(COLUMN_STATUS, status);
        db.insert(TABLE_ROOMS, null, values);
    }

     public ArrayList<Room> getAllRooms() {
        ArrayList<Room> roomList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ROOMS, null);

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_NAME));
                String building = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUILDING));
                int floor = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FLOOR));
                int seats = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SEATS));
                String status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS));

                roomList.add(new Room(name, building, floor, seats, status));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return roomList;
    }

    public ArrayList<Room> getRoomsByBuilding(String building) {
        ArrayList<Room> roomList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ROOMS + " WHERE " + COLUMN_BUILDING + " = ?", new String[]{building});

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ROOM_NAME));
                String bldg = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BUILDING));
                int floor = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FLOOR));
                int seats = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SEATS));
                String status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS));

                roomList.add(new Room(name, bldg, floor, seats, status));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return roomList;
    }

    public void updateRoomStatus(String roomName, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, status);
        db.update(TABLE_ROOMS, values, COLUMN_ROOM_NAME + " = ?", new String[]{roomName});
        db.close();
    }

    public boolean isUsernameTaken(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_USER_ID + " FROM " + TABLE_USERS +
                        " WHERE LOWER(" + COL_USERNAME + ") = LOWER(?)",
                new String[]{username.trim()}
        );
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public boolean isEmailTaken(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_USER_ID + " FROM " + TABLE_USERS +
                        " WHERE LOWER(" + COL_EMAIL + ") = LOWER(?)",
                new String[]{email.trim()}
        );
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public long insertUser(String firstName, String lastName, String email,
                           String mobile, String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FIRST_NAME, firstName.trim());
        values.put(COL_LAST_NAME, lastName.trim());
        values.put(COL_EMAIL, email.trim());
        values.put(COL_MOBILE, mobile.trim());
        values.put(COL_USERNAME, username.trim());
        values.put(COL_PASSWORD, password);
        return db.insert(TABLE_USERS, null, values);
    }

    public Cursor getUserByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE LOWER(" + COL_USERNAME + ") = LOWER(?)",
                new String[]{username.trim()}
        );
    }
}
