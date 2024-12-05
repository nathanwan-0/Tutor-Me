package com.example.tutorme.profile;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.example.tutorme.R;
import com.example.tutorme.adapter.ChatAdapter;
import com.example.tutorme.adapter.UserAdapter;
import com.example.tutorme.database.ChatManager;
import com.example.tutorme.database.UserManager;
import com.google.android.material.snackbar.Snackbar;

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

        // Obtain currentUserId
        ProfileViewModel profileViewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);
        String email = profileViewModel.getUserEmail();
        String currentUserId = UserManager.getProfInfo(email)[0];

        // Check if the user is a student or tutor based on the 4th index of UserManager.getProfInfo
        boolean isStudent = UserManager.getProfInfo(email)[3].equals("0"); // "0" means student

        // Fetch matched users based on the current user id and their role (student or tutor)
        fetchMatchedUsers(currentUserId, isStudent);

        // Retrieve the receiverUserId passed from the previous fragment (UserProfileAdapter)
        if (getArguments() != null) {
            receiverUserId = getArguments().getString("receiverUserId");
            new Handler().postDelayed(() -> loadUserProfile(receiverUserId), 0);  // Delay by 200ms
        }

        // Start the chat session for the selected user
        if (receiverUserId != null) {
            startChatWithUser(receiverUserId);
        }

        // Load all users from the database
        //loadAllUsers();

        // Set the send message button listener
        sendMessageBtn.setOnClickListener(v -> handleSendMessage());

        // Receive the new message broadcast
        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(newMessageReceiver, new IntentFilter("com.example.tutorme.NEW_MESSAGE"));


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

        usersList = new ArrayList<>();
        chatMessagesList = new ArrayList<>();

        userAdapter = new UserAdapter(getContext(), usersList, this::startChatWithUser);
        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewUsers.setAdapter(userAdapter);
    }

    private final BroadcastReceiver newMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String senderUserId = intent.getStringExtra("senderUserId");
            String receiverUserId = intent.getStringExtra("receiverUserId");
            String messageText = intent.getStringExtra("messageText");

            // Obtain currentUserId
            ProfileViewModel profileViewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);
            String email = profileViewModel.getUserEmail();
            String currentUserId = UserManager.getProfInfo(email)[0];

            // Notify the user about the new message
            if (receiverUserId != null && receiverUserId.equals(currentUserId)) {
                showNewMessageNotification(senderUserId, messageText);
            }
        }
    };

    private void showNewMessageNotification(String senderUserId, String messageText) {
        // Use Snackbar to notify the user
        Snackbar.make(getView(), "New message from " + UserManager.getUserById(Integer.parseInt(senderUserId)).get("firstName") + " " + UserManager.getUserById(Integer.parseInt(senderUserId)).get("lastName") + ": " + messageText, Snackbar.LENGTH_LONG)
                .setAction("Open", v -> {
                    // Handle the click, open the chat window
                    openChatWithUser(senderUserId);
                })
                .show();
    }

    private void openChatWithUser(String senderUserId) {
        Toast.makeText(getContext(), "Opening chat with " + UserManager.getUserById(Integer.parseInt(senderUserId)).get("firstName"), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Unregister the receiver when the fragment is destroyed
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(newMessageReceiver);
    }

    private void fetchMatchedUsers(String currentUserId, boolean isStudent) {
        UserManager userManager = new UserManager();

        // Get matched users (this will query appointments where the currentUserId is either a studentId or tutorId)
        List<Map<String, String>> matchedUsers = userManager.getMatchedUsers(currentUserId, isStudent);

        // Add matched users to the chat list
        usersList.addAll(matchedUsers);
    }

    /**
     * Loads all users from the database and updates the user adapter.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void loadAllUsers() {
        List<Integer> allUsers = UserManager.getAllUsers();
        for (Integer userId : allUsers) {
            Map<String, String> user = UserManager.getUserById(userId);
            usersList.add(user);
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

        // Load and display the selected user's profile picture and name at the top
        loadUserProfile(receiverUserId);

        loadMessages();
    }

    /**
     * Loads and displays the profile picture and name of the selected user.
     *
     * @param receiverUserId The user ID of the selected receiver.
     */
    private void loadUserProfile(String receiverUserId) {
        // Make sure the fragment view is not null
        if (getView() == null) {
            Log.e("ChatFragment", "Fragment view is null, unable to load profile.");
            return; // Exit if the fragment view is not yet created
        }

        // Assuming you have a method to fetch user info from the database or UserManager
        Map<String, String> userInfo = UserManager.getUserById(Integer.parseInt(receiverUserId));

        // Get the user's first and last name
        String fullName = userInfo.get("firstName") + " " + userInfo.get("lastName");

        // Set the user's full name to the TextView
        TextView userNameTextView = getView().findViewById(R.id.userName);
        userNameTextView.setText(fullName);

        // Load the profile picture (use URI or fallback to default image)
        String profilePicturePath = userInfo.get("profilePicturePath");  // Assuming the path is stored in the user's data

        ImageView profileImageView = getView().findViewById(R.id.profilePicture);
        if (profilePicturePath != null && !profilePicturePath.isEmpty()) {
            // If the profile picture path is available, set the image URI
            Uri profileImageUri = Uri.parse(profilePicturePath);
            profileImageView.setImageURI(profileImageUri);  // Set the profile picture in the ImageView
        } else {
            // If there's no profile picture path, use a default image
            profileImageView.setImageResource(R.drawable.baseline_face_24);  // Default image if no profile picture
        }
    }

    /**
     * Loads chat messages between the logged-in user and the selected receiver,
     * and updates the chat adapter.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void loadMessages() {
        ProfileViewModel profileViewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);
        String email = profileViewModel.getUserEmail();
        String senderUserId = UserManager.getProfInfo(email)[0];

        List<Map<String, String>> chatMessages = ChatManager.getChatMessages(senderUserId, receiverUserId);
        chatMessagesList.addAll(chatMessages);

        formatTimestamps();

        if (chatAdapter == null) {
            chatAdapter = new ChatAdapter(getContext(), chatMessagesList, this);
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
                        SimpleDateFormat outputFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss", Locale.getDefault());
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
        ProfileViewModel profileViewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);
        String email = profileViewModel.getUserEmail();
        String senderUserId = UserManager.getProfInfo(email)[0];

        long timestamp = System.currentTimeMillis();
        String formattedDate = formatTimestamp(timestamp);

        ChatManager.sendChatMessage(getContext(), senderUserId, receiverUserId, messageText);
        Log.d("receiverId", receiverUserId);

        Map<String, String> newMessage = Map.of("messageText", messageText, "timestamp", formattedDate, "senderUserId", senderUserId);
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
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss", Locale.getDefault());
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

    /**
     * Shows a dialog to allow editing or deleting the message.
     *
     * @param message The message to edit or delete.
     * @param position The position of the message in the list.
     */
    public void showEditDeleteDialog(Map<String, String> message, int position) {
        // Create an AlertDialog to choose edit or delete
        new AlertDialog.Builder(getContext())
                .setTitle("Edit or Delete Message")
                .setItems(new CharSequence[]{"Edit", "Delete"}, (dialog, which) -> {
                    if (which == 0) {
                        // Edit action
                        showEditMessageDialog(message, position);
                    } else if (which == 1) {
                        // Delete action
                        deleteMessage(position);
                    }
                })
                .show();
    }

    /**
     * Shows a dialog to edit the message.
     *
     * @param message The message to edit.
     * @param position The position of the message in the list.
     */
    private void showEditMessageDialog(Map<String, String> message, int position) {
        EditText editText = new EditText(getContext());
        editText.setText(message.get("messageText"));

        new AlertDialog.Builder(getContext())
                .setTitle("Edit Message")
                .setView(editText)
                .setPositiveButton("Save", (dialog, which) -> {
                    String editedMessage = editText.getText().toString().trim();
                    if (!editedMessage.isEmpty()) {
                        updateMessageInDatabase(message, editedMessage, position);
                    } else {
                        Toast.makeText(getContext(), "Message cannot be empty", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Updates the message in the database and the chat view.
     *
     * @param message The original message to update.
     * @param editedMessage The new message content.
     * @param position The position of the message in the list.
     */
    private void updateMessageInDatabase(Map<String, String> message, String editedMessage, int position) {
        // Update the message in the database
        ChatManager.updateChatMessage(message.get("senderUserId"), receiverUserId, message.get("timestamp"), editedMessage);

        // Update the message in the list and notify the adapter
        chatMessagesList.get(position).put("messageText", editedMessage);
        chatAdapter.notifyItemChanged(position);
    }

    /**
     * Deletes the message from the database and the chat view.
     *
     * @param position The position of the message in the list.
     */
    private void deleteMessage(int position) {
        Map<String, String> message = chatMessagesList.get(position);
        ChatManager.deleteChatMessage(message.get("senderUserId"), receiverUserId, message.get("timestamp"));
        chatMessagesList.remove(position);
        chatAdapter.notifyItemRemoved(position);
    }
}
