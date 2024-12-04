package com.example.tutorme.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tutorme.R;

import java.util.List;
import java.util.Map;

/**
 * Adapter for displaying a list of users in a RecyclerView.
 * This adapter binds user data to the views in each item and handles click events on each user.
 */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private final Context context;
    private final List<Map<String, String>> usersList;
    private final OnUserClickListener onUserClickListener;

    /**
     * Constructor for UserAdapter.
     *
     * @param context The context in which the adapter is used.
     * @param usersList The list of users to display.
     * @param onUserClickListener Listener for handling user click events.
     */
    public UserAdapter(Context context, List<Map<String, String>> usersList, OnUserClickListener onUserClickListener) {
        this.context = context;
        this.usersList = usersList;
        this.onUserClickListener = onUserClickListener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(UserViewHolder holder, int position) {
        Map<String, String> user = usersList.get(position);

        // Bind the user's first and last name to the view
        String fullName = user.get("firstName") + " " + user.get("lastName");
        holder.userNameTextView.setText(fullName);

        // Load profile image
        String profilePicturePath = user.get("profilePicturePath");  // Assuming the path is stored in the user's data
        if (profilePicturePath != null && !profilePicturePath.isEmpty()) {
            Uri profileImageUri = Uri.parse(profilePicturePath);
            holder.userProfileImageView.setImageURI(profileImageUri);  // Set the profile picture in the ImageView
        } else {
            holder.userProfileImageView.setImageResource(R.drawable.baseline_face_24);  // Default image if no profile picture
        }

        // Set the click listener for the item
        holder.itemView.setOnClickListener(v -> onUserClickListener.onUserClick(user.get("userId")));
    }

    @Override
    public int getItemCount() {
        return usersList.size();
    }

    /**
     * Interface for handling user click events.
     */
    public interface OnUserClickListener {
        void onUserClick(String userId);
    }

    /**
     * ViewHolder class for user items in the RecyclerView.
     * Holds references to the views for each item to improve performance.
     */
    public static class UserViewHolder extends RecyclerView.ViewHolder {

        TextView userNameTextView;
        ImageView userProfileImageView;

        /**
         * Constructor for UserViewHolder.
         *
         * @param itemView The view representing a single user item.
         */
        public UserViewHolder(View itemView) {
            super(itemView);
            userNameTextView = itemView.findViewById(R.id.userNameTextView);
            userProfileImageView = itemView.findViewById(R.id.userProfileImage);
        }
    }
}
