package com.example.tutorme.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ScheduleManager {
    private static DBHandler dbHandler;

    public static void initialize(Context context) {
        if (dbHandler == null) {
            dbHandler = new DBHandler(context); // Initialize the DBHandler once
        }
    }

    /***
     * Gets all the information regarding a certain session, found using its sessionId
     * @param sessionId - long provided to get information about a specific Schedule session
     * @param scheduleName - the table of users (student or tutor) to search for the session
     * @return sessionInfo - String array of all the information pertaining to the query session
     */
    public static String[] getSessionInfo(long sessionId, String scheduleName){
        String[] sessionInfo = new String[7];
        SQLiteDatabase db = dbHandler.getReadableDb();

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

    /***
     * Sets a given session to unavailable
     * @param sessionId - the session to be made unavailable
     * @param scheduleName - which schedule this session is in - students or tutors
     */
    public static void setUnavailable(long sessionId, String scheduleName){
        SQLiteDatabase db = dbHandler.getReadableDb();
        String updateQuery = "UPDATE "+scheduleName+" SET isAvail = 0 WHERE sessionid = ?";
        db.execSQL(updateQuery, new Object[]{sessionId});
    }

    /***
     * Adds a created appointment to the appointments table after a match is found
     * @param studentSession - the student session added to table
     * @param tutorSession - the tutor session added to table
     */
    public static void addAppointment(int studentSession, int tutorSession) {
        SQLiteDatabase db = dbHandler.getWritableDb();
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
    public static long addScheduleSession(String userId, String date, String startTime, String endTime,
                                          String gradeLevel, String subject, String schedule) {
        SQLiteDatabase db = dbHandler.getWritableDb();
        ContentValues values = new ContentValues();
        if (Objects.equals(schedule, "tutorSchedules")) {
            values.put("tutorId", Integer.parseInt(userId));
        }else {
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

    static List<String> getUserSessions(String userId, String persona){
        SQLiteDatabase db = dbHandler.getReadableDb();
        List<String> sessionIds = new ArrayList<>();
        String sessionQuery = "SELECT sessionId FROM "+persona+"Schedules WHERE "+persona+"Id = ?";
        Cursor cursor = db.rawQuery(sessionQuery, new String[]{userId});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                sessionIds.add(cursor.getString(0));
            }
            cursor.close();
        }
        return sessionIds;
    }

}
