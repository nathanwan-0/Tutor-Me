package com.example.tutorme.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;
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

        List<String> sessionIds = ScheduleManager.getUserSessions(userId, persona);
        String sessionIdsStr = TextUtils.join(",", sessionIds);

        sessionIdsStr = "'" + sessionIdsStr.replace(",", "','") + "'";

        String query = "SELECT appointmentId, studentSession, tutorSession FROM appointments " +
                "WHERE "+persona+"Session IN (" + sessionIdsStr + ")";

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


    public static boolean checkMatch(long sessionId, String persona) {
        // this will get all the information about the desired session with the provided sessionId
        String[] sessionInfo = ScheduleManager.getSessionInfo(sessionId, persona+"Schedules");

        SQLiteDatabase db = dbHandler.getReadableDb();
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
            query = "SELECT sessionId, " + secondPersona+"Id FROM "+ secondPersona+"Schedules " +
                    "WHERE date = ? AND " + timeCondition +" AND gradeLevel = ? AND subject = ? " +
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

                        ScheduleManager.setUnavailable(sessionIdInt, persona+"Schedules");
                        ScheduleManager.setUnavailable(secondSessionId, secondPersona+"Schedules");
                        ScheduleManager.addAppointment(sessionIdInt, secondSessionId);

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

}
