package com.example.tutorme.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class ApplicationManager {
    private static DBHandler dbHandler;

    public static void initialize(Context context) {
        if (dbHandler == null) {
            dbHandler = new DBHandler(context); // Initialize the DBHandler once
        }
    }

    /***
     * Allows student accounts to apply to be tutor accounts
     * @param userId - the userId of the person applying
     * @param subjectsChosen - the subjects the applicant would like to teach
     * @param gradeLevel - the grade level the applicant would like to teach
     */
    public static void addNewApplication(int userId, List<String> subjectsChosen, String gradeLevel) {
        SQLiteDatabase db = dbHandler.getWritableDb();
        String subjects = TextUtils.join(",", subjectsChosen);

        ContentValues values = new ContentValues();
        values.put("userId", userId);
        values.put("subjects", subjects);
        values.put("gradeLevel", gradeLevel);

        try {
            db.insertOrThrow("tutorApplications", null, values);
        } catch (SQLiteConstraintException e) {
            // Handle the case where the email already exists
        } finally {
            db.close();
        }
    }

    public static String getSubjects(int userId) {
        SQLiteDatabase db = dbHandler.getReadableDb();
        String subjects = "";
        Cursor cursor = null;
        try {
            String query = "SELECT subjects FROM tutorApplications WHERE userId = ?";
            cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

            if (cursor.moveToFirst()) {
                subjects = cursor.getString(0);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return subjects;
    }

    public static String getGradeLevel(int userId) {
        SQLiteDatabase db = dbHandler.getReadableDb();
        String gradeLevel = "";
        Cursor cursor = null;
        try {
            String query = "SELECT gradeLevel FROM tutorApplications WHERE userId = ?";
            cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

            if (cursor.moveToFirst()) {
                gradeLevel = cursor.getString(0);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return gradeLevel;
    }

    /***
     * Method to change permissions of a user to tutor if they are accepted
     * @param userId - the user who has applied
     * @param decision - whether the user application is accepted or not
     */
    public static void handleApplications(int userId, Boolean decision) {
        if (decision) {
            UserManager.changePermissions(userId, 1);
        }
        deleteApplication(userId);
    }

    /***
     * Returns a list of all the users who have applied to become a tutor
     * @return applications - the list of users who have applied
     */
    public static List<Integer> getApplications() {
        List<Integer> applications = new ArrayList<>();
        SQLiteDatabase db = dbHandler.getReadableDb();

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
     * Removes an application from the list after being reviewed
     * @param userId - the user whose application will be removed
     */
    public static void deleteApplication(int userId) {
        try (SQLiteDatabase db = dbHandler.getWritableDb()) {
            String deleteQuery = "DELETE FROM tutorApplications WHERE userId = ?";
            db.execSQL(deleteQuery, new Object[]{userId});
        } catch (Exception e) {
            Log.e("DB Error", "Error deleting user ID from tutorApplications: " + e.getMessage());
        }
    }

}
