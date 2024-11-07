package com.example.tutorme.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tutorme.R;
import java.util.List;
import java.util.Map;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private Context context;
    private List<Map<String, String>> chatMessagesList;

    public ChatAdapter(Context context, List<Map<String, String>> chatMessagesList) {
        this.context = context;
        this.chatMessagesList = chatMessagesList;
    }

    @Override
    public ChatViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // Inflate the layout for the chat item
        View view = LayoutInflater.from(context).inflate(R.layout.item_chat_message, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ChatViewHolder holder, int position) {
        // Get the chat message data at the given position
        Map<String, String> message = chatMessagesList.get(position);

        // Set the message text and timestamp
        holder.messageTextView.setText(message.get("messageText"));
        holder.timestampTextView.setText(message.get("timestamp"));
    }

    @Override
    public int getItemCount() {
        return chatMessagesList.size();
    }

    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        // View elements in the chat item layout
        TextView messageTextView;
        TextView timestampTextView;

        public ChatViewHolder(View itemView) {
            super(itemView);
            // Initialize the views for the message content and timestamp
            messageTextView = itemView.findViewById(R.id.messageText);
            timestampTextView = itemView.findViewById(R.id.timestamp);
        }
    }
}
