package com.example.tutorme.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tutorme.R;
import com.example.tutorme.database.UserManager;
import com.example.tutorme.profile.ChatFragment;
import com.example.tutorme.profile.ProfileViewModel;

import java.util.List;
import java.util.Map;

/**
 * Adapter class to display chat messages in a RecyclerView.
 */
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private final Context context;
    private final List<Map<String, String>> chatMessagesList;
    private final ChatFragment chatFragment;

    /**
     * Constructor for initializing the ChatAdapter.
     *
     * @param context           The context in which the adapter is used.
     * @param chatMessagesList A list of chat messages, where each message is represented as a map with keys such as "messageText" and "timestamp".
     */
    public ChatAdapter(Context context, List<Map<String, String>> chatMessagesList, ChatFragment chatFragment) {
        this.context = context;
        this.chatMessagesList = chatMessagesList;
        this.chatFragment = chatFragment;
    }

    /**
     * Creates a new ViewHolder for displaying a chat message.
     *
     * @param parent The parent view group.
     * @param viewType The type of view to create.
     * @return A new instance of ChatViewHolder.
     */
    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout for the chat item
        View view = LayoutInflater.from(context).inflate(R.layout.item_chat_message, parent, false);
        return new ChatViewHolder(view);
    }

    /**
     * Binds data from a chat message to the provided ViewHolder.
     *
     * @param holder   The ViewHolder to bind data to.
     * @param position The position of the item in the list.
     */
    @Override
    public void onBindViewHolder(ChatViewHolder holder, int position) {
        Map<String, String> message = chatMessagesList.get(position);

        String messageText = message.get("messageText");
        String timestamp = message.get("timestamp");
        String senderUserId = message.get("senderUserId");

        // Set message and timestamp
        holder.messageTextView.setText(messageText);
        holder.timestampTextView.setText(timestamp);

        // Get current user ID
        ProfileViewModel profileViewModel = new ViewModelProvider((FragmentActivity) context).get(ProfileViewModel.class);
        String currentUserId = UserManager.getProfInfo(profileViewModel.getUserEmail())[0]; // Get the current user id

        if (senderUserId.equals(currentUserId)) {
            // Current user's messages - align to the right
            holder.messageLayout.setGravity(Gravity.END);  // Align message to the right
            holder.messageLayout.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);  // Set layout direction to RTL for current user's message

            // Message Bubble and Timestamp styling
            holder.messageTextView.setBackgroundResource(R.drawable.message_right);  // Background for current user's message
            holder.messageTextView.setTextColor(Color.WHITE);  // Text color
            holder.timestampTextView.setGravity(Gravity.END);  // Timestamp aligned to the right for current user's message
        } else {
            // Other user's messages - align to the left
            holder.messageLayout.setGravity(Gravity.START);  // Align message to the left
            holder.messageLayout.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);  // Set layout direction to LTR for other user's message

            // Message Bubble and Timestamp styling
            holder.messageTextView.setBackgroundResource(R.drawable.message_left);  // Background for other user's message
            holder.messageTextView.setTextColor(Color.BLACK);  // Text color
            holder.timestampTextView.setGravity(Gravity.START);  // Timestamp aligned to the left for other user's message
        }

        // Long click listener for edit or delete actions
        holder.itemView.setOnLongClickListener(v -> {
            if (senderUserId.equals(currentUserId)) {
                // If the message belongs to the current user, show edit/delete options
                chatFragment.showEditDeleteDialog(message, position);  // Use the fragment's method directly
            }
            return true;
        });
    }

    /**
     * Returns the total number of chat messages in the list.
     *
     * @return The size of the chat messages list.
     */
    @Override
    public int getItemCount() {
        return chatMessagesList.size();
    }

    /**
     * Helper method to check if the message is from the current user.
     *
     * @param message The chat message to check.
     * @return true if the message is from the current user, false otherwise.
     */
    private boolean isCurrentUser(Map<String, String> message) {
        // Retrieve current user's ID from the ProfileViewModel
        ProfileViewModel profileViewModel = new ViewModelProvider((FragmentActivity) context).get(ProfileViewModel.class);
        String email = profileViewModel.getUserEmail();
        String senderUserId = UserManager.getProfInfo(email)[0];

        // Assuming each message contains a "senderUserId" field
        String senderId = message.get("senderUserId");
        return senderUserId.equals(senderId);
    }

    /**
     * ViewHolder class for holding chat message item views.
     */
    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        // View elements in the chat item layout
        TextView messageTextView;
        TextView timestampTextView;
        LinearLayout messageLayout;

        /**
         * Constructor for initializing ChatViewHolder with view references.
         *
         * @param itemView The root view of the chat item layout.
         */
        public ChatViewHolder(View itemView) {
            super(itemView);
            // Initialize the views for the message content, timestamp, and message layout
            messageTextView = itemView.findViewById(R.id.messageText);
            timestampTextView = itemView.findViewById(R.id.timestamp);
            messageLayout = itemView.findViewById(R.id.messageLayout);
        }
    }
}
