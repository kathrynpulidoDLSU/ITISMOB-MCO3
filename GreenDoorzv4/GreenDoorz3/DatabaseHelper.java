package com.example.greendoorz;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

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

    // =====================================================================
    // STATS & USER QUERIES  (Profile page)
    // =====================================================================

    // ---- Session: the logged-in user (same prefs Register Step 3 writes) ----

    public static final String PREFS_SESSION = "greendoorz_session";
    public static final String KEY_SESSION_USER_ID = "userId";

    /** The logged-in user's id, or -1 if nobody is logged in. */
    public static long getSessionUserId(Context context) {
        return session(context).getLong(KEY_SESSION_USER_ID, -1);
    }

    /** Log out: forget who is logged in. */
    public static void clearSession(Context context) {
        session(context).edit().clear().apply();
    }

    private static SharedPreferences session(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_SESSION, Context.MODE_PRIVATE);
    }

    // ---- Notifications setting (kept on the phone, one per user) ----

    private static final String PREFS_SETTINGS = "greendoorz_settings";

    public static boolean isNotificationsEnabled(Context context, long userId) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_SETTINGS, Context.MODE_PRIVATE)
                .getBoolean("notifications_" + userId, true);
    }

    public static void setNotificationsEnabled(Context context, long userId, boolean enabled) {
        context.getApplicationContext()
                .getSharedPreferences(PREFS_SETTINGS, Context.MODE_PRIVATE)
                .edit().putBoolean("notifications_" + userId, enabled).apply();
    }

    // ---- Reservations table: the names the Profile stats read ----
    // The Reservations part creates this table. Keep these names and formats:
    //   date       -> "yyyy-MM-dd"   e.g. "2026-12-05"
    //   start_time -> "HH:mm" (24h)  e.g. "09:00"
    //   end_time   -> "HH:mm" (24h)  e.g. "11:00"
    // Until the table exists, the Profile shows 0 bookings and no next booking.

    public static final String TABLE_RESERVATIONS = "reservations";
    public static final String COL_RES_ID = "id";
    public static final String COL_RES_USER_ID = "user_id";
    public static final String COL_RES_ROOM_NAME = "room_name";
    public static final String COL_RES_DATE = "date";
    public static final String COL_RES_START = "start_time";
    public static final String COL_RES_END = "end_time";
    public static final String COL_RES_STATUS = "status";

    public static final String RES_STATUS_UPCOMING = "Upcoming";
    public static final String RES_STATUS_CHECKED_IN = "Checked In";
    public static final String RES_STATUS_COMPLETED = "Completed";
    public static final String RES_STATUS_CANCELLED = "Cancelled";

    /** Everything the Profile page shows about the user. */
    public static class UserProfile {
        public long id;
        public String firstName;
        public String lastName;
        public String email;
        public String mobile;
        public String username;

        public String getFullName() {
            return ((firstName == null ? "" : firstName) + " "
                    + (lastName == null ? "" : lastName)).trim();
        }
    }

    /** The three numbers at the top of the Profile page. */
    public static class ProfileStats {
        public int totalBookings;   // all reservations except cancelled
        public double totalHours;   // hours across those reservations
        public int upcomingCount;   // not cancelled/completed and not ended yet
    }

    /** The user's next reservation, for the "Next booking" card. */
    public static class NextBooking {
        public String roomName;
        public String building;     // null if the room isn't in the rooms table
        public int floor;
        public String date;
        public String startTime;
        public String endTime;
        public String status;
    }

    private static final String NOT_CANCELLED =
            COL_RES_STATUS + " <> '" + RES_STATUS_CANCELLED + "'";
    private static final String NOT_FINISHED =
            COL_RES_STATUS + " NOT IN ('" + RES_STATUS_CANCELLED + "','" + RES_STATUS_COMPLETED + "')"
            + " AND datetime(" + COL_RES_DATE + " || ' ' || " + COL_RES_END + ")"
            + " > datetime('now','localtime')";

    /** Returns the user, or null if no user has that id. */
    public UserProfile getUserProfile(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_USERS, null, COL_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}, null, null, null)) {
            if (!c.moveToFirst()) return null;
            UserProfile u = new UserProfile();
            u.id = c.getLong(c.getColumnIndexOrThrow(COL_USER_ID));
            u.firstName = c.getString(c.getColumnIndexOrThrow(COL_FIRST_NAME));
            u.lastName = c.getString(c.getColumnIndexOrThrow(COL_LAST_NAME));
            u.email = c.getString(c.getColumnIndexOrThrow(COL_EMAIL));
            u.mobile = c.getString(c.getColumnIndexOrThrow(COL_MOBILE));
            u.username = c.getString(c.getColumnIndexOrThrow(COL_USERNAME));
            return u;
        }
    }

    /** Live counts, worked out from the reservations table every time. */
    public ProfileStats getProfileStats(long userId) {
        ProfileStats stats = new ProfileStats();
        SQLiteDatabase db = getReadableDatabase();
        if (!tableExists(db, TABLE_RESERVATIONS)) return stats;

        String[] args = {String.valueOf(userId)};
        String totals = "SELECT COUNT(*), IFNULL(SUM((julianday(" + COL_RES_DATE + " || ' ' || " + COL_RES_END + ")"
                + " - julianday(" + COL_RES_DATE + " || ' ' || " + COL_RES_START + ")) * 24), 0)"
                + " FROM " + TABLE_RESERVATIONS
                + " WHERE " + COL_RES_USER_ID + " = ? AND " + NOT_CANCELLED;
        try (Cursor c = db.rawQuery(totals, args)) {
            if (c.moveToFirst()) {
                stats.totalBookings = c.getInt(0);
                stats.totalHours = Math.round(c.getDouble(1) * 10) / 10.0; // 1 decimal place
            }
        }

        String upcoming = "SELECT COUNT(*) FROM " + TABLE_RESERVATIONS
                + " WHERE " + COL_RES_USER_ID + " = ? AND " + NOT_FINISHED;
        try (Cursor c = db.rawQuery(upcoming, args)) {
            if (c.moveToFirst()) stats.upcomingCount = c.getInt(0);
        }
        return stats;
    }

    /** The soonest reservation that hasn't ended yet, or null if there is none. */
    public NextBooking getNextBooking(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        if (!tableExists(db, TABLE_RESERVATIONS)) return null;

        String sql = "SELECT r." + COL_RES_ROOM_NAME + ", r." + COL_RES_DATE + ", r." + COL_RES_START
                + ", r." + COL_RES_END + ", r." + COL_RES_STATUS
                + ", rm." + COLUMN_BUILDING + ", rm." + COLUMN_FLOOR
                + " FROM " + TABLE_RESERVATIONS + " r"
                + " LEFT JOIN " + TABLE_ROOMS + " rm ON rm." + COLUMN_ROOM_NAME + " = r." + COL_RES_ROOM_NAME
                + " WHERE r." + COL_RES_USER_ID + " = ?"
                + " AND r." + COL_RES_STATUS + " NOT IN ('" + RES_STATUS_CANCELLED + "','" + RES_STATUS_COMPLETED + "')"
                + " AND datetime(r." + COL_RES_DATE + " || ' ' || r." + COL_RES_END + ") > datetime('now','localtime')"
                + " ORDER BY r." + COL_RES_DATE + ", r." + COL_RES_START
                + " LIMIT 1";
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(userId)})) {
            if (!c.moveToFirst()) return null;
            NextBooking b = new NextBooking();
            b.roomName = c.getString(0);
            b.date = c.getString(1);
            b.startTime = c.getString(2);
            b.endTime = c.getString(3);
            b.status = c.getString(4);
            b.building = c.isNull(5) ? null : c.getString(5);
            b.floor = c.isNull(6) ? 0 : c.getInt(6);
            return b;
        }
    }

    /** True if another account (not this user) already uses the email. */
    public boolean isEmailTakenByOtherUser(String email, long userId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT " + COL_USER_ID + " FROM " + TABLE_USERS
                        + " WHERE LOWER(" + COL_EMAIL + ") = LOWER(?) AND " + COL_USER_ID + " <> ?",
                new String[]{email.trim(), String.valueOf(userId)})) {
            return c.moveToFirst();
        }
    }

    /** Edit Profile. Returns true if the row was updated. */
    public boolean updateUserInfo(long userId, String firstName, String lastName,
                                  String email, String mobile) {
        ContentValues values = new ContentValues();
        values.put(COL_FIRST_NAME, firstName.trim());
        values.put(COL_LAST_NAME, lastName.trim());
        values.put(COL_EMAIL, email.trim());
        values.put(COL_MOBILE, mobile.trim());
        return getWritableDatabase().update(TABLE_USERS, values, COL_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}) == 1;
    }

    /** True if password is this user's current password (same check as Login). */
    public boolean checkPassword(long userId, String password) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT 1 FROM " + TABLE_USERS
                        + " WHERE " + COL_USER_ID + " = ? AND " + COL_PASSWORD + " = ?",
                new String[]{String.valueOf(userId), password})) {
            return c.moveToFirst();
        }
    }

    /** Change Password. Saved the same way Register Step 3 saves it. */
    public boolean updatePassword(long userId, String newPassword) {
        ContentValues values = new ContentValues();
        values.put(COL_PASSWORD, newPassword);
        return getWritableDatabase().update(TABLE_USERS, values, COL_USER_ID + " = ?",
                new String[]{String.valueOf(userId)}) == 1;
    }

    private static boolean tableExists(SQLiteDatabase db, String table) {
        try (Cursor c = db.rawQuery(
                "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?",
                new String[]{table})) {
            return c.moveToFirst();
        }
    }

    // ---- Formatting helpers for the Profile page ----

    /** "2026-12-05", "09:00", "11:00"  ->  "Sat, Dec 5 · 9:00 – 11:00 AM" */
    public static String formatBookingTime(String date, String start, String end) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date);
            SimpleDateFormat in = new SimpleDateFormat("HH:mm", Locale.US);
            Date s = in.parse(start);
            Date e = in.parse(end);
            SimpleDateFormat hm = new SimpleDateFormat("h:mm", Locale.US);
            SimpleDateFormat ampm = new SimpleDateFormat("a", Locale.US);

            String startText = hm.format(s);
            if (!ampm.format(s).equals(ampm.format(e))) {
                startText += " " + ampm.format(s);   // "11:00 AM – 1:00 PM"
            }
            return new SimpleDateFormat("EEE, MMM d", Locale.US).format(d)
                    + " · " + startText + " – " + hm.format(e) + " " + ampm.format(e);
        } catch (ParseException | NullPointerException ex) {
            return date + " · " + start + " – " + end;
        }
    }
}
