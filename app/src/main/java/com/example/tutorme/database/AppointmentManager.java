package com.example.tutorme.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class AppointmentManager {
    private static DBHandler dbHandler;

    public static void initialize(Context context) {
        if (dbHandler == null) {
            dbHandler = new DBHandler(context); // Initialize the DBHandler once
        }
    }

    /***
     * Gets all the appointments for a given user - either their student schedule or tutoring schedule
     * @param userId - the individual making the inquiry
     * @param persona - if the user is wanting to view their student or tutoring schedule; 'student' or 'tutor'
     * @return appointments - map of individual appointments; each appointment is a string with relevant info
     */
    public static List<Map<String, Object>> getAppointments(String userId, String persona) {
        List<Map<String, Object>> appointments = new ArrayList<>();
        SQLiteDatabase db = dbHandler.getReadableDb();

        String query = "SELECT appointmentId, studentId, tutorId, studentSession, tutorSession FROM " +
                "appointments WHERE "+persona+"Id = ?";

        Cursor cursor = db.rawQuery(query, new String[]{userId});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Map<String, Object> appointment = new HashMap<>();
                appointment.put("appointmentId", cursor.getString(0));
                appointment.put("studentId", cursor.getString(1));
                appointment.put("tutorId", cursor.getString(2));
                appointment.put("studentSession", cursor.getString(3));
                appointment.put("tutorSession", cursor.getString(4));
                String appointmentId = cursor.getString(0);
                Log.d("appointmentId", appointmentId);
                appointments.add(appointment);
            }
            cursor.close();
        }

        db.close();

        return appointments;
    }

    public static String[] getAppointment(int appointmentId) {
        String[] appointment = new String[5];
        SQLiteDatabase db = dbHandler.getReadableDb();

        String query = "SELECT appointmentId, studentId, tutorId, studentSession, tutorSession FROM "
                + "appointments WHERE appointmentId = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(appointmentId)});

        if (cursor != null && cursor.moveToFirst()) {
            appointment[0] = (cursor.getString(0)); // appointmentId
            appointment[1] = (cursor.getString(1)); // studentId
            appointment[2] = (cursor.getString(2)); // tutorId
            appointment[3] = (cursor.getString(3)); // studentSession number
            appointment[4] = (cursor.getString(4)); // tutorSession number

            cursor.close();
        }

        db.close();

        return appointment;
    }

    /***
     * Method to remove an appointment from the appointments table
     * @param appointmentId - the appointment to be removed
     */
    public static boolean deleteAppointment(int appointmentId) {
        try (SQLiteDatabase db = dbHandler.getWritableDb()) {
            String deleteQuery = "DELETE FROM appointments WHERE appointmentId = ?";
            db.execSQL(deleteQuery, new Object[]{appointmentId});
            return true;
        } catch (Exception e) {
            Log.e("DB Error", "Error deleting user ID from tutorApplications: " + e.getMessage());
            return false;
        }
    }

    public static int getTutor(int appointmentId) {
        SQLiteDatabase db = dbHandler.getReadableDb();
        int tutorId;
        String tutorQuery = "SELECT tutorID FROM appointments WHERE appointmentId = ?";
        Cursor cursor = db.rawQuery(tutorQuery, new String[]{String.valueOf(appointmentId)});
        cursor.moveToFirst();
        tutorId = cursor.getInt(0);
        cursor.close();

        return tutorId;
    }

    public static boolean checkMatch(long sessionId, String persona) {
        // gets information about the appointment from the provided sessionId
        // getSessionInfo retrieves relevant session information
        String[] sessionInfo = ScheduleManager.getSessionInfo(sessionId, persona+"Schedules");

        SQLiteDatabase db = dbHandler.getReadableDb();
        Cursor cursor = null;

        // Reads info from the retrieved session information to variables - to compare with other sessions
        // Allows us to find a matching session to make an appointment
        int userId = Integer.parseInt(sessionInfo[0]); // get userId of the current user
        String date = sessionInfo[1]; // get date for appointment
        String startTime = sessionInfo[2]; // get start time
        String endTime = sessionInfo[3]; // get end time
        String gradeLevel = sessionInfo[4]; // get grade level
        String subject = sessionInfo[5]; // get subject
        String secondPersona; // the opposite persona to the user who made the session
        String query;
        String timeCondition; // time condition to set logic for appointment matching

        // identity of current user decides the time condition to search for in the matching
        if (Objects.equals(persona, "student")){
            secondPersona = "tutor";
            timeCondition = "startTime <= ? AND endTime >= ?";
        }
        else {
            secondPersona = "student";
            timeCondition = "startTime >= ? AND endTime <= ?";
        }

        try {
            // find a matching session from the opposite persona table
            query = "SELECT sessionId, " + secondPersona+"Id, startTime, endTime FROM "+ secondPersona+"Schedules " +
                    "WHERE date = ? AND " + timeCondition +" AND gradeLevel = ? AND subject = ? " +
                    "AND isAvail = 1 AND " +  secondPersona+"Id != ?";

            cursor = db.rawQuery(query, new String[]{date, startTime, endTime, gradeLevel, subject, String.valueOf(userId)});
            Log.d("Query Executed", query);

            if (cursor != null && cursor.moveToFirst()) {
                // finds the first session matching the criteria
                Log.d("Cursor Count", "Count: " + cursor.getCount());

                // Searches through each entry found in the query until suitable found
                // get userId and sessionId for the match
                int secondSessionId = cursor.getInt(0); // get the session id from the other table
                int oppId = cursor.getInt(1); // get the tutor id from the tutorSchedules table


                int sessionIdInt = (int) sessionId; // cast to int

                // set the tutor and student sessions to unavailable
                ScheduleManager.setUnavailable(sessionIdInt, persona+"Schedules");
                ScheduleManager.setUnavailable(secondSessionId, secondPersona+"Schedules");

                // add the created appointment & split the tutor session
                if (Objects.equals(persona, "student")) {
                    // if current user is a student, use the start & end time to split tutor session
                    ScheduleManager.splitSession(secondSessionId, startTime, endTime);
                    // then, add the newly created tutor session, along with the user session, to appointment
                    addAppointment(userId, oppId, sessionIdInt, secondSessionId);
                }
                else {
                    // if current user is a tutor, need to find the student start & end time to split
                    startTime = cursor.getString(2); // get the student startTime
                    endTime = cursor.getString(3); // get the student endTime
                    // then, split the tutor session using the student start & end time
                    ScheduleManager.splitSession(sessionIdInt, startTime, endTime);
                    // then, add the newly created tutor session, along with the student session, to appointment
                    addAppointment(oppId, userId, secondSessionId, sessionIdInt);
                }

                return true;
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
     * Adds a created appointment to the appointments table after a match is found
     * @param studentSession - the student session added to table
     * @param tutorSession - the tutor session added to table
     */
    public static void addAppointment(int studentId, int tutorId, int studentSession, int tutorSession) {
        SQLiteDatabase db = dbHandler.getWritableDb();
        ContentValues values = new ContentValues();

        values.put("studentId", studentId);
        values.put("tutorId", tutorId);
        values.put("studentSession", studentSession);
        values.put("tutorSession", tutorSession);

        try {
            db.insertOrThrow("appointments", null, values);
        } finally {
            db.close();
        }
    }

}
