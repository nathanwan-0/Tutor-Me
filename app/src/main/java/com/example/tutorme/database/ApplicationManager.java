package com.example.tutorme.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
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
     */
    public static void addNewApplication(int userId) {
        SQLiteDatabase db = dbHandler.getWritableDb();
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
