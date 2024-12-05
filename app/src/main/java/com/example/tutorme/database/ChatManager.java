package com.example.tutorme.database;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import androidx.lifecycle.ViewModelProvider;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.example.tutorme.profile.ProfileViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

public class ChatManager {
    private static DBHandler dbHandler;

    public static void initialize(Context context) {
        if (dbHandler == null) {
            dbHandler = new DBHandler(context); // Initialize the DBHandler once
        }
    }

    public static List<Map<String, String>> getChatMessages(String senderUserId, String receiverUserId) {
        List<Map<String, String>> messages = new ArrayList<>();
        SQLiteDatabase db = dbHandler.getReadableDb();

        // Modify query to select senderUserId as well
        String query = "SELECT senderUserId, messageText, timestamp FROM chatMessages WHERE (senderUserId = ? AND receiverUserId = ?) OR (senderUserId = ? AND receiverUserId = ?) ORDER BY timestamp ASC";
        Cursor cursor = db.rawQuery(query, new String[]{senderUserId, receiverUserId, receiverUserId, senderUserId});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                Map<String, String> message = new HashMap<>();
                // Retrieve senderUserId and other message details
                message.put("senderUserId", cursor.getString(0)); // senderUserId
                message.put("messageText", cursor.getString(1)); // messageText
                message.put("timestamp", cursor.getString(2)); // timestamp
                messages.add(message);
            }
            cursor.close();
        }

        db.close();
        return messages;
    }

    public static void sendChatMessage(Context context, String senderUserId, String receiverUserId, String messageText) {
        try (SQLiteDatabase db = dbHandler.getWritableDb()) {
            String insertQuery = "INSERT INTO chatMessages (senderUserId, receiverUserId, messageText) VALUES (?, ?, ?)";
            db.execSQL(insertQuery, new Object[]{senderUserId, receiverUserId, messageText});




            // Broadcast the new message to notify other parts of the app
            if (!senderUserId.equals(receiverUserId)) {
                Intent intent = new Intent("com.example.tutorme.NEW_MESSAGE");
                intent.putExtra("senderUserId", senderUserId);
                intent.putExtra("receiverUserId", receiverUserId);
                intent.putExtra("messageText", messageText);
                LocalBroadcastManager.getInstance(context).sendBroadcast(intent);
            }
        } catch (Exception e) {
            Log.e("DB Error", "Error inserting chat message: " + e.getMessage());
        }
    }

    private static String convertLocalToUTC(String timestamp) {
        try {
            // Local time format
            SimpleDateFormat localFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss");
            localFormat.setTimeZone(TimeZone.getDefault());  // Set the time zone to local device time

            // Parse the local timestamp
            Date localDate = localFormat.parse(timestamp);

            // Convert to UTC time zone
            SimpleDateFormat utcFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            utcFormat.setTimeZone(TimeZone.getTimeZone("UTC"));  // Set the time zone to UTC

            // Return the formatted UTC timestamp
            return utcFormat.format(localDate);
        } catch (Exception e) {
            Log.e("ChatManager", "Error converting local time to UTC", e);
            return timestamp;  // If error, return the original timestamp (fallback)
        }
    }

    public static void updateChatMessage(String senderUserId, String receiverUserId, String timestamp, String updatedMessage) {
        SQLiteDatabase db = dbHandler.getWritableDb();
        ContentValues values = new ContentValues();
        values.put("messageText", updatedMessage);

        String formattedTimestamp = convertLocalToUTC(timestamp);

        String whereClause = "senderUserId = ? AND receiverUserId = ? AND timestamp = ?";
        String[] whereArgs = { senderUserId, receiverUserId, formattedTimestamp };

        int rowsAffected = db.update("ChatMessages", values, whereClause, whereArgs);
        Log.d("ChatManager", "Updated " + rowsAffected + " rows for message: " + formattedTimestamp);
    }

    public static void deleteChatMessage(String senderUserId, String receiverUserId, String timestamp) {
        SQLiteDatabase db = dbHandler.getWritableDb();

        String formattedTimestamp = convertLocalToUTC(timestamp);

        String whereClause = "senderUserId = ? AND receiverUserId = ? AND timestamp = ?";
        String[] whereArgs = { senderUserId, receiverUserId, formattedTimestamp};


        int rowsDeleted = db.delete("ChatMessages", whereClause, whereArgs);
        Log.d("ChatManager", "Deleted " + rowsDeleted + " rows for message: " + formattedTimestamp);
    }

}
