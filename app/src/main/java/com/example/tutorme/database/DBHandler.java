package com.example.tutorme.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DBHandler extends SQLiteOpenHelper {

    // creating a constant variables for our database.
    // below variable is for our database name.
    private static final String DB_NAME = "tutormedb";

    // below int is our database version
    private static final int DB_VERSION = 2;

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

        query = "CREATE TABLE " + "schedule" + " ("
                + "sessionid" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "userid" + " INTEGER,"
                + "date" + " DATETIME,"
                + "startTime" + " TIME,"
                + "endTime" + " TIME,"
                + "isAvail" + " BOOLEAN,"
                + "FOREIGN KEY(userid) REFERENCES users(userid));";

        // calling a exec sql method to execute above sql query
        db.execSQL(query);

        query = "CREATE TABLE " + "tutorApplications" + " ("
                + "userid" + " INTEGER PRIMARY KEY,"
                + "FOREIGN KEY(userid) REFERENCES users(userid));";

        db.execSQL(query);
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

    public boolean addScheduleSession(Context context, int userid, String date, String startTime, String endTime, boolean isAvail ) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("userid", userid);
        values.put("date", date);
        values.put("startTime", startTime);
        values.put("endTime", endTime);
        values.put("isAvail", 1); // Store boolean as 1 (true) or 0 (false)

        try {
            db.insertOrThrow("schedule", null, values);
        } catch (SQLiteConstraintException e) {
            // Handle the case where the email already exists
            return false;
        } finally {
            db.close();
        }
        return true;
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
        String[] userInfo = new String[3];
        SQLiteDatabase db= this.getReadableDatabase();
        String query = "SELECT * FROM users WHERE email = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});

        if (cursor.moveToFirst()) {
            do {
                userInfo[0] = cursor.getString(3);
                userInfo[1] = cursor.getString(4);
                userInfo[2] = cursor.getString(5);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return userInfo;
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
