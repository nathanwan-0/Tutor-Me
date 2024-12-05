package com.example.tutorme;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.tutorme.database.ChatManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.sql.Time;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class ChatManagerTest {

    @Before
    public void resetDb(){
        Context context =  ApplicationProvider.getApplicationContext();
        context.deleteDatabase("tutormedb");
    }
    @Test
    public void initialize() {
    }

//    @Test
//    public void getChatMessages() {
//        Context context = ApplicationProvider.getApplicationContext();
//        ChatManager.initialize(context);
//
//        ChatManager.sendChatMessage("1","2","hello number 2");
//        ChatManager.sendChatMessage("2","1", "Greetings number 1 thanks for the message");
//
//
//        List<Map<String, String>> messages = new ArrayList<>();
//        Map<String, String> message = new HashMap<>();
//        // Ensure that the values are strings
//        message.put("messageText","hello number 2"); // messageText
//        message.put("timestamp", ); // timestamp
//        messages.add(message);
//        message.put("messageText","Greetings number 1 thanks for the message"); // messageText
//        message.put("timestamp", ); // timestamp
//        messages.add(message);
//
//        List<Map<String, String>> actualMessages = ChatManager.getChatMessages("1","2");
//    }

    @Test
    public void sendChatMessage() {
        Context context = ApplicationProvider.getApplicationContext();
        ChatManager.initialize(context);

        ChatManager.sendChatMessage("1","2","hello number 2");
        ChatManager.sendChatMessage("2","1", "Greetings number 1 thanks for the message");
    }
}