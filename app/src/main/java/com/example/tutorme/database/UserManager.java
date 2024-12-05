package com.example.tutorme.database;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserManager {
    private static DBHandler dbHandler;

    public static void initialize(Context context) {
        if (dbHandler == null) {
            dbHandler = new DBHandler(context); // Initialize the DBHandler once
        }
    }

    public static void setProfPic(String userEmail, String profPic){
        try (SQLiteDatabase db = dbHandler.getReadableDb()) {
            String updateQuery = "UPDATE users SET profPic = ? WHERE email = ?";
            db.execSQL(updateQuery, new Object[]{profPic, userEmail});
        } catch (Exception e) {
            Log.e("DB Error", "Error updating user permissions: " + e.getMessage());
        }
    }

    public static boolean isEmailExists(String userEmail) {
        SQLiteDatabase db = dbHandler.getReadableDb();
        String query = "SELECT * FROM users WHERE email = ?";
        Cursor cursor = db.rawQuery(query, new String[]{userEmail});

        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        db.close();
        return exists;
    }

    /***
     * Adds new user to the database based on registration information
     * @param userEmail - e-mail provided by the new user
     * @param userPass - password provided by the new user
     * @param userFirstName - users first name
     * @param userLastName - users last name
     * @param role - the role for the new user; provided in case admin or tutor account needed
     * @return boolean - to see if the new user was created or if the e-mail exists
     */
    public static boolean addNewUser(String userEmail, String userPass, String userFirstName,
                                     String userLastName, Integer role) {

        SQLiteDatabase db = dbHandler.getWritableDb();

        ContentValues values = new ContentValues();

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
     * Checks the provided email and pass against the database to see if proper credentials
     * @param email - email used by user to be checked
     * @param password - password provided by user to be checked
     * @return boolean - true if proper credentials, false if not
     */
    public static boolean checkUser(String email, String password){

        SQLiteDatabase db = dbHandler.getReadableDb();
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
        db.close();
        return count > 0;
    }

    /***
     * This method retrieves user information for display
     * @param email - user email used to search database
     * @return userInfo - array containing user Profile information
     */
    public static String[] getProfInfo(String email) {
        String[] userInfo = new String[5];
        SQLiteDatabase db= dbHandler.getReadableDb();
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
     * This method retrieves user information for display
     * @param userId - userId used to search database
     * @return userInfo - array containing user Profile information
     */
    public static String[] getProfInfoFromId(String userId) {
        String[] userInfo = new String[5];
        SQLiteDatabase db= dbHandler.getReadableDb();
        String query = "SELECT * FROM users WHERE userId = ?";
        Cursor cursor = db.rawQuery(query, new String[]{userId});

        if (cursor.moveToFirst()) {
            do {
                userInfo[0] = cursor.getString(1); // get email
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
     * Provides a list of all userIds
     * @return users - list of all userIds
     */
    public static List<Integer> getAllUsers(){
        List<Integer> users = new ArrayList<>();

        try (SQLiteDatabase db = dbHandler.getReadableDb(); Cursor cursor = db.rawQuery("SELECT userId FROM users", null)) {

            if (cursor.moveToFirst()) {
                do {
                    users.add(cursor.getInt(0));
                } while (cursor.moveToNext());
            }
        }
        return users;
    }

    @SuppressLint("Range")
    public static Map<String, String> getUserById(int userId) {
        Map<String, String> user = new HashMap<>();
        SQLiteDatabase db = dbHandler.getReadableDb();
        String query = "SELECT userId, firstName, lastName, email, role, profPic FROM users WHERE userId = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor != null && cursor.moveToFirst()) {
            user.put("userId", String.valueOf(cursor.getInt(cursor.getColumnIndex("userId"))));
            user.put("firstName", cursor.getString(cursor.getColumnIndex("firstName")));
            user.put("lastName", cursor.getString(cursor.getColumnIndex("lastName")));
            user.put("email", cursor.getString(cursor.getColumnIndex("email")));
            user.put("role", cursor.getString(cursor.getColumnIndex("role")));
            user.put("profilePicturePath", cursor.getString(cursor.getColumnIndex("profPic")));
            cursor.close();
        }
        db.close();
        return user;
    }

    /***
     * Change a given users role to the role specified
     * @param userId - the user whose role is to be changed
     * @param newRole - the new role for that user
     */
    public static void changePermissions(int userId, int newRole) {
        try (SQLiteDatabase db = dbHandler.getWritableDb()) {
            String updateQuery = "UPDATE users SET role = ? WHERE userId = ?";
            db.execSQL(updateQuery, new Object[]{newRole, userId});
        } catch (Exception e) {
            Log.e("DB Error", "Error updating user permissions: " + e.getMessage());
        }
    }

    /***
     * Remove a certain user from the list of users
     * @param userId - user to be removed
     */
    public static void deleteUser(int userId) {
        try (SQLiteDatabase db = dbHandler.getWritableDb()) {
            String deleteQuery = "DELETE FROM users WHERE userId = ?";
            db.execSQL(deleteQuery, new Object[]{userId});
        } catch (Exception e) {
            Log.e("DB Error", "Error deleting user ID from tutorApplications: " + e.getMessage());
        }
    }

    // Method to get matched userIds from appointments (either tutorId or studentId)
    public List<Map<String, String>> getMatchedUsers(String userId, boolean isStudent) {
        List<Map<String, String>> matchedUsers = new ArrayList<>();
        SQLiteDatabase db = dbHandler.getReadableDb();

        // Determine whether to query for tutorId or studentId based on the persona
        String columnToSelect = isStudent ? "tutorId" : "studentId";

        // Query to get all userIds (tutorId or studentId) for the given user
        String query = "SELECT " + columnToSelect + " FROM appointments WHERE "
                + (isStudent ? "studentId" : "tutorId") + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{userId});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int matchedUserId = cursor.getInt(0);
                Map<String, String> matchedUser = getUserById(matchedUserId);
                matchedUsers.add(matchedUser);
            }
            cursor.close();
        }
        db.close();
        return matchedUsers;
    }

}