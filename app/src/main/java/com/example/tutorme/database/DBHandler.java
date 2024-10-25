package com.example.tutorme.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DBHandler extends SQLiteOpenHelper {

    // creating a constant variables for our database.
    // below variable is for our database name.
    private static final String DB_NAME = "tutormedb";

    // below int is our database version
    private static final int DB_VERSION = 4;

    // creating a constructor for our database handler.
    public DBHandler(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // below method is for creating our databases by running a sqlite query
    @Override
    public void onCreate(SQLiteDatabase db) {
        // creating sqlite query
        // setting our column names
        // along with their data types
        String query = "CREATE TABLE " + "users" + " ("
                + "userid" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "email" + " TEXT UNIQUE,"
                + "pass" + " TEXT,"
                + "fname" + " TEXT,"
                + "lname" + " TEXT,"
                + "role" + " INTEGER,"
                + "verified" + " BOOLEAN)";


        // calling a exec sql method to execute above sql query
        db.execSQL(query);

        query = "CREATE TABLE " + "tutorSchedules" + " ("
                + "sessionid" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "tutorid" + " INTEGER,"
                + "date" + " DATETIME,"
                + "startTime" + " TIME,"
                + "endTime" + " TIME,"
                + "gradeLevel" + " TEXT,"
                + "subject" + " TEXT,"
                + "isAvail" + " BOOLEAN,"
                + "FOREIGN KEY(tutorid) REFERENCES users(userid));";

        // calling a exec sql method to execute above sql query
        db.execSQL(query);

        query = "CREATE TABLE " + "studentSchedules" + " ("
                + "sessionid" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "studentid" + " INTEGER,"
                + "date" + " DATETIME,"
                + "startTime" + " TIME,"
                + "endTime" + " TIME,"
                + "gradeLevel" + " TEXT,"
                + "subject" + " TEXT,"
                + "FOREIGN KEY(studentid) REFERENCES users(userid));";

        // calling a exec sql method to execute above sql query
        db.execSQL(query);

        query = "CREATE TABLE " + "tutorApplications" + " ("
                + "userid" + " INTEGER PRIMARY KEY,"
                + "FOREIGN KEY(userid) REFERENCES users(userid));";

        db.execSQL(query);
    }

    public boolean checkMatch(String studentid, String date, String startTime, String endTime, String gradeLevel, String subject) {
        SQLiteDatabase db=this.getReadableDatabase();
        Cursor cursor = null;
        int tutorId = -1; // default -1 in case no matching session found

        try {
            // find a matching session
            String query = "SELECT tutorid, sessionid FROM tutorSchedules WHERE date = ? AND startTime = ? " +
                    "AND endTime = ? AND gradeLevel = ? AND subject = ? AND isAvail = 1 LIMIT 1";

            cursor = db.rawQuery(query, new String[]{date, startTime, endTime, gradeLevel, subject});

            if (cursor != null && cursor.moveToFirst()) {
                // get tutorId and sessionId for the match
                tutorId = cursor.getInt(1);
                int sessionId = cursor.getInt(0);
                // session is now not available for future
                String updateQuery = "UPDATE sessions SET isAvail = 0 WHERE sessionId = ?";
                db.execSQL(updateQuery, new Object[]{sessionId});

                // for future: call method to update Appointments with the match using studentid, tutorid & info on session

                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return false;  // No match found
    }

    public boolean addNewUser(Context context, String userEmail, String userPass, String userFName, String userLName, Integer role) {

        // on below line we are creating a variable for
        // our sqlite database and calling writable method
        // as we are writing data in our database.
        SQLiteDatabase db = this.getWritableDatabase();

        // on below line we are creating a
        // variable for content values.
        ContentValues values = new ContentValues();

        // on below line we are passing all values
        // along with its key and value pair.
        values.put("email", userEmail);
        values.put("pass", userPass);
        values.put("fname", userFName);
        values.put("lname", userLName);
        values.put("role", role);
        values.put("verified", false);

        try {
            db.insertOrThrow("users", null, values);
        } catch (SQLiteConstraintException e) {
            // Handle the case where the email already exists
            return false;
        } finally {
            db.close();
        }
        return true;
    }

    public boolean addNewApplication(Context context, int userid) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("userid", userid);
        try {
            db.insertOrThrow("tutorApplications", null, values);
        } catch (SQLiteConstraintException e) {
            // Handle the case where the email already exists
            return false;
        } finally {
            db.close();
        }
        return true;
    }

    public void addScheduleSession(String userid, String date, String startTime, String endTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("tutorid", Integer.parseInt(userid));
        values.put("date", date);
        values.put("startTime", startTime);
        values.put("endTime", endTime);
        values.put("isAvail", 1); // default as available for scheduled slot

        try {
            db.insertOrThrow("tutorSchedules", null, values);
        } catch (SQLiteConstraintException e) {
            // Handle the case where the email already exists
        } finally {
            db.close();
        }
    }

    public boolean checkUser(String email, String password){
        // checks the provided email and pass against the database
        // if there is a match, true
        SQLiteDatabase db=this.getReadableDatabase();
        String whereclause = "email=? and pass=?"; // ?'s will be replaced according to whereargs on a 1 by 1 basis
        String[] whereargs = new String[]{email, password};
        Cursor cursor = db.query(
                "users",
                new String[]{"email","pass"},
                whereclause,
                whereargs,
                null,null,null
        );
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    /*** This method retrieves user information for display
     *
     * @param email - user email used to search database
     * @return userInfo - array containing user Profile information
     */
    public  String[] getProfInfo(String email) {
        String[] userInfo = new String[4];
        SQLiteDatabase db= this.getReadableDatabase();
        String query = "SELECT * FROM users WHERE email = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});

        if (cursor.moveToFirst()) {
            do {
                userInfo[0] = cursor.getString(0);
                userInfo[1] = cursor.getString(3);
                userInfo[2] = cursor.getString(4);
                userInfo[3] = cursor.getString(5);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return userInfo;
    }

    public List<Map<String, Object>> getSchedSession(String userid, String date) {
        List<Map<String, Object>> sessions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT sessionid, userid, date, starttime, endtime, isavailable FROM " +
        "schedule WHERE date = ? AND userid = ?";

        Cursor cursor = db.rawQuery(query, new String[]{date, userid});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Map<String, Object> session = new HashMap<>();
                session.put("sessionId", cursor.getString(0));
                session.put("userId", cursor.getString(1));
                session.put("date", cursor.getString(2));
                session.put("startTime", cursor.getString(3));
                session.put("endTime", cursor.getString(4));
                session.put("isAvailable", cursor.getInt(5) > 0);
                sessions.add(session);

            }
            cursor.close();
        }

        db.close();
        return sessions;
    }

    public List<Integer> getApplications() {
        List<Integer> applications = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = null;
        try {
            String query = "SELECT userid FROM " + "users";
            cursor = db.rawQuery(query, null);

            if (cursor.moveToFirst()) {
                do {
                    applications.add(cursor.getInt(0));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return applications;
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // this method is called to check if the table exists already.
        db.execSQL("DROP TABLE IF EXISTS " + "users");
        db.execSQL("DROP TABLE IF EXISTS " + "tutorApplications");
        db.execSQL("DROP TABLE IF EXISTS " + "schedule");
        onCreate(db);
    }
}

