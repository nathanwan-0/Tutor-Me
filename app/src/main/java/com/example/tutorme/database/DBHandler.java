package com.example.tutorme.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DBHandler extends SQLiteOpenHelper {

    // creating a constant variables for our database.
    // below variable is for our database name.
    private static final String DB_NAME = "tutormedb";

    // below int is our database version
    private static final int DB_VERSION = 5;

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
                + "isAvail" + " BOOLEAN,"
                + "FOREIGN KEY(studentid) REFERENCES users(userid));";
        db.execSQL(query);

        query = "CREATE TABLE " + "appointments" + " ("
                + "appointmentid" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "studentid" + " INTEGER,"
                + "tutorid" + " INTEGER,"
                + "date" + " DATETIME,"
                + "startTime" + " TIME,"
                + "endTime" + " TIME,"
                + "gradeLevel" + " TEXT,"
                + "subject" + " TEXT,"
                + "FOREIGN KEY(tutorid) REFERENCES users(userid), "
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

        try {
            // find a matching session
            String query = "SELECT tutorid, sessionid FROM tutorSchedules WHERE date = ? AND startTime = ? " +
                    "AND endTime = ? AND gradeLevel = ? AND subject = ? AND isAvail = 1 LIMIT 1";

            cursor = db.rawQuery(query, new String[]{date, startTime, endTime, gradeLevel, subject});

            if (cursor != null && cursor.moveToFirst()) {
                // get tutorid and sessionid for the match
                int tutorid = cursor.getInt(1); // get the tutor id from the tutorSchedules table
                int sessionId = cursor.getInt(0); // get the session id from the tutorSchedules table
                int intStudentId = Integer.parseInt(studentid);

                // session is now not available for future
                String updateQuery = "UPDATE tutorSchedules SET isAvail = 0 WHERE sessionid = ?";
                db.execSQL(updateQuery, new Object[]{sessionId});

                this.addAppointment(intStudentId, tutorid, date, startTime, endTime, gradeLevel, subject);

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

    public boolean isEmailExists(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM users WHERE email = ?";
        Cursor cursor = db.rawQuery(query, new String[]{userEmail});

        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        db.close();
        return exists;
    }

    public boolean addNewUser(String userEmail, String userPass, String userFName, String userLName, Integer role) {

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

    public void addAppointment(int studentid, int tutorid, String date, String startTime, String endTime,
                               String gradeLevel, String subject) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();


        values.put("studentid", studentid);
        values.put("tutorid", tutorid);
        values.put("date", date);
        values.put("startTime", startTime);
        values.put("endTime", endTime);
        values.put("gradeLevel", gradeLevel);
        values.put("subject", subject);

        try {
            db.insertOrThrow("appointments", null, values);
        } catch (SQLiteConstraintException e) {
            // Handle the case where the email already exists
        } finally {
            db.close();
        }
    }

    public int userCounts(int userid) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT COUNT(userid) as studentCount FROM appointments WHERE userid = ?";

        return 0;
    }

    public void addNewApplication(int userid) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("userid", userid);
        try {
            db.insertOrThrow("tutorApplications", null, values);
        } catch (SQLiteConstraintException e) {
            // Handle the case where the email already exists
        } finally {
            db.close();
        }
    }

    public void addScheduleSession(String userid, String date, String startTime, String endTime,
                                   String gradeLevel, String subject, String schedule) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        if (Objects.equals(schedule, "tutorSchedules")) {
            values.put("tutorid", Integer.parseInt(userid));
        }else {
            values.put("studentid", Integer.parseInt(userid));
        }
        values.put("date", date);
        values.put("startTime", startTime);
        values.put("endTime", endTime);
        values.put("gradeLevel", gradeLevel);
        values.put("subject", subject);
        values.put("isAvail", 1); // default as available for scheduled slot

        try {
            db.insertOrThrow(schedule, null, values);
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
                userInfo[0] = cursor.getString(0); // get userid
                userInfo[1] = cursor.getString(3); // get first name
                userInfo[2] = cursor.getString(4); // get last name
                userInfo[3] = cursor.getString(5); // get role
            } while (cursor.moveToNext());
        }
        cursor.close();
        return userInfo;
    }

    /***
     * Method to get all the users and relevant information for a certain user type
     * @param role - specify which role to get info for; 0-students, 1-tutors, 2-admin
     * @return users - returns a map of all the specified users; each user map has their first and last name
     *               - more info can be added as users table expands
     */
    public List<Map<String, Object>> getUsers(int role){
        List<Map<String, Object>> users = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE role = ?", new String[]{String.valueOf(role)});

        while (cursor.moveToNext()) {
            Map<String, Object> user = new HashMap<>();
            user.put("fname", cursor.getString(3));
            user.put("lname", cursor.getString(4));
            users.add(user);
        }
        cursor.close();
        db.close();
        return users;
    }

    public List<Integer> getAllUsers(){
        List<Integer> users = new ArrayList<>();

        try (SQLiteDatabase db = this.getReadableDatabase(); Cursor cursor = db.rawQuery("SELECT userid FROM users", null)) {

            if (cursor.moveToFirst()) {
                do {
                    users.add(cursor.getInt(0));
                } while (cursor.moveToNext());
            }
        }
        return users;
    }


    public List<Map<String, Object>> getSchedSession(String userid, String schedule) {
        List<Map<String, Object>> sessions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT sessionid, userid, date, starttime, endtime, " +
                "isavailable FROM " + schedule + " WHERE userid = ?";

        Cursor cursor = db.rawQuery(query, new String[]{userid});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Map<String, Object> session = new HashMap<>();
                session.put("sessionid", cursor.getString(0));
                session.put("userid", cursor.getString(1));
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

    /***
     * Gets all the appointments for a given user - either their student schedule or tutoring schedule
     * @param userid - the individual making the inquiry
     * @param persona - if the user is wanting to view their student or tutoring schedule; 'student' or 'tutor'
     * @return appointments - map of individual appointments; each appointment is a string with relevant info
     */
    public List<Map<String, Object>> getAppointments(String userid, String persona) {
        List<Map<String, Object>> appointments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String roleid = persona + "id";

        String query = "SELECT appointmentid, " + roleid + ", date, starttime, endtime " +
                "FROM appointments WHERE " + roleid + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{userid});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Map<String, Object> appointment = new HashMap<>();
                appointment.put("appointmentid", cursor.getString(0));
                appointment.put("studentid", cursor.getString(1));
                appointment.put("tutorid", cursor.getString(2));
                appointment.put("date", cursor.getString(3));
                appointment.put("startTime", cursor.getString(4));
                appointment.put("endTime", cursor.getString(5));
                appointment.put("gradeLevel", cursor.getString(6));
                appointment.put("subject", cursor.getString(7));

                appointments.add(appointment);
            }
            cursor.close();
        }

        db.close();
        return appointments;
    }

    public List<Integer> getApplications() {
        List<Integer> applications = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = null;
        try {
            String query = "SELECT userid FROM tutorApplications";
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

    public void handleApplications(int userid, Boolean decision) {
        if (decision) {
            changePermissions(userid, 1);
        }
        deleteApplication(userid);
    }

    /***
     * Change a given users role to the role specified
     * @param userid - the user whose role is to be changed
     * @param newRole - the new role for that user
     */
    public void changePermissions(int userid, int newRole) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            String updateQuery = "UPDATE users SET role = ? WHERE userid = ?";
            db.execSQL(updateQuery, new Object[]{newRole, userid});
        } catch (Exception e) {
            Log.e("DB Error", "Error updating user permissions: " + e.getMessage());
        }
    }

    public void deleteApplication(int userid) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            String deleteQuery = "DELETE FROM tutorApplications WHERE userid = ?";
            db.execSQL(deleteQuery, new Object[]{userid});
        } catch (Exception e) {
            Log.e("DB Error", "Error deleting user ID from tutorApplications: " + e.getMessage());
        }
    }

    public void deleteAppointment(int appointmentid) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            String deleteQuery = "DELETE FROM appointments WHERE appointmentid = ?";
            db.execSQL(deleteQuery, new Object[]{appointmentid});
        } catch (Exception e) {
            Log.e("DB Error", "Error deleting user ID from tutorApplications: " + e.getMessage());
        }
    }

    public void deleteUser(int userid) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            String deleteQuery = "DELETE FROM users WHERE userid = ?";
            db.execSQL(deleteQuery, new Object[]{userid});
        } catch (Exception e) {
            Log.e("DB Error", "Error deleting user ID from tutorApplications: " + e.getMessage());
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // this method is called to check if the table exists already.
        db.execSQL("DROP TABLE IF EXISTS " + "users");
        db.execSQL("DROP TABLE IF EXISTS " + "tutorApplications");
        db.execSQL("DROP TABLE IF EXISTS " + "tutorSchedules");
        db.execSQL("DROP TABLE IF EXISTS " + "studentSchedules");
        db.execSQL("DROP TABLE IF EXISTS " + "appointments");
        onCreate(db);
    }
}

