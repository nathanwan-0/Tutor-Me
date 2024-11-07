package com.example.tutorme.schedule;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tutorme.R;
import com.example.tutorme.adapter.ChatAdapter;
import com.example.tutorme.adapter.UserAdapter;
import com.example.tutorme.database.DBHandler;
import com.example.tutorme.profile.UserViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

public class ChatFragment extends Fragment {

    private DBHandler dbHandler;
    private RecyclerView recyclerViewUsers, recyclerViewChat;
    private UserAdapter userAdapter;
    private ChatAdapter chatAdapter;
    private List<Map<String, String>> usersList;
    private List<Map<String, String>> chatMessagesList;
    private EditText messageInput;
    private ImageView sendMessageBtn;
    private String receiverUserId;
    private LinearLayout messageInputLayout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chat, container, false);

        // RecyclerViews for displaying users and chat messages
        recyclerViewUsers = view.findViewById(R.id.recyclerViewUsers);
        recyclerViewChat = view.findViewById(R.id.recyclerViewChat);

        // Message input and send button
        messageInputLayout = view.findViewById(R.id.messageInputLayout);
        messageInput = view.findViewById(R.id.messageInput);
        sendMessageBtn = view.findViewById(R.id.sendMessageBtn);

        // Database handler
        dbHandler = new DBHandler(requireContext());
        usersList = new ArrayList<>();
        chatMessagesList = new ArrayList<>();

        // Initialize the user adapter
        userAdapter = new UserAdapter(getContext(), usersList, userId -> {
            // Start chat with selected user
            startChatWithUser(userId);
        });

        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewUsers.setAdapter(userAdapter);

        // Load all users from the database
        loadAllUsers();

        // Send message button
        sendMessageBtn.setOnClickListener(v -> {
            String messageText = messageInput.getText().toString().trim();
            if (!TextUtils.isEmpty(messageText)) {
                sendMessage(messageText);
                messageInput.setText("");
            } else {
                Toast.makeText(getContext(), "Message cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private void loadAllUsers() {
        // Fetch all users from the database
        List<Integer> allUsers = dbHandler.getAllUsers();

        // For each user ID, add to usersList
        for (Integer userId : allUsers) {
            Map<String, String> user = dbHandler.getUserById(userId); // Assume this method exists in DBHandler to fetch user details
            if (user != null) {
                usersList.add(user);
            }
        }

        // Notify the adapter to update the UI after the list is populated
        if (userAdapter != null) {
            userAdapter.notifyDataSetChanged();
        }
    }

    private void startChatWithUser(String receiverUserId) {
        // Save the selected receiverUserId and display the chat view
        this.receiverUserId = receiverUserId;

        // Switch to chat view
        recyclerViewUsers.setVisibility(View.GONE);
        recyclerViewChat.setVisibility(View.VISIBLE);
        messageInput.setVisibility(View.VISIBLE);
        sendMessageBtn.setVisibility(View.VISIBLE);
        messageInputLayout.setVisibility(View.VISIBLE);

        loadMessages();
    }

    private void loadMessages() {
        // Get sender's user ID from ViewModel (current logged-in user)
        UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        String Email = userViewModel.getUserEmail(); // Retrieve email from ViewModel
        String[] userInfo = dbHandler.getProfInfo(Email);
        String senderUserId = userInfo[0];

        // Fetch chat messages for sender and receiver
        List<Map<String, String>> chatMessages = dbHandler.getChatMessages(senderUserId, receiverUserId);

        // Add back messages
        chatMessagesList.addAll(chatMessages);

        // Format the timestamp for each message
        for (Map<String, String> message : chatMessagesList) {
            String timestamp = message.get("timestamp");

            if (timestamp != null) {
                try {
                    // Parse the timestamp string into a Date object in UTC time zone
                    SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                    inputFormat.setTimeZone(TimeZone.getTimeZone("UTC"));  // Set UTC time zone
                    Date date = inputFormat.parse(timestamp);

                    if (date != null) {
                        // Convert Date object to milliseconds
                        long timestampMillis = date.getTime();

                        // Format the timestamp to local time zone
                        SimpleDateFormat outputFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm", Locale.getDefault());
                        outputFormat.setTimeZone(TimeZone.getDefault());  // Set the time zone to local
                        String formattedDate = outputFormat.format(new Date(timestampMillis));

                        // Update the message map with the formatted timestamp
                        message.put("timestamp", formattedDate);
                    }
                } catch (Exception e) {
                    // Handle parsing errors (e.g., invalid date format)
                    Log.e("LoadMessages", "Error parsing timestamp: " + timestamp, e);
                }
            }
        }



        // Set up ChatAdapter for displaying messages
        if (chatAdapter == null) {
            chatAdapter = new ChatAdapter(getContext(), chatMessagesList);
            recyclerViewChat.setLayoutManager(new LinearLayoutManager(getContext()));
            recyclerViewChat.setAdapter(chatAdapter);
        } else {
            chatAdapter.notifyDataSetChanged();
        }
    }

    private void sendMessage(String messageText) {
        // Get sender's user ID from ViewModel (current logged-in user)
        UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        String Email = userViewModel.getUserEmail(); // Retrieve email from ViewModel
        String[] userInfo = dbHandler.getProfInfo(Email);
        String senderUserId = userInfo[0];

        // Get current time in milliseconds
        long timestamp = System.currentTimeMillis();

        // Convert the timestamp to a formatted date string
        String formattedDate = formatTimestamp(timestamp);

        // Send the message through the database handler
        dbHandler.sendChatMessage(senderUserId, receiverUserId, messageText);
        Log.d("receiverId", receiverUserId);

        // Add the message to the UI immediately (without reloading all messages)
        Map<String, String> newMessage = Map.of("messageText", messageText, "timestamp", formattedDate);
        chatMessagesList.add(newMessage); // Add the new message to the existing list
        chatAdapter.notifyItemInserted(chatMessagesList.size() - 1); // Notify adapter of the new message

        // Scroll to the new message
        recyclerViewChat.scrollToPosition(chatMessagesList.size() - 1);
    }

    private String formatTimestamp(long timestamp) {
        // Create a SimpleDateFormat instance with the desired format
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy HH:mm", Locale.getDefault());
        Date date = new Date(timestamp);
        return sdf.format(date); // Format the timestamp into a readable date string
    }
    }