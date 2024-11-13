package com.example.tutorme.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    public static void sendChatMessage(String senderUserId, String receiverUserId, String messageText) {
        try (SQLiteDatabase db = dbHandler.getWritableDb()) {
            String insertQuery = "INSERT INTO chatMessages (senderUserId, receiverUserId, messageText) VALUES (?, ?, ?)";
            db.execSQL(insertQuery, new Object[]{senderUserId, receiverUserId, messageText});
        } catch (Exception e) {
            Log.e("DB Error", "Error inserting chat message: " + e.getMessage());
        }
    }

}
