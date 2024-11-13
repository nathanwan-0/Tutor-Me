package com.example.tutorme.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tutorme.R;
import java.util.List;
import java.util.Map;

/**
 * Adapter class to display chat messages in a RecyclerView.
 */
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private final Context context;
    private final List<Map<String, String>> chatMessagesList;

    /**
     * Constructor for initializing the ChatAdapter.
     *
     * @param context The context in which the adapter is used.
     * @param chatMessagesList A list of chat messages, where each message is represented as a map with keys such as "messageText" and "timestamp".
     */
    public ChatAdapter(Context context, List<Map<String, String>> chatMessagesList) {
        this.context = context;
        this.chatMessagesList = chatMessagesList;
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
     * @param holder The ViewHolder to bind data to.
     * @param position The position of the item in the list.
     */
    @Override
    public void onBindViewHolder(ChatViewHolder holder, int position) {
        // Get the chat message data at the given position
        Map<String, String> message = chatMessagesList.get(position);

        // Set the message text and timestamp
        holder.messageTextView.setText(message.get("messageText"));
        holder.timestampTextView.setText(message.get("timestamp"));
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
     * ViewHolder class for holding chat message item views.
     */
    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        // View elements in the chat item layout
        TextView messageTextView;
        TextView timestampTextView;

        /**
         * Constructor for initializing ChatViewHolder with view references.
         *
         * @param itemView The root view of the chat item layout.
         */
        public ChatViewHolder(View itemView) {
            super(itemView);
            // Initialize the views for the message content and timestamp
            messageTextView = itemView.findViewById(R.id.messageText);
            timestampTextView = itemView.findViewById(R.id.timestamp);
        }
    }
}
