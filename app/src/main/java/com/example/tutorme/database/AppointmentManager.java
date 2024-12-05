package com.example.tutorme.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import com.example.tutorme.network.MailSender;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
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

    public static String[] getEmailsForAppointment(int appointmentId) {
        SQLiteDatabase db = dbHandler.getReadableDb();
        String query = "SELECT u1.email AS studentEmail, u2.email AS tutorEmail " +
                "FROM appointments a " +
                "INNER JOIN users u1 ON a.studentId = u1.userId " +
                "INNER JOIN users u2 ON a.tutorId = u2.userId " +
                "WHERE a.appointmentId = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(appointmentId)});
        String[] emails = new String[2];

        if (cursor.moveToFirst()) {
            emails[0] = cursor.getString(cursor.getColumnIndex("studentEmail"));  // Student's email
            emails[1] = cursor.getString(cursor.getColumnIndex("tutorEmail"));    // Tutor's email
        }

        cursor.close();

        return emails;
    }

    /***
     * Method to remove an appointment from the appointments table
     * @param appointmentId - the appointment to be removed
     */
    public static boolean deleteAppointment(int appointmentId) {
        try (SQLiteDatabase db = dbHandler.getWritableDb()) {
            String[] emails = getEmailsForAppointment(appointmentId);

            // Email content for cancellation
            String subject = "Appointment Cancelled";
            String body = "Dear user,<br><br>We regret to inform you that your appointment has been cancelled. Please check your schedule for more details.";

            // Create MailSender object to send emails
            MailSender mailSender = new MailSender("tutorme59@gmail.com", "ktfu frkx sdcw ldlk");

            // Send email notifications
            if (emails[0] != null) {
                mailSender.sendMail(emails[0], subject, body); // Send to student
            }
            if (emails[1] != null) {
                mailSender.sendMail(emails[1], subject, body); // Send to tutor
            }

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

            if (cursor != null && cursor.moveToFirst()) {
                // finds the first session matching the criteria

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
     * Method to create a monthly match with all tutors and students who have submitted schedules
     * before the 28th of the next months
     */
    public static void monthlyMatch() {
        List<String> studentsList = nextMonthStudents(); // Get all the students with at least 1 session planned
        nextMonthMatches(studentsList); // Match these students
    }

    /***
     * Finds all students who have at least one session next month
     * @return studentsList - list of students that have scheduled a session next month
     */
    public static List<String> nextMonthStudents() {

        SQLiteDatabase db = dbHandler.getReadableDb();

        List<String> days = getFirstAndLastDays();
        String firstDay = days.get(0);
        String lastDay = days.get(1);

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        String query;
        calendar.add(Calendar.MONTH, 1);
        int nextMonth = calendar.get(Calendar.MONTH);


        if (nextMonth < Calendar.OCTOBER) {
            query = "SELECT DISTINCT studentId " +
                    "FROM studentSchedules " +
                    "WHERE strftime('%Y-%m-%d', printf('%04d-%02d-%02d', " +
                    "substr(date, 6, 4), substr(date, 4, 1), substr(date, 1, 2))) >= ? " +
                    "AND strftime('%Y-%m-%d', printf('%04d-%02d-%02d', " +
                    "substr(date, 6, 4), substr(date, 4, 1), substr(date, 1, 2))) <= ?";
        } else {
            query = "SELECT DISTINCT studentId " +
                    "FROM studentSchedules " +
                    "WHERE strftime('%Y-%m-%d', printf('%04d-%02d-%02d', " +
                    "substr(date, 7, 4), substr(date, 4, 2), substr(date, 1, 2))) >= ? " +
                    "AND strftime('%Y-%m-%d', printf('%04d-%02d-%02d', " +
                    "substr(date, 7, 4), substr(date, 4, 2), substr(date, 1, 2))) <= ?";
        }

        Cursor cursor = db.rawQuery(query, new String[]{firstDay, lastDay});

        // List of student stored here
        List<String> studentsList = new ArrayList<>();

        // Iterate through all students found and add them to the list
        while (cursor.moveToNext()) {
            int studentId = cursor.getInt(0);
            studentsList.add(String.valueOf(studentId));
        }

        cursor.close();
        return studentsList;
    }

    public static void nextMonthMatches(List<String> studentsList) {
        int lowestTotal = Integer.MAX_VALUE;
        int sessionMatches;
        int totalMatches;
        int studentAppointments;
        boolean nextMatch = true;
        String lastSession = null;
        String lowestUserSession = null;
        int matchesMade = 0;

        // Repeats until no more matches can be made
        while (nextMatch) {
            nextMatch = false; // if no potential matches are found, we stop the loop - we are done
            lowestUserSession = null;
            for (String studentId : studentsList) {
                List<String> sessionsList = nextMonthSessions(studentId);
                if (sessionsList.isEmpty()){
                    // ensures we only check students who have non-empty lists
                    continue;
                }

                totalMatches = 0;

                for (String session : sessionsList) {
                    Log.d("Matches", "Session: " + session);

                    sessionMatches = countSessionMatches(session);
                    totalMatches += sessionMatches;
                    Log.d("Matches", "Total matches: " + totalMatches);
                    if (sessionMatches != 0){
                        lastSession = session;
                        Log.d("Matches", "Last Session: " + lastSession);

                    }
                }

                studentAppointments = countAppointments(studentId);

                // Check if the current user has the lowest number of matches + appointments so far
                if (totalMatches != 0 && (totalMatches + studentAppointments) < lowestTotal) {
                    lowestTotal = totalMatches;
                    Log.d("Matches", "Lowest total : " + lowestTotal);
                    lowestUserSession = lastSession;
                    Log.d("Matches", "Lowest Session: " + lowestUserSession);

                    nextMatch = true; // totalMatches != 0, so there are more matches to be made
                }
            }
            Log.d("Matches", "Lowest Session: " + lowestUserSession);

            // After all students have been checked, make a match for the student with lowest matches
            if (lowestUserSession != null){
                Log.d("Matches", "Matching: " + lowestUserSession);

                checkMatch(Long.parseLong(lowestUserSession), "student");
                matchesMade += 1;
            }
        }
        Log.d("Matches", "Matches made: " + matchesMade);
    }


    /***
     * Counts the number of potential matches a student session has next month
     * @param sessionId - the student we are finding the count for
     * @return numMatches - the number of potential matches a given student has
     */
    public static int countSessionMatches(String sessionId) {
        int numMatches = 0;

        SQLiteDatabase db = dbHandler.getReadableDb();

        String[] sessionInfo = ScheduleManager.getSessionInfo(Long.parseLong(sessionId), "studentSchedules");
        String studentId = sessionInfo[0];
        String date = sessionInfo[1];
        String startTime = sessionInfo[2];
        String endTime = sessionInfo[3];
        String gradeLevel = sessionInfo[4];
        String subject = sessionInfo[5];

        String query = "SELECT count(sessionId) FROM  tutorSchedules WHERE date = ? AND " +
                "startTime <= ? AND endTime >= ? AND gradeLevel = ? AND subject = ? " +
                "AND isAvail = 1 AND tutorId != ?";
        Cursor cursor = db.rawQuery(query, new String[]{date, startTime, endTime, gradeLevel, subject, studentId});

        if (cursor.moveToFirst()) {
            numMatches = cursor.getInt(0); // The count will be in the first column (index 0)

        }

        cursor.close();
        return numMatches;
    }

    /***
     * Count how many appointments a student has next month
     * @param studentId - the student we wish to count number of appointments for
     * @return numAppointments - integer count of how many appointments the student has
     */
    public static int countAppointments(String studentId) {
        SQLiteDatabase db = dbHandler.getReadableDb();
        int numAppointments = 0;

        // Get range for finding the appointments, i.e next month
        List<String> days = getFirstAndLastDays();
        String firstDay = days.get(0);
        String lastDay = days.get(1);

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        String query;
        calendar.add(Calendar.MONTH, 1);
        int nextMonth = calendar.get(Calendar.MONTH);


        query = "SELECT count(appointmentId) FROM appointments WHERE studentId = ?";

//        if (nextMonth < Calendar.OCTOBER) {
//            query = "SELECT count(appointmentId) FROM appointments " +
//                    "WHERE studentId = ? AND strftime('%Y-%m-%d', printf('%04d-%02d-%02d', " +
//                    "substr(date, 6, 4), substr(date, 4, 1), substr(date, 1, 2))) >= ? " +
//                    "AND strftime('%Y-%m-%d', printf('%04d-%02d-%02d', " +
//                    "substr(date, 6, 4), substr(date, 4, 1), substr(date, 1, 2))) <= ?";
//        } else {
//            query = "SELECT count(appointmentId) FROM appointments " +
//                    "WHERE studentId = ? AND strftime('%Y-%m-%d', printf('%04d-%02d-%02d', " +
//                    "substr(date, 7, 4), substr(date, 4, 2), substr(date, 1, 2))) >= ? " +
//                    "AND strftime('%Y-%m-%d', printf('%04d-%02d-%02d', " +
//                    "substr(date, 7, 4), substr(date, 4, 2), substr(date, 1, 2))) <= ?";
//        }

        Cursor cursor = db.rawQuery(query, new String[]{studentId});

        if (cursor.moveToFirst()) {
            numAppointments = cursor.getInt(0); // The count will be in the first column (index 0)
        }

        cursor.close();
        return numAppointments;
    }

    /***
     * Find the first and last days of next month
     * @return days - a list with a string of the first day in index 0, string of last day index 1
     */
    public static List<String> getFirstAndLastDays() {
        List<String> days = new ArrayList<>();

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MONTH, 1);

        // First day of next month
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        String firstDay = String.format("%04d-%02d-%02d", calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
        days.add(firstDay); // first day held in index 0

        // Last day of next month
        calendar.add(Calendar.MONTH, 1);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.add(Calendar.DAY_OF_MONTH, -1);
        String lastDay = String.format("%04d-%02d-%02d", calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
        days.add(lastDay); // last day held in index 1

        return days;
    }

    /***
     * Gets all the sessions for next month for a given student
     * @param studentId - the student we wish to find sessions for
     * @return sessionsList - a list of all sessions the student has signed up for next month
     */
    public static List<String> nextMonthSessions(String studentId) {

        SQLiteDatabase db = dbHandler.getReadableDb();

        // find the first and last days for next month
        List<String> days = getFirstAndLastDays();
        String firstDay = days.get(0);
        String lastDay = days.get(1);

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        String query;
        calendar.add(Calendar.MONTH, 1);
        int nextMonth = calendar.get(Calendar.MONTH);


        if (nextMonth < Calendar.OCTOBER) {
            query = "SELECT sessionId " +
                    "FROM studentSchedules " +
                    "WHERE studentId = ? AND strftime('%Y-%m-%d', printf('%04d-%02d-%02d', " +
                    "substr(date, 6, 4), substr(date, 4, 1), substr(date, 1, 2))) >= ? " +
                    "AND strftime('%Y-%m-%d', printf('%04d-%02d-%02d', " +
                    "substr(date, 6, 4), substr(date, 4, 1), substr(date, 1, 2))) <= ?";
        } else{
            query = "SELECT sessionId " +
                    "FROM studentSchedules " +
                    "WHERE studentId = ? AND strftime('%Y-%m-%d', printf('%04d-%02d-%02d', " +
                    "substr(date, 7, 4), substr(date, 4, 2), substr(date, 1, 2))) >= ? " +
                    "AND strftime('%Y-%m-%d', printf('%04d-%02d-%02d', " +
                    "substr(date, 7, 4), substr(date, 4, 2), substr(date, 1, 2))) <= ?";
        }

        Cursor cursor = db.rawQuery(query, new String[]{studentId, firstDay, lastDay});

        List<String> sessionsList = new ArrayList<>();

        // Iterate through all students found and add them to the list
        while (cursor.moveToNext()) {
            int sessionId = cursor.getInt(0);
            sessionsList.add(String.valueOf(sessionId));
        }

        cursor.close();

        return sessionsList;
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
            // Insert the appointment into the database
            long appointmentId = db.insertOrThrow("appointments", null, values);

            // Log the appointmentId to check it's correct
            Log.d("AppointmentManager", "Appointment added successfully, ID: " + appointmentId);

            // Fetch the emails for both the student and tutor
            String[] emails = getEmailsForAppointment((int) appointmentId);

            // Email content
            String subject = "New Appointment Matched!";
            String body = "Dear user,<br><br>Your appointment has been successfully matched. Please check your schedule for more details.";

            // Create MailSender object to send emails
            MailSender mailSender = new MailSender("tutorme59@gmail.com", "ktfu frkx sdcw ldlk");

            Log.d("AppointmentManager", "Sending email to student: " + emails[0]);
            Log.d("AppointmentManager", "Sending email to tutor: " + emails[1]);

            // Send email notifications
            if (emails[0] != null) {
                mailSender.sendMail(emails[0], subject, body); // Send to student
            }
            if (emails[1] != null) {
                mailSender.sendMail(emails[1], subject, body); // Send to tutor
            }
        } finally {
            db.close();
        }
    }

}
