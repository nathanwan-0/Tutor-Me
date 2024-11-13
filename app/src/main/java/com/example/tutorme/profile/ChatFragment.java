package com.example.tutorme.profile;

import android.annotation.SuppressLint;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * Fragment for handling chat interface and functionalities.
 * This fragment manages the chat view where users can select
 * another user to chat with, view chat messages, and send messages.
 */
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

        // Initialize UI components and database handler
        initializeUI(view);

        // Load all users from the database
        loadAllUsers();

        // Set the send message button listener
        sendMessageBtn.setOnClickListener(v -> handleSendMessage());

        return view;
    }

    /**
     * Initializes UI components and database handler.
     *
     * @param view The root view of the fragment's layout.
     */
    private void initializeUI(View view) {
        recyclerViewUsers = view.findViewById(R.id.recyclerViewUsers);
        recyclerViewChat = view.findViewById(R.id.recyclerViewChat);
        messageInputLayout = view.findViewById(R.id.messageInputLayout);
        messageInput = view.findViewById(R.id.messageInput);
        sendMessageBtn = view.findViewById(R.id.sendMessageBtn);

        dbHandler = new DBHandler(requireContext());
        usersList = new ArrayList<>();
        chatMessagesList = new ArrayList<>();

        userAdapter = new UserAdapter(getContext(), usersList, this::startChatWithUser);
        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewUsers.setAdapter(userAdapter);
    }

    /**
     * Loads all users from the database and updates the user adapter.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void loadAllUsers() {
        List<Integer> allUsers = dbHandler.getAllUsers();
        for (Integer userId : allUsers) {
            Map<String, String> user = dbHandler.getUserById(userId);
            if (user != null) {
                usersList.add(user);
            }
        }
        if (userAdapter != null) {
            userAdapter.notifyDataSetChanged();
        }
    }

    /**
     * Starts a chat session with the selected user and loads previous messages.
     *
     * @param receiverUserId The user ID of the selected receiver.
     */
    private void startChatWithUser(String receiverUserId) {
        this.receiverUserId = receiverUserId;
        recyclerViewUsers.setVisibility(View.GONE);
        recyclerViewChat.setVisibility(View.VISIBLE);
        messageInput.setVisibility(View.VISIBLE);
        sendMessageBtn.setVisibility(View.VISIBLE);
        messageInputLayout.setVisibility(View.VISIBLE);

        loadMessages();
    }

    /**
     * Loads chat messages between the logged-in user and the selected receiver,
     * and updates the chat adapter.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void loadMessages() {
        UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        String email = userViewModel.getUserEmail();
        String senderUserId = dbHandler.getProfInfo(email)[0];

        List<Map<String, String>> chatMessages = dbHandler.getChatMessages(senderUserId, receiverUserId);
        chatMessagesList.addAll(chatMessages);

        formatTimestamps();

        if (chatAdapter == null) {
            chatAdapter = new ChatAdapter(getContext(), chatMessagesList);
            recyclerViewChat.setLayoutManager(new LinearLayoutManager(getContext()));
            recyclerViewChat.setAdapter(chatAdapter);
        } else {
            chatAdapter.notifyDataSetChanged();
        }
    }

    /**
     * Formats timestamps of chat messages to display in local time zone.
     */
    private void formatTimestamps() {
        for (Map<String, String> message : chatMessagesList) {
            String timestamp = message.get("timestamp");
            if (timestamp != null) {
                try {
                    SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                    inputFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
                    Date date = inputFormat.parse(timestamp);

                    if (date != null) {
                        SimpleDateFormat outputFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm", Locale.getDefault());
                        outputFormat.setTimeZone(TimeZone.getDefault());
                        message.put("timestamp", outputFormat.format(date));
                    }
                } catch (Exception e) {
                    Log.e("LoadMessages", "Error parsing timestamp: " + timestamp, e);
                }
            }
        }
    }

    /**
     * Sends a message and adds it to the chat messages list.
     *
     * @param messageText The content of the message to be sent.
     */
    private void sendMessage(String messageText) {
        UserViewModel userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        String email = userViewModel.getUserEmail();
        String senderUserId = dbHandler.getProfInfo(email)[0];

        long timestamp = System.currentTimeMillis();
        String formattedDate = formatTimestamp(timestamp);

        dbHandler.sendChatMessage(senderUserId, receiverUserId, messageText);
        Log.d("receiverId", receiverUserId);

        Map<String, String> newMessage = Map.of("messageText", messageText, "timestamp", formattedDate);
        chatMessagesList.add(newMessage);
        chatAdapter.notifyItemInserted(chatMessagesList.size() - 1);
        recyclerViewChat.scrollToPosition(chatMessagesList.size() - 1);
    }

    /**
     * Formats a timestamp in milliseconds into a readable date string.
     *
     * @param timestamp The timestamp in milliseconds.
     * @return The formatted date string.
     */
    private String formatTimestamp(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy HH:mm", Locale.getDefault());
        Date date = new Date(timestamp);
        return sdf.format(date);
    }

    /**
     * Handles the send message button click event.
     * Checks if the message input is not empty before sending the message.
     */
    private void handleSendMessage() {
        String messageText = messageInput.getText().toString().trim();
        if (!TextUtils.isEmpty(messageText)) {
            sendMessage(messageText);
            messageInput.setText("");
        } else {
            Toast.makeText(getContext(), "Message cannot be empty", Toast.LENGTH_SHORT).show();
        }
    }
}
