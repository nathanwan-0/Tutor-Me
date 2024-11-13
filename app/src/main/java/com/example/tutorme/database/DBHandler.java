package com.example.tutorme.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.text.TextUtils;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DBHandler extends SQLiteOpenHelper {

    // database name
    private static final String DB_NAME = "tutormedb";

    // database version - to be incremented on table changes
    private static final int DB_VERSION = 9;

    // constructor for database handler
    public DBHandler(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // users table to hold info on all students, tutors, and admin
        String query = "CREATE TABLE " + "users" + " ("
                + "userId" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "email" + " TEXT UNIQUE,"
                + "pass" + " TEXT,"
                + "firstName" + " TEXT,"
                + "lastName" + " TEXT,"
                + "role" + " INTEGER,"
                + "verified" + " BOOLEAN,"
                + "profPic" + " TEXT)";

        db.execSQL(query);

        // tutorSchedules holds all published tutor availability
        query = "CREATE TABLE " + "tutorSchedules" + " ("
                + "sessionId" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "tutorId" + " INTEGER,"
                + "date" + " DATETIME,"
                + "startTime" + " TIME,"
                + "endTime" + " TIME,"
                + "gradeLevel" + " TEXT,"
                + "subject" + " TEXT,"
                + "isAvail" + " BOOLEAN,"
                + "FOREIGN KEY(tutorId) REFERENCES users(userId));";

        db.execSQL(query);

        // studentSchedules holds all published student desired sessions
        query = "CREATE TABLE " + "studentSchedules" + " ("
                + "sessionId" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "studentId" + " INTEGER,"
                + "date" + " DATETIME,"
                + "startTime" + " TIME,"
                + "endTime" + " TIME,"
                + "gradeLevel" + " TEXT,"
                + "subject" + " TEXT,"
                + "isAvail" + " BOOLEAN,"
                + "FOREIGN KEY(studentId) REFERENCES users(userId));";
        db.execSQL(query);

        // appointments hold all confirmed matches for student and tutor scheduling times
        query = "CREATE TABLE " + "appointments" + " ("
                + "appointmentId" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "studentSession" + " INTEGER,"
                + "tutorSession" + " INTEGER,"
                + "FOREIGN KEY(studentSession) REFERENCES studentSchedules(sessionId), "
                + "FOREIGN KEY(tutorSession) REFERENCES tutorSchedules(sessionId));";

        db.execSQL(query);

        // tutorApplications holds the applications from student accounts to move to tutor accounts
        query = "CREATE TABLE " + "tutorApplications" + " ("
                + "userId" + " INTEGER PRIMARY KEY,"
                + "FOREIGN KEY(userid) REFERENCES users(userid));";

        db.execSQL(query);

        // Chat messages
        query = "CREATE TABLE " + "chatMessages" + " ("
                + "messageId" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "senderUserId" + " INTEGER, "
                + "receiverUserId" + " INTEGER, "
                + "messageText" + " TEXT, "
                + "timestamp" + " DATETIME DEFAULT CURRENT_TIMESTAMP)";

        db.execSQL(query);
    }

    public boolean checkMatch(long sessionId, String persona) {
        // this will get all the information about the desired session with the provided sessionId
        String[] sessionInfo = getSessionInfo(sessionId, persona + "Schedules");

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        int userId = Integer.parseInt(sessionInfo[0]); // get userId
        String date = sessionInfo[1]; // get date
        String startTime = sessionInfo[2]; // get start time
        String endTime = sessionInfo[3]; // get end time
        String gradeLevel = sessionInfo[4]; // get grade level
        String subject = sessionInfo[5]; // get subject
        String secondPersona;
        String query;
        String timeCondition;

        if (Objects.equals(persona, "student")) {
            secondPersona = "tutor";
            timeCondition = "startTime <= ? AND endTime >= ?";
        } else {
            secondPersona = "student";
            timeCondition = "startTime >= ? AND endTime <= ?";
        }

        try {
            // find a matching session from the opposite persona table
            query = "SELECT sessionId, " + secondPersona + "Id FROM " + secondPersona + "Schedules " +
                    "WHERE date = ? AND " + timeCondition + " AND gradeLevel = ? AND subject = ? " +
                    "AND isAvail = 1";

            cursor = db.rawQuery(query, new String[]{date, startTime, endTime, gradeLevel, subject});
            Log.d("Query Executed", query);

            if (cursor != null) {
                Log.d("Cursor Count", "Count: " + cursor.getCount());

                while (cursor.moveToNext()) {
                    // get userId and sessionId for the match
                    int secondSessionId = cursor.getInt(0); // get the session id from the other table
                    int oppId = cursor.getInt(1); // get the tutor id from the tutorSchedules table

                    if (userId != oppId) { // make sure that the tutor is not scheduled with themself
                        // session is now not available for future
                        String updateQuery = "UPDATE tutorSchedules SET isAvail = 0 WHERE sessionid = ?";
                        db.execSQL(updateQuery, new Object[]{secondSessionId});

                        int sessionIdInt = (int) sessionId; // cast to int

                        setUnavailable(sessionIdInt, persona + "Schedules");
                        setUnavailable(secondSessionId, secondPersona + "Schedules");
                        addAppointment(sessionIdInt, secondSessionId);

                        return true;
                    }
                }
            }

        } catch (Exception e) {
            Log.e("DB Error", "Error matching sessions: " + e.getMessage());

        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return false;  // No match found
    }

    /***
     * Gets all the information regarding a certain session, found using its sessionId
     * @param sessionId - long provided to get information about a specific Schedule session
     * @param scheduleName - the table of users (student or tutor) to search for the session
     * @return sessionInfo - String array of all the information pertaining to the query session
     */
    public String[] getSessionInfo(long sessionId, String scheduleName) {
        String[] sessionInfo = new String[7];
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + scheduleName + " WHERE sessionid = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(sessionId)});

        if (cursor.moveToFirst()) {
            sessionInfo[0] = cursor.getString(1); // get Id
            sessionInfo[1] = cursor.getString(2); // get date
            sessionInfo[2] = cursor.getString(3); // get startTime
            sessionInfo[3] = cursor.getString(4); // get endTime
            sessionInfo[4] = cursor.getString(5); // get gradeLevel
            sessionInfo[5] = cursor.getString(6); // get subject
        }
        cursor.close();
        db.close();

        return sessionInfo;
    }

    public void setProfPic(String userEmail, String profPic) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            String updateQuery = "UPDATE users SET profPic = ? WHERE email = ?";
            db.execSQL(updateQuery, new Object[]{profPic, userEmail});
        } catch (Exception e) {
            Log.e("DB Error", "Error updating user permissions: " + e.getMessage());
        }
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

    /***
     *
     * @param userEmail - e-mail provided by the new user
     * @param userPass - password provided by the new user
     * @param userFirstName - users first name
     * @param userLastName - users last name
     * @param role - the role for the new user; provided in case admin or tutor account needed
     * @return boolean - to see if the new user was created or if the e-mail exists
     */
    public boolean addNewUser(String userEmail, String userPass, String userFirstName,
                              String userLastName, Integer role) {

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
        values.put("firstName", userFirstName);
        values.put("lastName", userLastName);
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

    /***
     * Sets a given session to unavailable
     * @param sessionId - the session to be made unavailable
     * @param scheduleName - which schedule this session is in - students or tutors
     */
    public void setUnavailable(long sessionId, String scheduleName) {
        SQLiteDatabase db = this.getReadableDatabase();
        String updateQuery = "UPDATE " + scheduleName + " SET isAvail = 0 WHERE sessionid = ?";
        db.execSQL(updateQuery, new Object[]{sessionId});
    }

    /***
     * Adds a created appointment to the appointments table after a match is found
     * @param studentSession - the student session added to table
     * @param tutorSession - the tutor session added to table
     */
    public void addAppointment(int studentSession, int tutorSession) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("studentSession", studentSession);
        values.put("tutorSession", tutorSession);


        try {
            db.insertOrThrow("appointments", null, values);
        } finally {
            db.close();
        }
    }

    /***
     * Amount of sessions that a given user has received
     * @param userId - the user to be checked
     * @return count - an int indicating how many appointments a user has received
     */
    public int userCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT COUNT(userid) as studentCount FROM studentSessions WHERE userId = ? " +
                "AND isAvail = 0";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();

        return count;
    }

    /***
     * Allows student accounts to apply to be tutor accounts
     * @param userId - the userId of the person applying
     */
    public void addNewApplication(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("userId", userId);
        try {
            db.insertOrThrow("tutorApplications", null, values);
        } catch (SQLiteConstraintException e) {
            // Handle the case where the email already exists
        } finally {
            db.close();
        }
    }

    /***
     * Adds a session to the schedule for a tutor or student
     * @param userId - the user making the request
     * @param date - date of the session
     * @param startTime - time the session commences
     * @param endTime - time the session finishes
     * @param gradeLevel - grade level for that session
     * @param subject - subject covered during the session
     * @param schedule - which schedule the user wants to add to - as tutor or student
     * @return sessionId - the ID of the newly created session
     */
    public long addScheduleSession(String userId, String date, String startTime, String endTime,
                                   String gradeLevel, String subject, String schedule) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        if (Objects.equals(schedule, "tutorSchedules")) {
            values.put("tutorId", Integer.parseInt(userId));
        } else {
            values.put("studentId", Integer.parseInt(userId));
        }
        values.put("date", date);
        values.put("startTime", startTime);
        values.put("endTime", endTime);
        values.put("gradeLevel", gradeLevel);
        values.put("subject", subject);
        values.put("isAvail", 1); // default as available for scheduled slot

        long sessionId;

        try {
            sessionId = db.insertOrThrow(schedule, null, values);
        } finally {
            db.close();
        }
        return sessionId;
    }

    /***
     * Checks the provided email and pass against the database to see if proper credentials
     * @param email - email used by user to be checked
     * @param password - password provided by user to be checked
     * @return boolean - true if proper credentials, false if not
     */
    public boolean checkUser(String email, String password) {

        SQLiteDatabase db = this.getReadableDatabase();
        String whereclause = "email=? and pass=?"; // ?'s will be replaced according to whereargs on a 1 by 1 basis
        String[] whereargs = new String[]{email, password};
        Cursor cursor = db.query(
                "users",
                new String[]{"email", "pass"},
                whereclause,
                whereargs,
                null, null, null
        );
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    /***
     * This method retrieves user information for display
     * @param email - user email used to search database
     * @return userInfo - array containing user Profile information
     */
    public String[] getProfInfo(String email) {
        String[] userInfo = new String[5];
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM users WHERE email = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});

        if (cursor.moveToFirst()) {
            do {
                userInfo[0] = cursor.getString(0); // get userId
                userInfo[1] = cursor.getString(3); // get first name
                userInfo[2] = cursor.getString(4); // get last name
                userInfo[3] = cursor.getString(5); // get role
                userInfo[4] = cursor.getString(7); // get profile picture
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        return userInfo;
    }

    /***
     * Method to get all the users and relevant information for a certain user type
     * @param role - specify which role to get info for; 0-students, 1-tutors, 2-admin
     * @return users - returns a map of all the specified users; each user map has their first and last name
     *               - more info can be added as users table expands
     */
    public List<Map<String, Object>> getUsers(int role) {
        List<Map<String, Object>> users = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE role = ?", new String[]{String.valueOf(role)});

        while (cursor.moveToNext()) {
            Map<String, Object> user = new HashMap<>();
            user.put("firstName", cursor.getString(3));
            user.put("lastName", cursor.getString(4));
            users.add(user);
        }
        cursor.close();
        db.close();
        return users;
    }

    /***
     * Provides a list of all userIds
     * @return users - list of all userIds
     */
    public List<Integer> getAllUsers() {
        List<Integer> users = new ArrayList<>();

        try (SQLiteDatabase db = this.getReadableDatabase(); Cursor cursor = db.rawQuery("SELECT userId FROM users", null)) {

            if (cursor.moveToFirst()) {
                do {
                    users.add(cursor.getInt(0));
                } while (cursor.moveToNext());
            }
        }
        return users;
    }

    /***
     * Gets the information about all schedule sessions for a given student or tutor
     * @param userId - the user to get sessions for
     * @param scheduleName - whether the student or tutor schedules table is used
     * @return sessions - a Map containing all session, each of which has a list of information
     */
    public List<Map<String, Object>> getSchedSession(String userId, String scheduleName) {
        List<Map<String, Object>> sessions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT sessionId, userId, date, startTime, endTime, " +
                "isAvail FROM " + scheduleName + " WHERE userId = ?";

        Cursor cursor = db.rawQuery(query, new String[]{userId});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Map<String, Object> session = new HashMap<>();
                session.put("sessionId", cursor.getString(0));
                session.put("userId", cursor.getString(1));
                session.put("date", cursor.getString(2));
                session.put("startTime", cursor.getString(3));
                session.put("endTime", cursor.getString(4));
                session.put("isAvail", cursor.getInt(5) > 0);
                sessions.add(session);
            }
            cursor.close();
        }

        db.close();
        return sessions;
    }

    /***
     * Gets all the appointments for a given user - either their student schedule or tutoring schedule
     * @param userId - the individual making the inquiry
     * @param persona - if the user is wanting to view their student or tutoring schedule; 'student' or 'tutor'
     * @return appointments - map of individual appointments; each appointment is a string with relevant info
     */
    public List<Map<String, Object>> getAppointments(String userId, String persona) {
        List<Map<String, Object>> appointments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        List<String> sessionIds = getUserSessions(userId, persona);
        String sessionIdsStr = TextUtils.join(",", sessionIds);

        sessionIdsStr = "'" + sessionIdsStr.replace(",", "','") + "'";

        String query = "SELECT appointmentId, studentSession, tutorSession FROM appointments " +
                "WHERE " + persona + "Session IN (" + sessionIdsStr + ")";


        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Map<String, Object> appointment = new HashMap<>();
                appointment.put("appointmentId", cursor.getString(0));
                appointment.put("studentSession", cursor.getString(1));
                appointment.put("tutorSession", cursor.getString(2));

                appointments.add(appointment);
            }
            cursor.close();
        }

        db.close();

        return appointments;
    }

    private List<String> getUserSessions(String userId, String persona) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<String> sessionIds = new ArrayList<>();
        String sessionQuery = "SELECT sessionId FROM " + persona + "Schedules WHERE " + persona + "Id = ?";
        Cursor cursor = db.rawQuery(sessionQuery, new String[]{userId});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                sessionIds.add(cursor.getString(0));
            }
            cursor.close();
        }
        return sessionIds;
    }

    public List<Map<String, String>> getChatMessages(String senderUserId, String receiverUserId) {
        List<Map<String, String>> messages = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT messageText, timestamp FROM chatMessages WHERE (senderUserId = ? AND receiverUserId = ?) OR (senderUserId = ? AND receiverUserId = ?) ORDER BY timestamp ASC";
        Cursor cursor = db.rawQuery(query, new String[]{senderUserId, receiverUserId, receiverUserId, senderUserId});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Map<String, String> message = new HashMap<>();
                // Ensure that the values are strings
                message.put("messageText", cursor.getString(0)); // messageText
                message.put("timestamp", cursor.getString(1)); // timestamp
                messages.add(message);
            }
            cursor.close();
        }

        db.close();
        return messages;
    }

    public void sendChatMessage(String senderUserId, String receiverUserId, String messageText) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            String insertQuery = "INSERT INTO chatMessages (senderUserId, receiverUserId, messageText) VALUES (?, ?, ?)";
            db.execSQL(insertQuery, new Object[]{senderUserId, receiverUserId, messageText});
        } catch (Exception e) {
            Log.e("DB Error", "Error inserting chat message: " + e.getMessage());
        }
    }

    public Map<String, String> getUserById(int userId) {
        Map<String, String> user = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT userId, firstName, lastName, email FROM users WHERE userId = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor != null && cursor.moveToFirst()) {
            user.put("userId", String.valueOf(cursor.getInt(cursor.getColumnIndex("userId"))));
            user.put("firstName", cursor.getString(cursor.getColumnIndex("firstName")));
            user.put("lastName", cursor.getString(cursor.getColumnIndex("lastName")));
            user.put("email", cursor.getString(cursor.getColumnIndex("email")));
            cursor.close();
        }
        db.close();
        return user;
    }


    /***
     * Returns a list of all the users who have applied to become a tutor
     * @return applications - the list of users who have applied
     */
    public List<Integer> getApplications() {
        List<Integer> applications = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = null;
        try {
            String query = "SELECT userId FROM tutorApplications";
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

    /***
     * Method to change permissions of a user to tutor if they are accepted
     * @param userId - the user who has applied
     * @param decision - whether the user application is accepted or not
     */
    public void handleApplications(int userId, Boolean decision) {
        if (decision) {
            changePermissions(userId, 1);
        }
        deleteApplication(userId);
    }

    /***
     * Change a given users role to the role specified
     * @param userId - the user whose role is to be changed
     * @param newRole - the new role for that user
     */
    public void changePermissions(int userId, int newRole) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            String updateQuery = "UPDATE users SET role = ? WHERE userId = ?";
            db.execSQL(updateQuery, new Object[]{newRole, userId});
        } catch (Exception e) {
            Log.e("DB Error", "Error updating user permissions: " + e.getMessage());
        }
    }

    /***
     * Removes an application from the list after being reviewed
     * @param userId - the user whose application will be removed
     */
    public void deleteApplication(int userId) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            String deleteQuery = "DELETE FROM tutorApplications WHERE userId = ?";
            db.execSQL(deleteQuery, new Object[]{userId});
        } catch (Exception e) {
            Log.e("DB Error", "Error deleting user ID from tutorApplications: " + e.getMessage());
        }
    }

    /***
     * Method to remove an appointment from the appointments table
     * @param appointmentId - the appointment to be removed
     */
    public boolean deleteAppointment(int appointmentId) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            String deleteQuery = "DELETE FROM appointments WHERE appointmentId = ?";
            db.execSQL(deleteQuery, new Object[]{appointmentId});
            return true;
        } catch (Exception e) {
            Log.e("DB Error", "Error deleting user ID from tutorApplications: " + e.getMessage());
            return false;
        }
    }

    /***
     * Remove a certain user from the list of users
     * @param userId - user to be removed
     */
    public void deleteUser(int userId) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            String deleteQuery = "DELETE FROM users WHERE userId = ?";
            db.execSQL(deleteQuery, new Object[]{userId});
        } catch (Exception e) {
            Log.e("DB Error", "Error deleting user ID from tutorApplications: " + e.getMessage());
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // this method is called to check if the table exists already.
        // if it does, that table is dropped to provide updates
        db.execSQL("DROP TABLE IF EXISTS " + "users");
        db.execSQL("DROP TABLE IF EXISTS " + "tutorApplications");
        db.execSQL("DROP TABLE IF EXISTS " + "tutorSchedules");
        db.execSQL("DROP TABLE IF EXISTS " + "studentSchedules");
        db.execSQL("DROP TABLE IF EXISTS " + "appointments");
        onCreate(db);
    }
}

